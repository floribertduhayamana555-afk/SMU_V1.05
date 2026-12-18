package com.smu.league.feign.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.type.classreading.CachingMetadataReaderFactory;
import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Component
@ConditionalOnProperty(name = "feign.migration.enabled", havingValue = "true", matchIfMissing = false)
public class UniversalMigrationGenerator implements ApplicationRunner {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String BASE_PACKAGE = "com.smu.league";
    private static final String MIGRATION_PATH = "src/main/resources/db/migration/";

    /** Schéma PostgreSQL ciblé */
    private static final String PG_SCHEMA = "public";

    /** Convention d'identifiant PostgreSQL : minuscules, chiffres, underscore. */
    private static final String IDENTIFIER_REGEX = "[a-z][a-z0-9_]*";

    /**
     * Mots réservés PostgreSQL qu'il ne faut PAS utiliser comme nom de colonne
     * sans les quoter. On avertit plutôt que de quoter, pour rester cohérent
     * avec Spring Data R2DBC (qui ne quote pas).
     */
    private static final Set<String> PG_RESERVED_WORDS = Set.of(
            "user", "order", "group", "table", "column", "select", "from", "where",
            "limit", "offset", "type", "value", "key", "check", "default", "end",
            "start", "all", "and", "or", "not", "case", "when", "then", "else",
            "do", "in", "is", "like", "between", "exists", "having", "join",
            "left", "right", "inner", "outer", "on", "union", "intersection",
            "except", "null", "true", "false", "distinct", "as", "by", "asc",
            "desc", "for", "to", "with"
    );

    private final Set<String> processedTables = new HashSet<>();
    private final Map<String, String> tableSchemas = new LinkedHashMap<>();
    private final List<String> warnings = new ArrayList<>();
    private final List<String> alterStatements = new ArrayList<>();

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String profile = System.getProperty("spring.profiles.active", "dev");
        if ("dev".equals(profile) || "true".equals(System.getProperty("auto.migrate"))) {
            scanAndGenerate();
        }
    }

    @Transactional
    public void scanAndGenerate() throws Exception {
        System.out.println("🔍 SCAN DES ENTITÉS ANNOTÉES @Table...");

        List<Class<?>> entityClasses = scanEntityClasses();
        System.out.println("📊 " + entityClasses.size() + " entités trouvées");

        if (entityClasses.isEmpty()) {
            System.out.println("⚠️  Aucune entité trouvée dans : " + BASE_PACKAGE);
            return;
        }

        // Tri stable pour un ordre déterministe dans le fichier Flyway
        entityClasses.sort(Comparator.comparing(Class::getName));

        for (Class<?> entityClass : entityClasses) {
            generateTableForEntity(entityClass);
        }
        generateFlywayMigrationFile();

        System.out.println("✅ GÉNÉRATION TERMINÉE - " + processedTables.size() + " tables créées/vérifiées");
        if (!warnings.isEmpty()) {
            System.out.println("⚠️  " + warnings.size() + " avertissement(s) :");
            warnings.forEach(w -> System.out.println("   - " + w));
        }
    }

    private List<Class<?>> scanEntityClasses() throws Exception {
        List<Class<?>> entities = new ArrayList<>();
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        CachingMetadataReaderFactory factory = new CachingMetadataReaderFactory();

        String packagePath = BASE_PACKAGE.replace('.', '/');
        String locationPattern = "classpath*:" + packagePath + "/**/*.class";
        System.out.println("📂 Scan du pattern: " + locationPattern);

        Resource[] resources = resolver.getResources(locationPattern);
        System.out.println("📁 Fichiers .class trouvés: " + resources.length);

        for (Resource resource : resources) {
            try {
                MetadataReader reader = factory.getMetadataReader(resource);
                String className = reader.getClassMetadata().getClassName();
                if (className.contains("$")) continue;

                Class<?> clazz = Class.forName(className);
                if (clazz.isAnnotationPresent(Table.class)) {
                    entities.add(clazz);
                    System.out.println("  📌 Entité trouvée: " + clazz.getSimpleName()
                            + " (Package: " + clazz.getPackage().getName() + ")");
                }
            } catch (Exception ignored) {
                // classes non chargeables : on ignore
            }
        }
        return entities;
    }

    private void generateTableForEntity(Class<?> entityClass) {
        Table tableAnnotation = entityClass.getAnnotation(Table.class);
        String tableName = tableAnnotation.value().isEmpty()
                ? entityClass.getSimpleName().toLowerCase()
                : tableAnnotation.value();

        // ✅ Validation : refus si l'identifiant n'est pas conforme
        try {
            validateIdentifier(tableName, "@Table de " + entityClass.getSimpleName());
        } catch (IllegalArgumentException e) {
            System.err.println("  ❌ " + e.getMessage());
            warnings.add(e.getMessage());
            return;
        }

        if (processedTables.contains(tableName)) return;

        try {
            // ✅ Vérification PostgreSQL : information_schema.tables + schéma
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.tables " +
                            "WHERE table_schema = ? AND table_name = ?",
                    Integer.class,
                    PG_SCHEMA,
                    tableName
            );

            String createSQL = generateCreateTableSQL(entityClass, tableName);

            if (count != null && count == 0) {
                System.out.println("  🔨 Création table: " + tableName);
                jdbcTemplate.execute(createSQL);
            } else {
                System.out.println("  ✅ Table existe déjà: " + tableName);
                // 🔧 Synchroniser les colonnes (ajout et suppression)
                syncColumns(entityClass, tableName);
            }

            // Dans tous les cas, on alimente le fichier Flyway
            tableSchemas.put(tableName, createSQL);
            processedTables.add(tableName);

        } catch (Exception e) {
            System.err.println("  ❌ Erreur sur " + tableName + ": " + e.getMessage());
            warnings.add("Erreur sur " + tableName + ": " + e.getMessage());
        }
    }

    /**
     * Synchronise les colonnes d'une table existante avec l'entité Java.
     * Ajoute les colonnes manquantes et supprime les colonnes obsolètes.
     */
    private void syncColumns(Class<?> entityClass, String tableName) {
        try {
            // Récupérer les colonnes existantes dans la table
            List<String> existingColumns = jdbcTemplate.queryForList(
                    "SELECT column_name FROM information_schema.columns " +
                            "WHERE table_schema = ? AND table_name = ?",
                    String.class,
                    PG_SCHEMA,
                    tableName
            );

            // Récupérer les colonnes définies dans l'entité avec leurs propriétés
            Map<String, ColumnInfo> entityColumns = getEntityColumnsWithInfo(entityClass);

            // Trouver et ajouter les colonnes manquantes
            for (Map.Entry<String, ColumnInfo> entry : entityColumns.entrySet()) {
                String columnName = entry.getKey();
                ColumnInfo columnInfo = entry.getValue();

                if (!existingColumns.contains(columnName)) {
                    String nullable = columnInfo.nullable ? "" : " NOT NULL";
                    String alterSQL = "ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnInfo.type + nullable;
                    System.out.println("  ➕ Ajout colonne manquante: " + tableName + "." + columnName);
                    jdbcTemplate.execute(alterSQL);
                    alterStatements.add(alterSQL);
                }
            }

            // Trouver et supprimer les colonnes obsolètes (sauf si c'est une clé primaire)
            for (String existingColumn : existingColumns) {
                if (!entityColumns.containsKey(existingColumn)) {
                    // Vérifier si c'est une clé primaire
                    String primaryKey = getPrimaryKeyColumn(tableName);
                    if (!existingColumn.equals(primaryKey)) {
                        String dropSQL = "ALTER TABLE " + tableName + " DROP COLUMN " + existingColumn;
                        System.out.println("  ➖ Suppression colonne obsolète: " + tableName + "." + existingColumn);
                        jdbcTemplate.execute(dropSQL);
                        alterStatements.add(dropSQL);
                    } else {
                        System.out.println("  ⚠️  Impossible de supprimer la clé primaire: " + tableName + "." + existingColumn);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("  ⚠️ Erreur lors de la synchronisation des colonnes: " + e.getMessage());
            warnings.add("Erreur sync colonnes " + tableName + ": " + e.getMessage());
        }
    }

    /**
     * Récupère le nom de la colonne clé primaire d'une table.
     */
    private String getPrimaryKeyColumn(String tableName) {
        try {
            return jdbcTemplate.queryForObject(
                    "SELECT column_name FROM information_schema.key_column_usage " +
                            "WHERE table_schema = ? AND table_name = ? AND constraint_name LIKE '%_pkey'",
                    String.class,
                    PG_SCHEMA,
                    tableName
            );
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Extrait les colonnes et leurs types PostgreSQL depuis une entité.
     */
    private Map<String, String> getEntityColumns(Class<?> entityClass) {
        Map<String, String> columns = new LinkedHashMap<>();

        for (Field field : entityClass.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            if (field.isSynthetic()) continue;

            String columnName;
            if (field.isAnnotationPresent(Column.class)) {
                Column column = field.getAnnotation(Column.class);
                columnName = column.value().isEmpty()
                        ? camelToSnake(field.getName())
                        : column.value();
            } else {
                columnName = camelToSnake(field.getName());
            }

            String columnType = getPostgresType(field.getType());

            boolean isId = field.isAnnotationPresent(Id.class);
            if (isId && isNumericType(field.getType())) {
                columnType = (field.getType() == Long.class || field.getType() == long.class)
                        ? "BIGSERIAL"
                        : "SERIAL";
            }

            columns.put(columnName, columnType);
        }

        return columns;
    }

    /**
     * Extrait les colonnes avec leurs informations détaillées (type, nullable) depuis une entité.
     */
    private Map<String, ColumnInfo> getEntityColumnsWithInfo(Class<?> entityClass) {
        Map<String, ColumnInfo> columns = new LinkedHashMap<>();

        for (Field field : entityClass.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            if (field.isSynthetic()) continue;

            String columnName;
            boolean nullable = true;

            if (field.isAnnotationPresent(Column.class)) {
                Column column = field.getAnnotation(Column.class);
                columnName = column.value().isEmpty()
                        ? camelToSnake(field.getName())
                        : column.value();
                // Note: Spring Data R2DBC @Column does not have nullable() method
            } else {
                columnName = camelToSnake(field.getName());
            }

            String columnType = getPostgresType(field.getType());

            boolean isId = field.isAnnotationPresent(Id.class);
            if (isId && isNumericType(field.getType())) {
                columnType = (field.getType() == Long.class || field.getType() == long.class)
                        ? "BIGSERIAL"
                        : "SERIAL";
                nullable = false; // Les clés primaires ne sont pas nullable
            }

            columns.put(columnName, new ColumnInfo(columnType, nullable));
        }

        return columns;
    }

    /**
     * Classe interne pour stocker les informations d'une colonne.
     */
    private static class ColumnInfo {
        String type;
        boolean nullable;

        ColumnInfo(String type, boolean nullable) {
            this.type = type;
            this.nullable = nullable;
        }
    }

    private String generateCreateTableSQL(Class<?> entityClass, String tableName) {
        StringBuilder sql = new StringBuilder();
        // ✅ Pas de quote : l'identifiant est validé en minuscules/snake_case
        sql.append("CREATE TABLE IF NOT EXISTS ").append(tableName).append(" (\n");

        List<String> columns = new ArrayList<>();
        String primaryKey = null;

        for (Field field : entityClass.getDeclaredFields()) {
            // Ignore les champs statiques / synthétiques
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) continue;
            if (field.isSynthetic()) continue;

            String columnName;
            boolean nullable = true;

            if (field.isAnnotationPresent(Column.class)) {
                Column column = field.getAnnotation(Column.class);
                columnName = column.value().isEmpty()
                        ? camelToSnake(field.getName())
                        : column.value();
                // Note: Spring Data R2DBC @Column does not have nullable() method
            } else {
                // Fallback : camelCase -> snake_case
                columnName = camelToSnake(field.getName());
            }

            // ✅ Validation de l'identifiant de colonne
            try {
                validateIdentifier(columnName,
                        "@Column de " + entityClass.getSimpleName() + "." + field.getName());
            } catch (IllegalArgumentException e) {
                System.err.println("  ❌ " + e.getMessage());
                warnings.add(e.getMessage());
                continue; // on saute la colonne fautive
            }

            // Avertissement si mot réservé
            if (PG_RESERVED_WORDS.contains(columnName)) {
                String msg = "Colonne réservée PostgreSQL: " + tableName + "." + columnName
                        + " — renommez-la (ex. " + columnName + "_id) ou quotez partout.";
                System.out.println("  ⚠️  " + msg);
                warnings.add(msg);
            }

            String columnType = getPostgresType(field.getType());

            boolean isId = field.isAnnotationPresent(Id.class);
            if (isId && isNumericType(field.getType())) {
                columnType = (field.getType() == Long.class || field.getType() == long.class)
                        ? "BIGSERIAL"
                        : "SERIAL";
                nullable = false; // Les clés primaires ne sont pas nullable
            }

            String nullableConstraint = nullable ? "" : " NOT NULL";
            columns.add("    " + columnName + " " + columnType + nullableConstraint);
            if (isId) primaryKey = columnName;
        }

        if (columns.isEmpty()) {
            throw new IllegalStateException(
                    "Aucune colonne @Column trouvée dans " + entityClass.getSimpleName());
        }

        sql.append(String.join(",\n", columns));
        if (primaryKey != null) {
            sql.append(",\n    PRIMARY KEY (").append(primaryKey).append(")");
        }
        sql.append("\n);");
        return sql.toString();
    }

    /**
     * Mapping Java -> type PostgreSQL.
     */
    private String getPostgresType(Class<?> type) {
        if (type == String.class)                        return "VARCHAR(255)";
        if (type == Long.class || type == long.class)    return "BIGINT";
        if (type == Integer.class || type == int.class)  return "INTEGER";
        if (type == Short.class || type == short.class)  return "SMALLINT";
        if (type == Byte.class || type == byte.class)    return "SMALLINT";
        if (type == Double.class || type == double.class) return "DOUBLE PRECISION";
        if (type == Float.class || type == float.class)  return "REAL";
        if (type == Boolean.class || type == boolean.class) return "BOOLEAN";
        if (type == BigDecimal.class)                    return "NUMERIC(19,2)";
        if (type == LocalDateTime.class)                 return "TIMESTAMP";
        if (type == LocalDate.class)                     return "DATE";
        if (type == OffsetDateTime.class)                return "TIMESTAMPTZ";
        if (type == Date.class)                          return "DATE";
        if (type == UUID.class)                          return "UUID";
        if (type == byte[].class)                        return "BYTEA";
        return "TEXT";
    }

    private boolean isNumericType(Class<?> type) {
        return type == Long.class || type == long.class
                || type == Integer.class || type == int.class;
    }

    /**
     * Vérifie qu'un identifiant PostgreSQL est conforme à la convention
     * minuscules + chiffres + underscore. Lève une exception sinon.
     */
    private void validateIdentifier(String name, String context) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Identifiant vide pour " + context);
        }
        if (!name.matches(IDENTIFIER_REGEX)) {
            throw new IllegalArgumentException(
                    "Identifiant PostgreSQL invalide: '" + name + "' (" + context + "). "
                            + "Utilisez uniquement [a-z][a-z0-9_]*. "
                            + "Corrigez l'annotation @Table / @Column correspondante.");
        }
    }

    /**
     * Convertit camelCase en snake_case (ex. "userId" -> "user_id").
     */
    private String camelToSnake(String input) {
        if (input == null || input.isEmpty()) return input;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (Character.isUpperCase(c)) {
                if (i > 0) sb.append('_');
                sb.append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private void generateFlywayMigrationFile() {
        if (tableSchemas.isEmpty() && alterStatements.isEmpty()) return;

        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
            String filename = "V" + timestamp + "__auto_generated_all_tables.sql";
            Path migrationFile = Paths.get(MIGRATION_PATH + filename);

            Files.createDirectories(Paths.get(MIGRATION_PATH));

            try (PrintWriter writer = new PrintWriter(new FileWriter(migrationFile.toFile()))) {
                writer.println("-- MIGRATION AUTO-GÉNÉRÉE (PostgreSQL)");
                writer.println("-- Date: " + LocalDateTime.now());
                writer.println("-- Schéma: " + PG_SCHEMA);
                writer.println("-- Nombre de tables: " + tableSchemas.size());
                writer.println("-- Nombre de modifications ALTER: " + alterStatements.size());
                writer.println();
                writer.println("SET search_path TO " + PG_SCHEMA + ";");
                writer.println();

                for (Map.Entry<String, String> entry : tableSchemas.entrySet()) {
                    writer.println("-- Table: " + entry.getKey());
                    writer.println(entry.getValue());
                    writer.println();
                }

                if (!alterStatements.isEmpty()) {
                    writer.println("-- ALTER TABLE STATEMENTS (Modifications dynamiques)");
                    for (String alter : alterStatements) {
                        writer.println(alter + ";");
                    }
                    writer.println();
                }

                if (!warnings.isEmpty()) {
                    writer.println("-- ⚠️ AVERTISSEMENTS :");
                    warnings.forEach(w -> writer.println("--   - " + w));
                }
            }

            System.out.println("📁 Fichier migration généré: " + migrationFile.toAbsolutePath());

        } catch (Exception e) {
            System.err.println("❌ Erreur génération fichier: " + e.getMessage());
        }
    }
}
