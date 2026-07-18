# RentACar Management System

## Overview
The RentACar Management System is a Java-based desktop application developed for the administration of car rental operations. Designed with a custom layered architecture, the software utilizes Java Swing for the graphical user interface (GUI) and relies on a flat-file database schema using Comma-Separated Values (CSV) for persistent data storage.

Repository Topics: `java`, `java-swing`, `desktop-application`, `car-rental`, `oop`, `layered-architecture`, `mvc`, `csv-database`, `xchart`, `junit4`.

## Architecture
The system architecture enforces a strict separation of concerns through the implementation of the following structural layers:

1. **Models Layer (`models`)**: Contains Plain Old Java Objects (POJOs) representing the core domain entities, including User, Vehicle, Rental, and Subscription.
2. **Service Layer (`manager`)**: Houses the business logic and CRUD operations. This layer implements the Singleton design pattern via a central `ManagerFactory` to ensure synchronized access to data instances across application threads.
3. **Data Access Layer (`data`)**: Manages file I/O operations, reading and writing to underlying CSV files for data persistence without requiring external database management systems.
4. **Presentation Layer (`gui`)**: Composed of Java Swing components. It maintains decoupling from the service layer by utilizing custom `TableModel` implementations to bind domain data to UI components.

## Core Mechanisms
- **Role-Based Access Control (RBAC)**: System functionalities and UI visibility are conditionally rendered based on the authenticated user's assigned role (Administrator, Agent, or Client).
- **Subscription Lifecycle Management**: Client accounts must maintain an active subscription status to reserve vehicles. The system handles subscription requests, agent approvals, and lifecycle tracking.
- **Automated Penalty Enforcement**: The `RentalManager` evaluates vehicle return dates against predefined rental periods. Late returns automatically trigger a penalty increment on the client's record. Accumulating more than five penalties results in an automatic system-level rejection of future subscription renewal requests by the `SubscriptionManager`.
- **Data Visualization**: Incorporates the `XChart` library to dynamically render analytical charts, providing metrics on agency revenues and fleet utilization.

## System Requirements
- Java Development Kit (JDK) version 17 or higher.
- Included dependencies located in the `lib/` directory (`xchart-3.8.8.jar`, `junit-4.13.2.jar`, `hamcrest-core-1.3.jar`).

## Build and Execution
The project utilizes the standard Java compiler, ensuring portability without the need for external build automation tools.

### Compilation
Navigate to the project root directory and execute the following command to compile source files into the `bin` directory:

```bash
javac --release 17 -d bin -cp "lib/*" -sourcepath src (Get-ChildItem -Path src -Filter *.java -Recurse -File).FullName
```

### Execution
Launch the application by executing the compiled `Main` class:

```bash
java -cp "bin;lib/*" app.Main
```

### Authentication
The system provisions a default administrator account upon initial launch:
- Username: `admin`
- Password: `admin123`

## Testing
The repository includes a suite of unit tests implemented using JUnit 4. These tests target the internal algorithms and validation logic within the manager layer. Execute the tests using the following command:

```bash
java -cp "bin;lib/*" org.junit.runner.JUnitCore test.PricelistManagerTest test.UserManagerTest test.VehicleManagerTest test.ReservationManagerTest
```

## License
Licensed under the MIT License. This software is provided as an open-source academic reference for structured, layered Java application design.
