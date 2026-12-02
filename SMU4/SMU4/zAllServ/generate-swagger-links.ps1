# Script pour générer le fichier SWAGGER_LINKS.md avec l'adresse IP actuelle

# Fonction pour obtenir l'adresse IP locale
function Get-LocalIPAddress {
    try {
        # Méthode principale: Via ipconfig (plus fiable)
        $ipconfigOutput = ipconfig /all
        foreach ($line in $ipconfigOutput) {
            if ($line -match "IPv4.*:\s*(\d+\.\d+\.\d+\.\d+)") {
                $ip = $matches[1]
                # Exclure loopback et adresses APIPA
                if ($ip -ne "127.0.0.1" -and $ip -notlike "169.254.*") {
                    Write-Host "Adresse IP détectée (ipconfig): $ip" -ForegroundColor Green
                    return $ip
                }
            }
        }
        
        # Fallback: Via Get-NetIPAddress
        $ips = Get-NetIPAddress -AddressFamily IPv4 | 
               Where-Object { 
                   $_.IPAddress -ne "127.0.0.1" -and
                   $_.IPAddress -notlike "169.254.*"
               } |
               Select-Object -ExpandProperty IPAddress
        
        if ($ips -and $ips.Count -gt 0) {
            $ip = $ips[0]
            Write-Host "Adresse IP détectée (Get-NetIPAddress): $ip" -ForegroundColor Green
            return $ip
        }
        
        # Dernier fallback: DNS
        $ipAddresses = [System.Net.Dns]::GetHostAddresses([System.Net.Dns]::GetHostName())
        foreach ($addr in $ipAddresses) {
            $ipStr = $addr.IPAddressToString
            if ($addr.AddressFamily -eq 'InterNetwork' -and !$addr.IsLoopback -and $ipStr -notlike "169.254.*") {
                Write-Host "Adresse IP détectée (DNS): $ipStr" -ForegroundColor Green
                return $ipStr
            }
        }
    } catch {
        Write-Host "Erreur lors de la détection de l'adresse IP: $_" -ForegroundColor Red
    }
    
    Write-Host "Adresse IP par défaut utilisée: localhost" -ForegroundColor Yellow
    return "localhost"
}

# Obtenir l'adresse IP
$ipAddress = Get-LocalIPAddress

# Construire le contenu du fichier markdown avec concaténation de chaînes
$content = "# SMU Microservices - Swagger UI Links`r`n`r`n"
$content += "## Documentation API`r`n`r`n"
$content += "Accédez à la documentation Swagger de chaque microservice via les liens ci-dessous:`r`n`r`n"
$content += "| Microservice | Port | Lien Swagger |`r`n"
$content += "|--------------|------|--------------|`r`n"
$content += "| **API Gateway** | 6000 | http://${ipAddress}:6000/webjars/swagger-ui/index.html#/ |`r`n"
$content += "| **Auth Service** | 6001 | http://${ipAddress}:6001/webjars/swagger-ui/index.html#/ |`r`n"
$content += "| **Settings Service** | 6002 | http://${ipAddress}:6002/webjars/swagger-ui/index.html#/ |`r`n"
$content += "| **Purchases Service** | 6003 | http://${ipAddress}:6003/webjars/swagger-ui/index.html#/ |`r`n"
$content += "| **Stocks Service** | 6004 | http://${ipAddress}:6004/webjars/swagger-ui/index.html#/ |`r`n"
$content += "| **Invoices Service** | 6005 | http://${ipAddress}:6005/webjars/swagger-ui/index.html#/ |`r`n"
$content += "| **Bank Service** | 6006 | http://${ipAddress}:6006/webjars/swagger-ui/index.html#/ |`r`n"
$content += "| **Controls Service** | 6007 | http://${ipAddress}:6007/webjars/swagger-ui/index.html#/ |`r`n"
$content += "| **Operations Service** | 6009 | http://${ipAddress}:6009/webjars/swagger-ui/index.html#/ |`r`n"
$content += "`r`n## Notes`r`n`r`n"
$content += "- Adresse IP détectée automatiquement: **${ipAddress}**`r`n"
$content += "- Assurez-vous que tous les microservices sont démarrés`r`n"
$content += "- Vérifiez que le pare-feu Windows autorise les connexions sur ces ports`r`n"
$content += "`r`n## Configuration Pare-feu`r`n`r`n"
$content += "Si vous rencontrez des problèmes de connexion, exécutez ces commandes en tant qu'administrateur:`r`n`r`n"
$content += "```powershell`r`n"
$content += "netsh advfirewall firewall add rule name=`"SMU Microservices - Port 6000`" dir=in action=allow protocol=TCP localport=6000`r`n"
$content += "netsh advfirewall firewall add rule name=`"SMU Microservices - Port 6001`" dir=in action=allow protocol=TCP localport=6001`r`n"
$content += "netsh advfirewall firewall add rule name=`"SMU Microservices - Port 6002`" dir=in action=allow protocol=TCP localport=6002`r`n"
$content += "netsh advfirewall firewall add rule name=`"SMU Microservices - Port 6003`" dir=in action=allow protocol=TCP localport=6003`r`n"
$content += "netsh advfirewall firewall add rule name=`"SMU Microservices - Port 6004`" dir=in action=allow protocol=TCP localport=6004`r`n"
$content += "netsh advfirewall firewall add rule name=`"SMU Microservices - Port 6005`" dir=in action=allow protocol=TCP localport=6005`r`n"
$content += "netsh advfirewall firewall add rule name=`"SMU Microservices - Port 6006`" dir=in action=allow protocol=TCP localport=6006`r`n"
$content += "netsh advfirewall firewall add rule name=`"SMU Microservices - Port 6007`" dir=in action=allow protocol=TCP localport=6007`r`n"
$content += "netsh advfirewall firewall add rule name=`"SMU Microservices - Port 6009`" dir=in action=allow protocol=TCP localport=6009`r`n"
$content += "``` `r`n"
$content += "`r`n---`r`n`r`n"
$content += "*Fichier généré automatiquement le: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")*`r`n"
$content += "*Adresse IP: ${ipAddress}*`r`n"

# Écrire le fichier
$scriptPath = Split-Path -Parent $MyInvocation.MyCommand.Path
$filePath = Join-Path $scriptPath "SWAGGER_LINKS.md"
$content | Out-File -FilePath $filePath -Encoding UTF8

Write-Host "Fichier SWAGGER_LINKS.md généré avec succès!" -ForegroundColor Green
Write-Host "Adresse IP utilisée: $ipAddress" -ForegroundColor Yellow
Write-Host "Chemin du fichier: $filePath" -ForegroundColor Cyan
