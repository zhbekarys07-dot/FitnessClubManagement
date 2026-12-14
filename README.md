
# Fitness Club Management System

## Description

A console-based Java application for managing a fitness club,
clients, memberships, gym occupancy and visit history.

## Requirements

- Java JDK 17 or 21
- VS Code
- Extension Pack for Java

## Features

- Client registration and automatic ID generation
- Four membership tariffs
- Membership expiration and visit limits
- Check-in and check-out
- Gym occupancy monitoring
- Personal and general visit history
- Client sorting using Comparator
- Statistics using Stream API
- Custom exception and data validation
- TXT file storage and automatic data loading

## Java concepts

- Encapsulation
- Inheritance
- Polymorphism
- Interfaces
- Generics
- ArrayList and HashMap
- Comparator
- Exception handling
- File handling
- Stream API

## Compile

From the project root:

    cd src
    javac *.java

## Run

    java Main

## Run tests

    java ProjectTest

## Data storage

Data is automatically saved to src/data/club.txt when the
application is started from the src directory.

The file stores clients, memberships, revenue and visit history.

The application automatically loads saved data on startup.

## Limitations

- Console interface
- No real payment integration
- No password authentication
- Tariffs are predefined
- Single-user local application
