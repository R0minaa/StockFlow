# StockFlow

StockFlow is a Java Swing inventory manager backed by MySQL.

## Requirements

- JDK 21
- MySQL Server
- Maven

Create a MySQL database named `stockflow_db` and configure the tables used by the application (`products`, `categories`, `suppliers`, and `stock_movements`).

Set connection settings before starting the app. The URL and username have local development defaults; set the password for your MySQL account:

```powershell
$env:STOCKFLOW_DB_URL = "jdbc:mysql://localhost:3306/stockflow_db"
$env:STOCKFLOW_DB_USER = "root"
$env:STOCKFLOW_DB_PASSWORD = "your-local-password"
mvn clean package
mvn exec:java -Dexec.mainClass="com.stockflow.App"
```

The app reads `STOCKFLOW_DB_URL`, `STOCKFLOW_DB_USER`, and `STOCKFLOW_DB_PASSWORD` from the environment. Do not commit real database credentials.
