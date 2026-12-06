# SpaceShare - Shared Workspace Resource Allocator

A menu-driven Core Java 17 college project for registering users, viewing
workspace resources, and booking resources stored in MySQL.

## Requirements

- JDK 17 or newer
- MySQL
- MySQL Connector/J JAR

## Set up the database

Run `database/schema.sql` in MySQL. It creates the `spaceshare` database and
adds two sample users and three sample resources.

Put the MySQL Connector/J JAR in `lib`. The commands below use a placeholder
JAR name; replace it with the name of the JAR you have. If your local MySQL
credentials differ from `root` with an empty password, update the `USER` and
`PASSWORD` constants in `src/com/spaceshare/dao/DBConnection.java`.

## Compile and run on Windows

Run these commands from the project root:

```powershell
$mysqlJar = "lib\mysql-connector-j-your-version.jar"
New-Item -ItemType Directory -Force out | Out-Null
$javaFiles = Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName }
javac -cp $mysqlJar -d out $javaFiles
java -cp "out;$mysqlJar" com.spaceshare.main.SpaceShareApp
```

The app writes a text receipt for each successful booking to the `receipts`
folder and can write all bookings to `report.txt` from the menu. A daemon
background thread checks every 30 seconds and marks expired active bookings
as completed.

## Core Java concepts demonstrated

- Packages and classes for models, exceptions, database access, services, and the menu
- Encapsulation with private model fields and public getters
- An abstract `Resource` class, concrete resource subclasses, and polymorphic pricing
- The `Payable` interface and overloaded `BookingService.createBooking` methods
- Custom checked exceptions handled with `try`, `catch`, and `finally`
- A daemon booking-expiry thread, a `volatile` stop flag, and synchronized booking
- `BufferedWriter` file handling to write booking reports
- `ArrayList` collections for users and bookings, plus a `HashMap` resource index
- JDBC with `PreparedStatement`, generated keys, and a booking transaction
- File handling to create a booking receipt