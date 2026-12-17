# TP3 ShopSmart — GestionnaireCommandeShopSmart

Refactoring Extract Method / Extract Class / Introduce Interface d'une
classe qui traite une commande ShopSmart de bout en bout et persiste en
MySQL (JDBC pur, aucun framework).

Le projet cible **Java 25 LTS** (voir `.java-version`). Vérifier que le
JDK 25 est installé avec `java -version` et `javac -version` avant de
compiler.

```text
TP3_ShopSmart/
├── .java-version             # Java 25 LTS
├── db/
│   ├── schema.sql            # table commandes + utilisateur applicatif
│   └── docker-compose.yml    # MySQL prêt à l'emploi (option recommandée)
├── legacy/
│   └── GestionnaireCommandeShopSmart.java   # code de départ
```


## 1. Préparer MySQL

### Option A — Docker (recommandée)

```bash
cd db
docker compose up -d
```

La base `shopsmart_tp`, la table `commandes` et l'utilisateur
`shopsmart` / `shopsmart_pwd` sont créés automatiquement au premier
démarrage (via `schema.sql`, monté dans le conteneur).


### Option B — MySQL déjà installé (testée)

```bash
mysql -u root -p < db/schema.sql
```

Ce script crée la base, la table, et l'utilisateur `shopsmart` /
`shopsmart_pwd` avec authentification `mysql_native_password` (voir
note ci-dessous).

## 2. Le driver JDBC

Le code n'utilise QUE l'API JDBC standard (`java.sql.*`) — il faut juste
un `.jar` driver sur le classpath au moment de la compilation/exécution.
Deux choix équivalents :

- **MySQL Connector/J** (driver officiel Oracle) — à télécharger depuis
  [dev.mysql.com/downloads/connector/j](https://dev.mysql.com/downloads/connector/j/)
  (choisir "Platform Independent", fichier `.zip` ou `.tar.gz`, puis
  prendre le `.jar` à l'intérieur).
- **MariaDB Connector/J** — pleinement compatible avec un serveur MySQL
  (même protocole réseau). Sur une machine Linux avec `apt`, le plus
  simple :
  ```bash
  sudo apt-get install libmariadb-java
  # le driver se trouve ensuite dans /usr/share/java/mariadb-java-client.jar
  ```
  C'est ce driver que j'ai utilisé pour tester ce TP.

Compiler et exécuter en ajoutant le `.jar` au classpath, par exemple :

```bash
cd legacy
javac --release 25 GestionnaireCommandeShopSmart.java
# Linux / macOS
java -cp .:/usr/share/java/mariadb-java-client.jar GestionnaireCommandeShopSmart
# Windows
java -cp ".;..\mysql-connector-j-26.7.0\mysql-connector-j-26.7.0.jar" GestionnaireCommandeShopSmart
```

### Note sur l'authentification MySQL 8

MySQL 8 utilise par défaut `caching_sha2_password`, que certains anciens
drivers (dont MariaDB Connector/J 2.x) ne gèrent pas sans configuration
supplémentaire (erreur `RSA public key is not available client side`).
`schema.sql` crée donc l'utilisateur `shopsmart` directement en
`mysql_native_password`, ce qui évite le problème avec tous les
drivers. Si vous rencontrez quand même cette erreur avec un autre
driver, deux solutions : régénérer l'utilisateur avec
`ALTER USER 'shopsmart'@'localhost' IDENTIFIED WITH mysql_native_password BY 'shopsmart_pwd';`,
ou ajouter `?allowPublicKeyRetrieval=true&useSSL=false` à l'URL JDBC.

## 3. Lancer le legacy code

```bash
cd legacy
javac GestionnaireCommandeShopSmart.java
java -cp .:/chemin/vers/driver.jar GestionnaireCommandeShopSmart
```

Vérifier ensuite en base :

```bash
mysql -u shopsmart -p shopsmart_tp -e "SELECT * FROM commandes;"
```
