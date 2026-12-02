# Script pour arrêter tous les microservices SMU
# Usage: .\stop-all-services.ps1

$ErrorActionPreference = "Continue"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Arrêt des services SMU" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Arrêter tous les jobs Maven/Java
Write-Host "Arrêt des jobs Maven..." -ForegroundColor Yellow
Get-Job | Stop-Job -PassThru | Remove-Job

# Arrêter les processus Java liés aux services (optionnel)
Write-Host ""
Write-Host "Arrêt des processus Java Spring Boot..." -ForegroundColor Yellow

# Ports utilisés par les services
$ports = @(6000, 6001, 6002, 6003, 6004, 6005, 6006, 6007, 6009)

foreach ($port in $ports) {
    try {
        $process = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue | 
                   Select-Object -ExpandProperty OwningProcess -ErrorAction SilentlyContinue
        
        if ($process) {
            Write-Host "Arrêt du processus sur le port $port (PID: $process)" -ForegroundColor Gray
            Stop-Process -Id $process -Force -ErrorAction SilentlyContinue
        }
    } catch {
        # Ignorer les erreurs
    }
}

Write-Host ""
Write-Host "Tous les services ont été arrêtés" -ForegroundColor Green
Write-Host ""
