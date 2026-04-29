# Smart Parking System - Setup Guide

This Java application implements the Smart Parking System using Swing for the GUI and MySQL for the database backend. It strictly fulfills the lab requirements of creating user categories, minimum 4 tables, login UIs, and full CRUD (save, delete, update, display) operations.

## Prerequisites
1. **Java Development Kit (JDK)**: Ensure you have JDK 8 or higher installed. (You're using VS Code, so this is likely already set up).
2. **MySQL Database**: Ensure you have XAMPP, WAMP, or a standalone MySQL server installed and running.
3. **MySQL JDBC Driver**: You need the `mysql-connector-j-8.x.x.jar` to connect Java with MySQL. 
    * If you don't have it, you can download it from: https://dev.mysql.com/downloads/connector/j/ 
    * Simply add this `.jar` file to your project's classpath (In VS Code, typically by creating a `lib` folder and adding the JAR there, and adding it to your Java Build Path).

## Step 1: Database Setup
1. Open your MySQL client (e.g., phpMyAdmin or MySQL Workbench).
2. Open the `database.sql` file provided in this project.
3. Copy the entire content and execute it as a SQL script.
   * This will create the `smart_parking` database, the 4 tables (`users`, `vehicles`, `parking_spots`, `parking_transactions`).
   * It will also automatically insert two default users for testing:
     * **Admin Login**: Username: `admin`, Password: `admin`
     * **Customer Login**: Username: `customer1`, Password: `pass123`

## Step 2: Database Configuration
1. Open `src/smartparking/DatabaseConnection.java`.
2. Find the static strings for `URL`, `USER`, and `PASSWORD`.
3. If your MySQL server uses a password for the `root` user, change the `PASSWORD` variable here. 
   * (e.g., `private static final String PASSWORD = "yourpassword";`)

## Step 3: Run the Application
1. Compile and run `src/smartparking/Main.java`.
2. The Login UI will appear. 
3. Log in using `admin / admin`. You'll see the **Admin Dashboard**.
    * Here you can manage Parking Spots. Add a spot ID like "A1", set it to "Available", and click "Save". Try selecting it, changing its status, and clicking "Update" or "Delete". Click "Display / Refresh" to load data from the DB.
4. Close the app and re-run.
5. Log in using `customer1 / pass123`. You'll see the **Customer Dashboard**.
    * Here you can register your vehicles (Save your license plate), view your registered vehicles, update, or delete them.
    * You can also view a real-time list of all available parking spots.

## Project Structure
* `Main.java`: The entry point.
* `DatabaseConnection.java`: Manages the JDBC connection.
* `LoginUI.java`: Connects to DB, verifies user credentials and role, and redirects to the correct dashboard.
* `AdminUI.java`: Full CRUD interface for parking spots.
* `CustomerUI.java`: Interface for customers to manage their vehicles and find parking.
