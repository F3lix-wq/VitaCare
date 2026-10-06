# VitaCare

VitaCare is a desktop-based Patient Information Management
System developed using JavaFX and MySQL.

## Purpose

The system is designed to assist healthcare facilities in
managing patient demographic information, visit records,
and medical history.

## Technologies

* Java
* JavaFX
* FXML
* CSS
* MySQL
* JDBC
* Maven

## Main Features

* User authentication
* Patient registration
* Automatic Patient ID generation
* Automatic age calculation
* Patient search
* Patient record management
* Visit management
* Medical history management
* Dashboard

* \## Getting Started
* 
* \### Requirements
* 
* \- A recent JDK (the JavaFX 26 version in `pom.xml` needs a current JDK, so use the one your IDE project is set to)
* \- MySQL Server 8.x running on `localhost:3306`
* \- Maven (or use the included `mvnw` wrapper)
* 
* \### Database setup
* 
* 1\. Start MySQL.
* 2\. Run `VitaCare\_setup\_PatientDB.sql` to create the `vitacare\_login` database and its tables.
* 3\. Run `VitaCare\_setup\_UsersDB.sql` after adding a login account. The sample `INSERT` in that file is commented out. Uncomment it and change the username and password to your own.
* 
* \### Database password
* 
* The app reads the MySQL `root` password from an environment variable instead of the source code.
* 
* Windows (PowerShell):
* 
* ```powershell
* setx VITACARE\_DB\_PASSWORD "your-mysql-password"
* ```
* 
* Close and reopen your terminal or IDE afterwards so it picks up the new value.
* 
* \### Running the app
* 
* From the project root:
* 
* ```powershell
* .\\mvnw clean javafx:run
* ```
* 
* Or open the folder in IntelliJ IDEA, let Maven load the project, and run `Launcher.java`.

