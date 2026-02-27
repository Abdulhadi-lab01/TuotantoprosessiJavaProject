# Tuotantoprosessi_JavaProj
Metropolia UAS group project: a simulation of the production process for electric motor shafts. 
The application models manufacturing stages, performs technical calculations, stores results in 
a relational database, and provides a foundation for future statistical visualization.

The project is built with JavaFX, MariaDB, and a modular architecture. 
Task management is organized via GitHub Projects (Kanban).

## 🎯 Project Goals
- simulate the manufacturing workflow of electric motor components
- implement calculation logic and result processing
- store simulation data in a relational database
- provide a user interface for running simulations and viewing data
- prepare the foundation for future analytics and visualization modules

## ⚙️ Core Features
- simulation of the production process
- automatic database initialization
- saving simulation results to MariaDB
- data processing for further analysis
- modular structure for future UI and statistics expansion

## 🧱 Technologies Used
- Java 17+
- JavaFX
- MariaDB
- JDBC
- Maven
- GitHub Projects (Kanban)

## Process Flow Diagram
The following diagram illustrates the manufacturing workflow used in the simulation:

![process_b.png](src/main/resources/img/process_b.png)


## 🗄️ Database Setup

The project uses MariaDB as the model.datasource engine.

You do NOT need to manually create tables or insert data.  
The application will automatically initialize the model.datasource on startup.

### Requirements
- MariaDB installed locally
- A model.datasource named tuotantoprosessi must exist
- A local MariaDB user named simulator must exist (see instructions below)

## Database Configuration

Each team member can use their own local MariaDB password.  
The project does NOT store any credentials in the source code.

### 1. Create your local configuration file

Create the file: src/main/resources/application.properties

Add your own model.datasource settings: 

db.url=jdbc:mariadb://localhost:3306/tuotantoprosessi
db.user=simulator
db.password=1234

This file is ignored by Git, so everyone can have their own version.

### 2. Create the model.datasource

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

This user will be used by the Java application to access the model.datasource.

### 4. Run the project

On startup, the application will:

- read your application.properties
- connect to MariaDB
- automatically execute schema.sql
- create tables if they do not exist
- insert initial data

No manual SQL import is required.