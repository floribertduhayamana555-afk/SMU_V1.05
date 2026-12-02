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

## Démarrage individuel via script batch

Pour lancer un service spécifique, double-cliquez sur le fichier `.bat` correspondant:

- **start-auth.bat** - Lance le service AUTH (Port 6001)
- start-stocks.bat - Lance le service STOCKS (Port 6004)
- start-bank.bat - Lance le service BANK (Port 6006)
- etc.

### Exemple de script (start-auth.bat)

```batch
@echo off
title Lancement Microservice AUTH
echo ====================================================
echo Demarrage du microservice AUTHENTIFICATION (Port 6001)
echo ====================================================

REM On se place dans le dossier du projet AUTHE
cd /d "D:\VIRUS\SMU_V1.04-master\SMU4\SMU4\AUTHE"

REM Lancement avec Maven (sans les fichiers .jar en dur)
call mvn spring-boot:run

pause
```

## Démarrage via IntelliJ IDEA

Ouvrez la classe principale de chaque service et cliquez sur Run:
- AUTHE : `com.smu.league.AuthApplication`
- STOCKS : `com.smu.league.settings.StocksApplication`
- BANK : `com.smu.league.BankApplication`
- etc.