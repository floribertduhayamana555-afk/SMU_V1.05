# SMU Microservices - Swagger UI Links

## Documentation API

AccÃ©dez Ã  la documentation Swagger de chaque microservice via les liens ci-dessous:

| Microservice | Port | Lien Swagger |
|--------------|------|--------------|
| **API Gateway** | 6000 | http://192.168.10.129:6000/webjars/swagger-ui/index.html#/ |
| **Auth Service** | 6001 | http://192.168.10.129:6001/webjars/swagger-ui/index.html#/ |
| **Settings Service** | 6002 | http://192.168.10.129:6002/webjars/swagger-ui/index.html#/ |
| **Purchases Service** | 6003 | http://192.168.10.129:6003/webjars/swagger-ui/index.html#/ |
| **Stocks Service** | 6004 | http://192.168.10.129:6004/webjars/swagger-ui/index.html#/ |
| **Invoices Service** | 6005 | http://192.168.10.129:6005/webjars/swagger-ui/index.html#/ |
| **Bank Service** | 6006 | http://192.168.10.129:6006/webjars/swagger-ui/index.html#/ |
| **Controls Service** | 6007 | http://192.168.10.129:6007/webjars/swagger-ui/index.html#/ |
| **Operations Service** | 6009 | http://192.168.10.129:6009/webjars/swagger-ui/index.html#/ |
| **Operations Service** | 6010 | http://192.168.10.129:6010/webjars/swagger-ui/index.html#/ |

## Notes

- Adresse IP dÃ©tectÃ©e automatiquement: **192.168.10.129**
- Assurez-vous que tous les microservices sont dÃ©marrÃ©s
- VÃ©rifiez que le pare-feu Windows autorise les connexions sur ces ports

## Configuration Pare-feu

Si vous rencontrez des problÃ¨mes de connexion, exÃ©cutez ces commandes en tant qu'administrateur:

`powershell
netsh advfirewall firewall add rule name="SMU Microservices - Port 6000" dir=in action=allow protocol=TCP localport=6000
netsh advfirewall firewall add rule name="SMU Microservices - Port 6001" dir=in action=allow protocol=TCP localport=6001
netsh advfirewall firewall add rule name="SMU Microservices - Port 6002" dir=in action=allow protocol=TCP localport=6002
netsh advfirewall firewall add rule name="SMU Microservices - Port 6003" dir=in action=allow protocol=TCP localport=6003
netsh advfirewall firewall add rule name="SMU Microservices - Port 6004" dir=in action=allow protocol=TCP localport=6004
netsh advfirewall firewall add rule name="SMU Microservices - Port 6005" dir=in action=allow protocol=TCP localport=6005
netsh advfirewall firewall add rule name="SMU Microservices - Port 6006" dir=in action=allow protocol=TCP localport=6006
netsh advfirewall firewall add rule name="SMU Microservices - Port 6007" dir=in action=allow protocol=TCP localport=6007
netsh advfirewall firewall add rule name="SMU Microservices - Port 6009" dir=in action=allow protocol=TCP localport=6009
` 

---

*Fichier gÃ©nÃ©rÃ© automatiquement le: 2026-12-05 12:42:03*
*Adresse IP: 192.168.10.129*

