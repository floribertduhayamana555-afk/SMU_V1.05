package com.smu.league.feign.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
@AllArgsConstructor
public enum OPERATION_NAMES {

    // User operations
    CHANGE_PASSWORD("Changer le mot de passe", "CHANGE_MOT_DE_PASSE"),
    UPDATE_USER("Modifier l'utilisateur", "MODIFIER_UTILISATEUR"),
    UPDATE_USER_IMAGE("Modifier l'image utilisateur", "MODIFIER_IMAGE_UTILISATEUR"),
    CHANGE_PHARMA("Changer la pharmacie", "CHANGER_PHARMACIE"),
    CHANGE_ROLE("Changer le rôle", "CHANGER_ROLE"),
    ENABLE_USER("Activer l'utilisateur", "ACTIVER_UTILISATEUR"),
    DISABLE_USER("Désactiver l'utilisateur", "DESACTIVER_UTILISATEUR"),
    ENABLE_GEO("Activer la géolocalisation", "ACTIVER_GEO"),
    DISABLE_GEO("Désactiver la géolocalisation", "DESACTIVER_GEO"),
    RESET_PASSWORD("Réinitialiser le mot de passe", "REINITIALISER_MOT_DE_PASSE"),

    // Pharmacy operations
    UPDATE_PHARMACY("Modifier la pharmacie", "MODIFIER_PHARMACIE"),
    UPDATE_PHARMACY_ADDRESS("Modifier l'adresse pharmacie", "MODIFIER_ADRESSE_PHARMACIE"),
    ENABLE_PHARMACY("Activer la pharmacie", "ACTIVER_PHARMACIE"),
    DISABLE_PHARMACY("Désactiver la pharmacie", "DESACTIVER_PHARMACIE"),

    // Supplier operations
    UPDATE_SUPPLIER("Modifier le fournisseur", "MODIFIER_FOURNISSEUR"),
    ENABLE_SUPPLIER("Activer le fournisseur", "ACTIVER_FOURNISSEUR"),
    DISABLE_SUPPLIER("Désactiver le fournisseur", "DESACTIVER_FOURNISSEUR"),

    // Shelf operations
    UPDATE_SHELF("Modifier l'étagère", "MODIFIER_ETAGERE"),
    ENABLE_SHELF("Activer l'étagère", "ACTIVER_ETAGERE"),
    DISABLE_SHELF("Désactiver l'étagère", "DESACTIVER_ETAGERE"),

    // Family operations
    UPDATE_FAMILY("Modifier la famille", "MODIFIER_FAMILLE"),
    ENABLE_FAMILY("Activer la famille", "ACTIVER_FAMILLE"),
    DISABLE_FAMILY("Désactiver la famille", "DESACTIVER_FAMILLE"),

    // Package operations
    UPDATE_PACKAGE("Modifier le paquet", "MODIFIER_PAQUET"),
    ENABLE_PACKAGE("Activer le paquet", "ACTIVER_PAQUET"),
    DISABLE_PACKAGE("Désactiver le paquet", "DESACTIVER_PAQUET"),

    // Drug operations
    UPDATE_DRUG("Modifier le médicament", "MODIFIER_MEDICAMENT"),
    ENABLE_DRUG("Activer le médicament", "ACTIVER_MEDICAMENT"),
    DISABLE_DRUG("Désactiver le médicament", "DESACTIVER_MEDICAMENT"),

    // Category operations
    UPDATE_CATEGORY("Modifier la catégorie", "MODIFIER_CATEGORIE"),
    ENABLE_CATEGORY("Activer la catégorie", "ACTIVER_CATEGORIE"),
    DISABLE_CATEGORY("Désactiver la catégorie", "DESACTIVER_CATEGORIE"),

    // Unit operations
    UPDATE_UNIT("Modifier l'unité", "MODIFIER_UNITE"),
    ENABLE_UNIT("Activer l'unité", "ACTIVER_UNITE"),
    DISABLE_UNIT("Désactiver l'unité", "DESACTIVER_UNITE"),

    // Type operations
    UPDATE_TYPE("Modifier le type", "MODIFIER_TYPE"),
    ENABLE_TYPE("Activer le type", "ACTIVER_TYPE"),
    DISABLE_TYPE("Désactiver le type", "DESACTIVER_TYPE"),

    // Raw material operations
    UPDATE_RAW_MATERIAL("Modifier la matière première", "MODIFIER_MATIERE_PREMIERE"),
    ENABLE_RAW_MATERIAL("Activer la matière première", "ACTIVER_MATIERE_PREMIERE"),
    DISABLE_RAW_MATERIAL("Désactiver la matière première", "DESACTIVER_MATIERE_PREMIERE"),

    // Stock operations
    UPDATE_STOCK("Modifier le stock", "MODIFIER_STOCK"),
    ADD_STOCK("Ajouter au stock", "AJOUTER_STOCK"),
    REMOVE_STOCK("Retirer du stock", "RETIRER_STOCK"),
    ENABLE_STOCK("Activer le stock", "ACTIVER_STOCK"),
    DISABLE_STOCK("Désactiver le stock", "DESACTIVER_STOCK"),

    // Operation operations
    UPDATE_OPERATION("Modifier l'opération", "MODIFIER_OPERATION"),
    ENABLE_OPERATION("Activer l'opération", "ACTIVER_OPERATION"),
    DISABLE_OPERATION("Désactiver l'opération", "DESACTIVER_OPERATION"),

    // Incident operations
    UPDATE_INCIDENT("Modifier l'incident", "MODIFIER_INCIDENT"),
    ENABLE_INCIDENT("Activer l'incident", "ACTIVER_INCIDENT"),
    DISABLE_INCIDENT("Désactiver l'incident", "DESACTIVER_INCIDENT"),

    // Crash operations
    UPDATE_CRASH("Modifier le crash", "MODIFIER_CRASH"),
    ENABLE_CRASH("Activer le crash", "ACTIVER_CRASH"),
    DISABLE_CRASH("Désactiver le crash", "DESACTIVER_CRASH"),

    // Control operations
    UPDATE_CONTROL("Modifier le contrôle", "MODIFIER_CONTROLE"),
    ENABLE_CONTROL("Activer le contrôle", "ACTIVER_CONTROLE"),
    DISABLE_CONTROL("Désactiver le contrôle", "DESACTIVER_CONTROLE");



    private static final Map<String, OPERATION_NAMES> BY_CODE = Stream.of(values()).collect(Collectors.toUnmodifiableMap(OPERATION_NAMES::getCode, c -> c));
    private final String name;
    private final String code;

    public static OPERATION_NAMES fromCode(String code) {
        return BY_CODE.getOrDefault(code, UPDATE_USER);
    }


    public static String getNameByCode(String code) {
        for (OPERATION_NAMES status : values()) {
            if (status.code.equals(code)) {
                return status.name;
            }

        }
        return code;
    }
}