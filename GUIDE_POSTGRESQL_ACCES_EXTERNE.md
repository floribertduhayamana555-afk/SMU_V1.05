# Guide Configuration PostgreSQL pour Accès Externe

## 1. Modifier postgresql.conf

Fichier: `C:\Program Files\PostgreSQL\15\data\postgresql.conf` (vérifiez votre version)

Cherchez et modifiez:
```conf
# Écouter sur toutes les interfaces
listen_addresses = '*'
# Ou spécifiez votre IP locale:
# listen_addresses = '10.186.187.113'

# Port
port = 5432
```

## 2. Modifier pg_hba.conf

Fichier: `C:\Program Files\GitHub\15\data\pg_hba.conf`

Ajoutez cette ligne pour autoriser votre ami:
```conf
# TYPE  DATABASE        USER            ADDRESS                 METHOD
host    all             all             0.0.0.0/0               md5
```

Ou plus sécurisé (autoriser uniquement une IP spécifique):
```conf
host    all             all             IP_AMI_KIRUNDO/32       md5
```

## 3. Redémarrer PostgreSQL

Services Windows:
- Ouvrez "Services" (services.msc)
- Cherchez "postgresql-x64-15"
- Clic droit > Redémarrer

## 4. Configurer Port Forwarding sur Routeur

Accédez à votre routeur via: `http://10.10.8.254`

Ajoutez des règles de port forwarding:
- Port externe: 5432 → Port interne: 5432 → IP locale: 10.186.187.113
- Port externe: 6000 → Port interne: 6000 → IP locale: 10.186.187.113
- Port externe: 6001 → Port interne: 6001 → IP locale: 10.186.187.113
- ... (répéter pour 6002, 6003, 6004, 6005, 6006, 6007, 6009)

## 5. Configurer Firewall Windows

Ouvrir PowerShell en administrateur:
```powershell
# Autoriser PostgreSQL
New-NetFirewallRule -DisplayName "PostgreSQL" -Direction Inbound -LocalPort 5432 -Protocol TCP -Action Allow

# Autoriser ports Spring Boot
New-NetFirewallRule -DisplayName "Spring Boot Gateway" -Direction Inbound -LocalPort 6000 -Protocol TCP -Action Allow
New-NetFirewallRule -DisplayName "Spring Boot Auth" -Direction Inbound -LocalPort 6001 -Protocol TCP -Action Allow
New-NetFirewallRule -DisplayName "Spring Boot Settings" -Direction Inbound -LocalPort 6002 -Protocol TCP -Action Allow
New-NetFirewallRule -DisplayName "Spring Boot Purchases" -Direction Inbound -LocalPort 6003 -Protocol TCP -Action Allow
New-NetFirewallRule -DisplayName "Spring Boot Stocks" -Direction Inbound -LocalPort 6004 -Protocol TCP -Action Allow
New-NetFirewallRule -DisplayName "Spring Boot Invoices" -Direction Inbound -LocalPort 6005 -Protocol TCP -Action Allow
New-NetFirewallRule -DisplayName "Spring Boot Banks" -Direction Inbound -LocalPort 6006 -Protocol TCP -Action Allow
New-NetFirewallRule -DisplayName "Spring Boot Controls" -Direction Inbound -LocalPort 6007 -Protocol TCP -Action Allow
New-NetFirewallRule -DisplayName "Spring Boot Operations" -Direction Inbound -LocalPort 6009 -Protocol TCP -Action Allow
```

## 6. Tester la connexion

Depuis PowerShell (Windows):
```powershell
Test-NetConnection -ComputerName VOTRE_IP_PUBLIQUE -Port 5432
```

Ou:
```powershell
New-Object System.Net.Sockets.TcpClient("VOTRE_IP_PUBLIQUE", 5432)
```

Depuis Linux/Mac:
```bash
telnet VOTRE_IP_PUBLIQUE 5432
```

## Résumé des étapes

1. Trouver IP publique: `curl ifconfig.me`
2. Remplacer `VOTRE_IP_PUBLIQUE` dans tous les fichiers `application-prod.yml`
3. Configurer PostgreSQL (postgresql.conf, pg_hba.conf)
4. Configurer port forwarding sur routeur
5. Configurer firewall Windows
6. Démarrer les services avec profil prod: `java -jar app.jar --spring.profiles.active=prod`
