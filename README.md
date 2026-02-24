# Tuotantoprosessi_JavaProj
Metropolia Group Project - a simulation of the production process for electric motor shafts using Java.

## Database Setup

The project uses MariaDB as the module.datasource engine.

You do NOT need to manually create tables or insert data.  
The application will automatically initialize the module.datasource on startup.

### Requirements
- MariaDB installed locally
- A module.datasource named tuotantoprosessi must exist
- A local MariaDB user named simulator must exist (see instructions below)

## Database Configuration

Each team member can use their own local MariaDB password.  
The project does NOT store any credentials in the source code.

### 1. Create your local configuration file

Create the file: src/main/resources/application.properties

Add your own module.datasource settings: 

db.url=jdbc:mariadb://localhost:3306/tuotantoprosessi
db.user=simulator
db.password=1234

This file is ignored by Git, so everyone can have their own version.

### 2. Create the module.datasource

You can create it with:

```sql
CREATE DATABASE tuotantoprosessi;
```

### 3. Create the user (only once)

You can create the user with:

```sql
CREATE USER 'simulator'@'localhost' IDENTIFIED BY '1234';
GRANT ALL PRIVILEGES ON tuotantoprosessi.* TO 'simulator'@'localhost';
FLUSH PRIVILEGES;
```

This user will be used by the Java application to access the module.datasource.

### 4. Run the project

On startup, the application will:

- read your application.properties
- connect to MariaDB
- automatically execute schema.sql
- create tables if they do not exist
- insert initial data

No manual SQL import is required.