# BiblioJDBCL3

Application console Java (JDBC pur, sans ORM) de gestion des livres et des
emprunts d'une bibliothèque universitaire.

## Prérequis

- Java 17 ou supérieur
- Maven
- Docker Desktop (PostgreSQL 15)

## 1. Créer la base de données

Lancer PostgreSQL :

```bash
docker compose up -d
```

Charger le schéma puis les données (PowerShell) :

```powershell
Get-Content sql\schema-postgres.sql -Encoding UTF8 | docker exec -i biblio-db psql -U biblio -d biblio_l3
Get-Content sql\data.sql -Encoding UTF8 | docker exec -i biblio-db psql -U biblio -d biblio_l3
```

Sous Linux / Mac / Git Bash :

```bash
docker exec -i biblio-db psql -U biblio -d biblio_l3 < sql/schema-postgres.sql
docker exec -i biblio-db psql -U biblio -d biblio_l3 < sql/data.sql
```

## 2. Configurer la connexion

Copier `src/main/resources/db.properties.example` en
`src/main/resources/db.properties`, puis adapter si besoin :

```properties
db.url=jdbc:postgresql://localhost:5433/biblio_l3
db.user=biblio
db.password=biblio
```

Le port est `5433` avec le `docker-compose.yml` fourni.
Le fichier `db.properties` n'est pas versionné (il est dans `.gitignore`).

## 3. Compiler et lancer

```bash
mvn clean package
mvn exec:java
```

## 4. Tests

Docker doit être démarré (les tests utilisent la base).

```bash
mvn test
```

Les tests couvrent notamment le rollback : un emprunt refusé ne modifie
ni le stock ni la table `loan`.

## Fonctionnalités

- Catégories, auteurs, livres, étudiants : CRUD et recherches
- Emprunts et retours dans une transaction (commit / rollback)
- Règles métier : exemplaire disponible, 3 emprunts maximum, aucun retard
- Pénalité de 100 FCFA par jour de retard
- Statistiques calculées en SQL (GROUP BY, COUNT, JOIN)

## Architecture

```
ui (menus console) -> service (règles métier) -> dao (JDBC) -> base de données
```

Aucune requête SQL en dehors de la couche `dao`.

## Structure

```
sql/                 scripts de création et de données
src/main/java/sn/isi/biblio/
  config/            connexion à la base
  model/             classes métier
  dao/               accès aux données (JDBC)
  service/           règles métier et transactions
  ui/                menus console
  exception/         DaoException, BusinessRuleException
```