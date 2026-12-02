$Host.UI.RawUI.WindowTitle = "Lancement Microservice OPERATIONS"
Write-Host "====================================================" -ForegroundColor Cyan
Write-Host "Demarrage du microservice OPERATIONS (Port 6009)" -ForegroundColor Cyan
Write-Host "====================================================" -ForegroundColor Cyan
Write-Host ""

# Configuration de JAVA_HOME (même chemin que IntelliJ IDEA)
$env:JAVA_HOME = "C:\Users\Florensberht\.jdks\corretto-23.0.2"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

Write-Host "JAVA_HOME: $env:JAVA_HOME" -ForegroundColor Green
Write-Host ""

# Vérifier si FEIGN est installé dans le repo Maven local
$feignPath = "$env:USERPROFILE\.m2\repository\com\smu\league\FEIGN\0.0.1-SNAPSHOT\FEIGN-0.0.1-SNAPSHOT.jar"

if (-not (Test-Path $feignPath)) {
    Write-Host "FEIGN non trouve dans le repo Maven local. Installation en cours..." -ForegroundColor Yellow
    Write-Host ""
    Set-Location "D:\VIRUS\SMU_V1.04-master\SMU4\SMU4\FEIGN"
    mvn clean install
    if ($LASTEXITCODE -ne 0) {
        Write-Host ""
        Write-Host "ERREUR: L'installation de FEIGN a echoue." -ForegroundColor Red
        Write-Host "Verifiez votre connexion internet ou utilisez IntelliJ IDEA." -ForegroundColor Red
        Read-Host "Appuyez sur Entree pour quitter"
        exit 1
    }
    Write-Host ""
    Write-Host "FEIGN installe avec succes!" -ForegroundColor Green
    Write-Host ""
}

# On se place dans le dossier du projet OPERATIONS
Set-Location "D:\VIRUS\SMU_V1.04-master\SMU4\SMU4\OPERATIONS"

# Lancement avec Maven
Write-Host "Lancement du service OPERATIONS..." -ForegroundColor Cyan
mvn spring-boot:run

Read-Host "Appuyez sur Entree pour quitter"
