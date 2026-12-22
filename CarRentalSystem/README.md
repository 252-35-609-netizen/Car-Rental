# Car Rental System

A simple desktop application made with Java Swing.

## Features

- Add, update, delete and search vehicles
- Two vehicle types: Car and Bike
- Rent a vehicle and see the total bill
- Return a rented vehicle
- A Tk 500 service charge is added to car rentals

## Project Structure

- `main` starts the program
- `model` has Vehicle, Car and Bike
- `service` has RentalService
- `ui` has CarRentalGUI

## How to Run

In Eclipse: File > Import > Existing Projects into Workspace, then run `Main.java`.

From the terminal (JDK 8 or newer):

```
javac -d bin src/main/Main.java src/model/*.java src/service/*.java src/ui/*.java
java -cp bin main.Main
```

Data is not saved after the program is closed.
