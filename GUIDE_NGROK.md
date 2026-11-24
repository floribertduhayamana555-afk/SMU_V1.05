# Guide Utilisation Ngrok pour Exposer Services SMU

Ngrok est une solution simple pour exposer vos services localement sans configurer le routeur.

## 1. Installer Ngrok

Téléchargez ngrok depuis: https://ngrok.com/download

Ou via Chocolatey:
```powershell
choco install ngrok
```

Connectez-vous à votre compte ngrok:
```powershell
ngrok config add-authtoken VOTRE_AUTH_TOKEN
```

## 2. Configuration Ngrok pour Multi-Ports

Créez un fichier `ngrok.yml` dans `D:\VIRUS\SMU_V1.04-master\`:

```yaml
version: "2"
authtoken: VOTRE_AUTH_TOKEN

tunnels:
  gateway:
    addr: 6000
    proto: http
    bind_tls: true
  
  auth:
    addr: 6001
    proto: http
    bind_tls: true
  
  settings:
    addr: 6002
    proto: http
    bind_tls: true
  
  purchases:
    addr: 6003
    proto: http
    bind_tls: true
  
  stocks:
    addr: 6004
    proto: http
    bind_tls: true
  
  invoices:
    addr: 6005
    proto: http
    bind_tls: true
  
  banks:
    addr: 6006
    proto: http
    bind_tls: true
  
  controls:
    addr: 6007
    proto: http
    bind_tls: true
  
  operations:
    addr: 6009
    proto: http
    bind_tls: true
  
  postgres:
    addr: 5432
    proto: tcp
```

## 3. Démarrer Ngrok

Depuis le dossier du fichier de configuration:
```powershell
ngrok start --all --config ngrok.yml
```

Ou démarrer un tunnel individuel:
```powershell
ngrok http 6000
```

## 4. Obtenir les URLs Publiques

Ngrok affichera des URLs comme:
- `https://abc123.ngrok-free.app` → http://localhost:6000
- `tcp://0.tcp.ngrok-free.app:12345` → localhost:5432

## 5. Mettre à Jour Configuration Spring Boot

Modifiez les fichiers `application-prod.yml` pour utiliser les URLs ngrok:

**Exemple GATEWAY:**
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: auth-service
          uri: https://abc123.ngrok-free.app
          predicates:
            - Path=/api/v1/smu/league/auth/**
```

**Exemple AUTHE (PostgreSQL):**
```yaml
spring:
  r2dbc:
    url: r2dbc:postgresql://0.tcp.ngrok-free.app:12345/AUTH
```

## 6. Alternative: Utiliser ngrok pour PostgreSQL uniquement

Si vous voulez garder PostgreSQL local et exposer seulement les services HTTP:

```powershell
# Terminal 1: Exposer Gateway
ngrok http 6000

# Terminal 2: Exposer Auth
ngrok http 6001

# ... etc pour chaque service
```

## 7. Configuration Simplifiée avec ngrok

Puisque ngrok change l'URL à chaque démarrage, vous pouvez utiliser un sous-domaine personnalisé (payant) ou:

### Option A: Sous-domaine personnalisé (ngrok payant)
```yaml
tunnels:
  gateway:
    addr: 6000
    proto: http
    hostname: votre-app.ngrok-free.app
    bind_tls: true
```

### Option B: Script de mise à jour automatique

Créez un script PowerShell qui met à jour les fichiers de configuration avec les URLs ngrok actuelles.

## 8. Pour votre ami à Kirundo

Donnez-lui les URLs ngrok:
- Gateway: `https://votre-url.ngrok-free.app`
- Il peut faire des requêtes POST/GET normalement
- Les données seront stockées dans votre PostgreSQL local

## Avantages de Ngrok

- ✅ Pas besoin de configurer le routeur
- ✅ Pas besoin d'IP publique statique
- ✅ HTTPS automatique
- ✅ Tunnel sécurisé
- ✅ Facile à tester

## Inconvénients

- ❌ URL change à chaque redémarrage (sauf plan payant)
- ❌ Limitation de bande passante (plan gratuit)
- ❌ PostgreSQL via ngrok peut être lent (TCP tunnel)
