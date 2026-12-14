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

### EventPanel.java

This class provides the interface for managing
event information.

### RegistrationPanel.java

This class provides the interface for managing
participant registration and ticketing operations.

## 6. System Workflow Diagram

![System Workflow Diagram](images/workflow.png)

Figure 1. System workflow of our Event Registration and Ticketing System.


The user interacts with the system through MainFrame.
The EventPanel is used to manage events, while the
RegistrationPanel handles registration and check-in.

The EventManager processes and validates user inputs.
The DatabaseManager saves and retrieves information
from the SQLite database. The model classes represent
the event and participant information.


## 7. Sample Ticketing and Attendance Reports

The following fictional records demonstrate how
our system is expected to handle registration,
ticketing, and attendance.

### Event Information

| Information | Details |
|---|---|
| Event Name | Design Talk |
| Event Date | December 20, 2026 |
| Maximum Capacity | 2 |
| Registered Participants | 2 |
| Remaining Slots | 0 |

### Participant List

| Name | Ticket Number | Status |
|---|---|---|
| Ana | TKT-A12B34CD | Present |
| Ben | TKT-E56F78AB | Absent |

### Attendance List

| Name | Ticket Number | Status |
|---|---|---|
| Ana | TKT-A12B34CD | Present |

### Event Capacity

Since the event has a maximum capacity of two
participants, another registration should not
be accepted.

Expected error message:
"Event capacity is full!"

The records above are sample data. Actual results
will be documented after testing the application.


## 8. GUI Screenshots and Captions

The following screenshots show the actual results
of our team's application testing.

### 8.1 Entering Event Information

![Event Form](images/event-before.png)

Figure 2. The organizer enters the event name,
date, and initial capacity using the event form.

### 8.2 Saved Event

![Saved Event](images/event-created.png)

Figure 3. The Design Talk event appears in the
event table with ID 1, a date of December 20,
2026, and a saved capacity of three participants.

### 8.3 First Participant Registration

![First Registration](images/ticket-1.png)

Figure 4. Tranks Christian Rentucan successfully
registered and received ticket TKT-CFE786B4.

### 8.4 Second Participant Registration

![Second Registration](images/tickets.png)

Figure 5. Paul Gabison successfully registered
and received ticket TKT-9382AC82.

### 8.5 Third Participant Registration

![Third Registration](images/ticket-3.png)

Figure 6. Eil Crisher Ngujo successfully registered
and received ticket TKT-804FCEE5.

### 8.6 Participant List

![Participant List](images/participants.png)

Figure 7. The system displays all three registered
participants with their respective ticket numbers.
Their initial attendance status is Absent.

### 8.7 Attendance Recording

![Attendance Recording](images/attendance.png)

Figure 8. Tranks and Paul were marked as Present,
while Eil remained Absent.

### 8.8 Event Capacity Validation

![Capacity Validation](images/full-event.png)

Figure 9. The system rejected the fourth participant
because the event had already reached its maximum
capacity. It displayed the message "Event capacity
is full!"

## 9. Team Member Contributions

### Paul Mcartney Gabison

- Created the initial Person, Participant,
  and Event model classes.
- Created ModelTest.java to test the model classes.
- Prepared the project documentation.
- Created the system workflow diagram.
- Organized the sample reports and GUI screenshots.
- Participated in reviewing the team's code.

### Eil Crisher Ngujo

- Developed the SQLite database integration.
- Created DatabaseManager and EventManager.
- Implemented event validation and capacity checking.
- Developed participant registration, ticket
  generation, and attendance recording.
- Created test cases for the system.
- Provided screenshots of the application testing.

### Tranks Christian Rentucan

- Developed the graphical user interface using
  Java Swing.
- Created MainFrame, EventPanel, and
  RegistrationPanel.
- Designed the event and registration forms.
- Organized the interface for easier navigation.
- Worked on connecting the GUI to the system backend.

Each member contributed to the development of
the system through coding, testing, documentation,
and collaboration using this GitHub.

