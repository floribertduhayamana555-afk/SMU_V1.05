# Script pour lancer tous les microservices SMU en parallèle
# Usage: .\start-all-services.ps1

$ErrorActionPreference = "Continue"

# Définition des services avec leurs configurations
$services = @(
    @{
        Name = "GATEWAY"
        Path = "GATEWAY"
        MainClass = "com.smu.league.GatewayApplication"
        Port = 6000
    },
    @{
        Name = "AUTHE"
        Path = "AUTHE"
        MainClass = "com.smu.league.AuthApplication"
        Port = 6001
    },
    @{
        Name = "SETTINGS"
        Path = "SETTINGS"
        MainClass = "com.smu.league.settings.SettingApplication"
        Port = 6002
    },
    @{
        Name = "PURCHASES"
        Path = "PURCHASES"
        MainClass = "com.smu.league.purchase.PurchaseApplication"
        Port = 6003
    },
    @{
        Name = "STOCKS"
        Path = "STOCKS"
        MainClass = "com.smu.league.settings.StocksApplication"
        Port = 6004
    },
    @{
        Name = "SALE"
        Path = "SALE"
        MainClass = "com.smu.league.SaleApplication"
        Port = 6005
    },
    @{
        Name = "BANK"
        Path = "BANK"
        MainClass = "com.smu.league.BankApplication"
        Port = 6006
    },
    @{
        Name = "CONTROLS"
        Path = "CONTROLS"
        MainClass = "com.smu.league.controls.ControlApplication"
        Port = 6007
    },
    @{
        Name = "OPERATIONS"
        Path = "OPERATIONS"
        MainClass = "com.smu.league.operations.OperationsApplication"
        Port = 6009
    }
)

# Répertoire de base
$baseDir = $PSScriptRoot

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Démarrage des services SMU" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Fonction pour détecter Maven
function Find-Maven {
    # Essayer d'abord via PATH
    try {
        $mvnVersion = mvn --version 2>&1 | Select-Object -First 1
        if ($mvnVersion) {
            Write-Host "Maven détecté via PATH: $mvnVersion" -ForegroundColor Green
            return "mvn"
        }
    } catch {
        # Continuer
    }

    # Chercher dans les emplacements courants
    $mavenPaths = @(
        "C:\Maven\apache-maven-3.9.9\bin\mvn.cmd",
        "C:\Maven\apache-maven-3.9.6\bin\mvn.cmd",
        "C:\Maven\apache-maven-3.9.5\bin\mvn.cmd",
        "C:\Program Files\Maven\apache-maven-3.9.9\bin\mvn.cmd",
        "C:\Program Files\Maven\apache-maven-3.9.6\bin\mvn.cmd",
        "C:\apache-maven-3.9.9\bin\mvn.cmd",
        "C:\apache-maven-3.9.6\bin\mvn.cmd",
        # Maven intégré IntelliJ IDEA
        "C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd",
        "C:\Program Files\JetBrains\IntelliJ IDEA 2026.3\plugins\maven\lib\maven3\bin\mvn.cmd",
        "C:\Program Files\JetBrains\IntelliJ IDEA\plugins\maven-plugin\lib\maven3\bin\mvn.cmd",
        "C:\Program Files\JetBrains\IntelliJ IDEA\plugins\maven\lib\maven3\bin\mvn.cmd"
    )

    foreach ($path in $mavenPaths) {
        if (Test-Path $path) {
            Write-Host "Maven détecté à: $path" -ForegroundColor Green
            return $path
        }
    }

    return $null
}

$mvnCmd = Find-Maven

if (-not $mvnCmd) {
    Write-Host "Erreur: Maven n'est pas installé ou pas trouvé" -ForegroundColor Red
    Write-Host "Veuillez installer Maven ou ajoutez-le au PATH" -ForegroundColor Yellow
    Write-Host "Consultez README-SERVICES.md pour les instructions d'installation" -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "Construction de tous les modules dans l'ordre correct..." -ForegroundColor Yellow
Write-Host ""

# Construire le parent POM pour garantir l'ordre de compilation
$parentPomPath = Join-Path $baseDir "pom.xml"
if (Test-Path $parentPomPath) {
    Write-Host "Construction du projet complet (mvn clean install)..." -ForegroundColor Cyan
    $buildResult = & $mvnCmd clean install
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Erreur lors de la construction du projet" -ForegroundColor Red
        exit 1
    }
    Write-Host "Construction terminée avec succès" -ForegroundColor Green
} else {
    Write-Host "Avertissement: pom.xml parent non trouvé, construction individuelle des modules" -ForegroundColor Yellow
    # Construire FEIGN en premier car c'est une dépendance partagée
    $feignPath = Join-Path $baseDir "FEIGN"
    if (Test-Path $feignPath) {
        Write-Host "Construction de FEIGN (dépendance partagée)..." -ForegroundColor Cyan
        Set-Location $feignPath
        & $mvnCmd clean install
        if ($LASTEXITCODE -ne 0) {
            Write-Host "Erreur lors de la construction de FEIGN" -ForegroundColor Red
            exit 1
        }
        Write-Host "FEIGN construit avec succès" -ForegroundColor Green
    }
}

Write-Host ""
Write-Host "Lancement des services en parallèle..." -ForegroundColor Yellow
Write-Host ""

# Liste pour stocker les jobs
$jobs = @()

# Lancer chaque service
foreach ($service in $services) {
    $servicePath = Join-Path $baseDir $service.Path
    
    if (-not (Test-Path $servicePath)) {
        Write-Host "[$($service.Name)] Répertoire introuvable: $servicePath" -ForegroundColor Red
        continue
    }
    
    Write-Host "[$($service.Name)] Démarrage sur le port $($service.Port)..." -ForegroundColor Yellow
    
    # Créer un scriptblock pour le job
    $scriptBlock = {
        param($servicePath, $serviceName, $port, $mvnCommand)
        Set-Location $servicePath
        & $mvnCommand spring-boot:run
    }
    
    # Lancer le job en arrière-plan
    $job = Start-Job -ScriptBlock $scriptBlock -ArgumentList $servicePath, $service.Name, $service.Port, $mvnCmd
    $jobs += [PSCustomObject]@{
        Name = $service.Name
        Job = $job
        Port = $service.Port
    }
    
    Write-Host "[$($service.Name)] Job lancé (ID: $($job.Id))" -ForegroundColor Green
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Tous les services sont en cours de démarrage" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Services lancés:" -ForegroundColor Yellow
foreach ($jobInfo in $jobs) {
    Write-Host "  - $($jobInfo.Name) (Port: $($jobInfo.Port))" -ForegroundColor White
}
Write-Host ""
Write-Host "Pour arrêter tous les services, exécutez: .\stop-all-services.ps1" -ForegroundColor Yellow
Write-Host ""
Write-Host "Pour voir les logs d'un service spécifique:" -ForegroundColor Yellow
Write-Host "  Receive-Job -Id <JobId> | Select-Object -Last 50" -ForegroundColor Gray
Write-Host ""
Write-Host "Appuyez sur Ctrl+C pour arrêter ce script (les services continueront de tourner)" -ForegroundColor Gray
Write-Host ""

# Optionnel: surveiller les jobs
Write-Host "Surveillance des jobs (Ctrl+C pour arrêter)..." -ForegroundColor Cyan
while ($true) {
    Start-Sleep -Seconds 10
    $running = ($jobs | Where-Object { $_.Job.State -eq 'Running' }).Count
    Write-Host "Services en cours d'exécution: $running/$($jobs.Count)" -ForegroundColor Gray
}
