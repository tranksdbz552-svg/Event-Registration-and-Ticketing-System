# Event Registration and Ticketing System

## 1. Description of the project

Our project is an Event Registration and Ticketing System based on Java, which will help the organizers to manage events and participants.

The system is designed to make event registration easier by managing participant details, checking slot availability, issuing ticket numbers and recording attendance.

## 2. Problem Statement

Doing this manually can cause problems like duplicate registrations, missing participant records and overbooking.

Our system aims to reduce such problems by providing an organized way of handling event information, participant registration and attendance.

## 3. Intended Users

- **Event Organizers** - Manage event details and participant registrations.
- **School Staff** - Organize school activities, seminars, and other events.
- **Event Participants** - Register for events and receive ticket numbers.

## 4. Project Objectives

The objectives of our system are:

1. To create and manage event information.
2. To register participants for available events.
3. To prevent registration when an event reaches its maximum capacity.
4. To generate a unique ticket number for each successful registration.
5. To record and monitor event attendance.
6. To display participant and attendance lists.
7. To store event and registration records for future use.

## 5. Class Responsibilities

In our system we use different Java classes to organize
the program and separate or divide their responsibilities.

### Person.java
This interface defines the basic information about a person, such as their ID and name.

### Participant.java
This class represents a participant who can register
for an event. It implements the Person interface.

### Event.java
This class stores event information, including the
event ID, name, date, and maximum capacity.

### EventManager.java
This class handles event operations and checks user
inputs before saving information.

### DatabaseManager.java
This class manages the connection to the SQLite database.
It is responsible for saving and retrieving records.

### InvalidInputException.java
This class handles for invalid inputs by providing
understandable error messages.

### MainFrame.java
This class provides the Java Swing interface where
users can interact with the system.

### MainFrame.java

This class serves as the main window of the system.
It organizes the different panels of the application.

### EventPanel.java

This class provides the interface for managing
event information.

### RegistrationPanel.java

This class provides the interface for managing
participant registration and ticketing operations.


## 6. System Workflow Diagram

```mermaid
flowchart TD
    A[Event Organizer] --> B[MainFrame]
    B --> C[EventPanel]
    B --> D[RegistrationPanel]
    C --> E[EventManager]
    D --> E
    E --> F[DatabaseManager]
    F --> G[(SQLite Database)]
    E --> H[Model Classes]
    H --> I[Event]
    H --> J[Participant]
    J -->|implements| K[Person]
```

## 7. Sample Ticketing and Attendance Reports

*Fictional sample records will be added here.*

## 8. GUI Screenshots and Captions

*Actual screenshots will be inserted after testing the integrated system.*

## 9. Team Member Contributions

*To be completed based on each member's actual contributions.*
