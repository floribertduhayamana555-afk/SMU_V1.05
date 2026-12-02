# Guide de démarrage des microservices SMU

## Structure des services

Le projet SMU contient 9 microservices Spring Boot:

| Service | Port | Description | Classe principale |
|---------|------|-------------|-------------------|
| GATEWAY | 6000 | API Gateway | `com.smu.league.GatewayApplication` |
| AUTHE | 6001 | Service d'authentification | `com.smu.league.AuthApplication` |
| SETTINGS | 6002 | Service global | `com.smu.league.settings.SettingApplication` |
| PURCHASES | 6003 | Service achats | `com.smu.league.purchase.PurchaseApplication` |
| STOCKS | 6004 | Service stocks | `com.smu.league.settings.StocksApplication` |
| SALE | 6005 | Service factures | `com.smu.league.SaleApplication` |
| BANK | 6006 | Service banques | `com.smu.league.BankApplication` |
| CONTROLS | 6007 | Service contrôles | `com.smu.league.controls.ControlApplication` |
| OPERATIONS | 6009 | Service opérations | `com.smu.league.operations.OperationsApplication` |

## Prérequis

- **Java 23** installé (version requise par le projet)
- **Maven 3.6.3+** installé et configuré dans le PATH (voir instructions détaillées ci-dessous)
- **PostgreSQL** en cours d'exécution (si nécessaire)
- **PowerShell** (Windows)

## Vérification de Java (ÉTAPE OBLIGATOIRE)

Le projet nécessite **Java 23**. Vérifiez votre installation:

```powershell
java -version
```

Vous devez voir une version comme `java version "23"` ou supérieure.

Si Java n'est pas installé ou si vous avez une version inférieure:
- Téléchargez Java 23 depuis: https://adoptium.net/ ou https://www.oracle.com/java/technologies/downloads/
- Installez-le et ajoutez-le au PATH si nécessaire

## Installation de Maven (ÉTAPE OBLIGATOIRE)

Si vous obtenez l'erreur "mvn : The term 'mvn' is not recognized", suivez ces étapes précises:

### 1. Télécharger Maven
- Allez sur: https://maven.apache.org/download.cgi
- Téléchargez le fichier `Binary zip archive` (ex: `apache-maven-3.9.9-bin.zip`)

### 2. Extraire Maven
- Créez le dossier `C:\Maven`
- Extrayez le contenu du zip dans `C:\Maven`
- Vous devriez avoir: `C:\Maven\apache-maven-3.9.9\bin`

### 3. Configurer les variables d'environnement
- Appuyez sur `Windows + R`
- Tapez `sysdm.cpl` et appuyez sur Entrée
- Onglet "Avancé" > bouton "Variables d'environnement..."

**Sous "Variables système" (partie du bas):**
- Cliquez sur "Nouvelle..."
- Nom de la variable: `MAVEN_HOME`
- Valeur de la variable: `C:\Maven\apache-maven-3.9.9`
- Cliquez sur OK

- Trouvez la variable `Path` et cliquez sur "Modifier..."
- Cliquez sur "Nouveau"
- Ajoutez: `%MAVEN_HOME%\bin`
- Cliquez sur OK pour toutes les fenêtres

### 4. Vérifier l'installation
**IMPORTANT:** Fermez TOUTES les fenêtres PowerShell et ouvrez-en une NOUVELLE.

Dans la nouvelle fenêtre PowerShell:
```powershell
mvn --version
```

Vous devez voir la version de Maven. Si l'erreur persiste, revérifiez les étapes 2 et 3.

## Démarrage rapide

### IMPORTANT: Maven doit être installé

Les scripts PowerShell (`start-all-services.ps1`) nécessitent Maven installé et dans le PATH.

**Si Maven n'est pas installé:**
- Suivez les instructions d'installation ci-dessous
- OU utilisez IntelliJ IDEA pour lancer les services individuellement

### ÉTAPE 1: Naviguer vers le bon répertoire

Ouvrez PowerShell et naviguez vers le répertoire contenant les scripts:

```powershell
cd D:\VIRUS\SMU_V1.04-master\SMU4\SMU4
```

**IMPORTANT:** Vérifiez que votre invite de commande affiche:
```
PS D:\VIRUS\SMU_V1.04-master\SMU4\SMU4>
```

Si vous voyez `PS D:\VIRUS\SMU_V1.04-master\SMU4>`, vous êtes dans le mauvais répertoire.

### ÉTAPE 2: Lancer tous les services

Une fois dans le bon répertoire:

```powershell
.\start-all-services.ps1
```

Ce script:
- Vérifie que Maven est installé
- Lance tous les 9 services en parallèle
- Affiche l'état de chaque service
- Surveille les jobs en cours d'exécution

### Arrêter tous les services

```powershell
.\stop-all-services.ps1
```

Ce script:
- Arrête tous les jobs Maven en cours
- Ferme les processus Java sur les ports utilisés

## Démarrage individuel d'un service

Pour lancer un service spécifique:

```powershell
cd AUTHE
mvn spring-boot:run
```

## Vérifier les logs

Pour voir les logs d'un service spécifique après le démarrage:

```powershell
# Lister tous les jobs
Get-Job

# Voir les logs d'un job spécifique (remplacez 1 par l'ID réel du job)
Receive-Job -Id 1 -Keep

# Voir les 50 dernières lignes
Receive-Job -Id 1 | Select-Object -Last 50
```

## Dépannage

### Maven non trouvé
Assurez-vous que Maven est installé et ajouté au PATH:
```powershell
mvn --version
```

### Port déjà utilisé
Si un port est déjà utilisé, le script affichera une erreur. Vous pouvez:
- Arrêter le processus qui utilise le port
- Modifier le port dans `application.yml` du service concerné

### Services ne démarrent pas
- Vérifiez que PostgreSQL est en cours d'exécution
- Vérifiez les configurations dans `application.yml` de chaque service
- Consultez les logs du service concerné
