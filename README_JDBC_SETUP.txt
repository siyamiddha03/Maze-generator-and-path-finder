MAZE GENERATOR & PATH FINDER - JDBC + MYSQL VERSION
===================================================

WHAT WAS ADDED
--------------
1. DatabaseManager.java uses JDBC to connect Java with MySQL.
2. On starting the game, the program attempts to connect to MySQL.
3. After the player reaches the exit and BFS/DFS finish, the result is saved.
4. The last 10 saved results are displayed from MySQL.
5. PreparedStatement is used for inserting player data.

SAVED FIELDS
------------
Player name, maze rows/columns, player's moves, user's unique visited cells,
BFS path length/visited cells/execution time, DFS path length/visited cells/
execution time, and date/time.

STEP 1 - CREATE DATABASE
------------------------
Open MySQL Workbench, connect to your local MySQL server, open setup_database.sql
and execute it. The Java program creates the game_results table automatically.

STEP 2 - ADD MYSQL JDBC DRIVER
------------------------------
Download MySQL Connector/J from the official MySQL website:
https://dev.mysql.com/downloads/connector/j/

Choose the Platform Independent ZIP, extract it, and copy the
mysql-connector-j-<version>.jar file into this project's lib folder.
Create the lib folder if it does not exist.

STEP 3 - SET YOUR MYSQL PASSWORD
--------------------------------
Open DatabaseManager.java and change:
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "YOUR_MYSQL_PASSWORD";

Use the password you normally enter for your local MySQL root account.
If your MySQL user is not root, change DB_USER too.

STEP 4 - COMPILE AND RUN (WINDOWS POWERSHELL)
---------------------------------------------
Open PowerShell in this project folder.

Compile:
    javac -cp ".;lib\mysql-connector-j-<version>.jar" *.java

Run:
    java -cp ".;lib\mysql-connector-j-<version>.jar" Main

Replace <version> with the actual version in the JAR filename.
Keep the JAR filename exactly as downloaded.

IMPORTANT
---------
- Do not use plain `javac *.java` for this JDBC version; the MySQL Connector/J
  JAR must be on the classpath.
- The maze gameplay and BFS/DFS logic are kept as before.
- If MySQL is not running or credentials are incorrect, the game still runs,
  but the result will not be saved.
- Never share your MySQL password publicly.

JDBC CONCEPTS FOR VIVA
----------------------
DriverManager.getConnection(): establishes the database connection.
Connection: represents the connection to MySQL.
PreparedStatement: executes a parameterized INSERT safely.
ResultSet: reads rows returned by SELECT.
SQLException: handles database-related errors.
CREATE TABLE IF NOT EXISTS: creates the result table when it is missing.
