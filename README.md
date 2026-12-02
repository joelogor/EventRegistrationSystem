Event Registration System
A backend application built with Java and Spring Boot for managing events and attendee registrations.

I developed this project to practise building REST APIs, working with relational databases, and applying a layered architecture in a real-world application.

Features

Create, view, update and delete events.
Register attendees for events.
Prevent duplicate registrations.
Enforce event capacity.
View all registrations or filter by attendee email.
Cancel registrations and allow re-registration.
Validate incoming requests and handle exceptions.
Technologies

Java
Spring Boot
Spring Data JPA / Hibernate
MySQL
Maven
JUnit 5 and Mockito
Swagger / OpenAPI
Project Structure

The application follows a layered architecture:

Controller → Service → Repository → Database

This separates API handling, business logic and database operations.

Getting Started

Clone the repository
git clone YOUR_REPOSITORY_URL
Create the database
CREATE DATABASE event_registration_db;
Configure your database credentials
Set DB_USERNAME and DB_PASSWORD as environment variables.

Run the application
mvn spring-boot:run
The application runs at http://localhost:8080.

API Documentation

Swagger UI is available at:

http://localhost:8080/swagger-ui/index.html

Use it to explore and test the available endpoints.

Running Tests

mvn test
The project currently has 15 passing registration tests, alongside the event tests.

About the Project:

This project has been a practical opportunity to improve my understanding of Spring Boot, REST API design, JPA relationships, validation, exception handling and automated testing.

Developer: Joel Ogor
