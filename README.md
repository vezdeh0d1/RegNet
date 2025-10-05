# Melderegister Platform

## Project Overview

This project was developed as part of the **Software Project Summer 2025** course at **Christian-Albrechts-University of Kiel (CAU Kiel)** in cooperation with the German IT company **adesso**.

It was built by a team of eight members:  
six developers focused on the **back-end** (based on Spring Boot), while my colleague and I were responsible for the **front-end**, consisting of a **web interface and an Android application**.

The goal was to create a **digital registration and management platform** enabling data exchange between administrative institutions.  
The system allows administrators to configure reporting forms for various types of objects (e.g., dogs, events), users to submit and revise reports, and supports an approval workflow.

All server components run via **Docker Compose**, the project includes **Continuous Integration with GitLab CI**, and implements meaningful **automated test coverage**.

This repository also contains the official project assignment  
**“RegNet\dokumentation\aufgabenstellung.pdf”**, which served as the foundation for development.

---

## Features

- Web and Android applications for different user roles
- Configurable and exportable registration forms
- Object revision and approval workflow
- Trigger-based notifications for admins
- Continuous Integration with GitLab CI
- Dockerized setup for easy deployment

---

## Roles and Permissions

The system defines three main roles with different permissions:

- **Admin** – can create, configure, and manage registration forms.  
  Admins can approve or reject user-submitted objects, define trigger conditions (e.g., “a dog heavier than 50 kg”), and receive system notifications.

- **User** – can fill out available registration forms to submit new objects (e.g., a dog or event).  
  Users can **edit or delete** their own submissions and **create revisions** of their previously submitted objects.

- **Reporter** – has **read-only access** to all submitted objects from all users across all forms.  
  This role is intended for administrative supervision and auditing.

---

## Tech Stack

- **Back-end:** Spring Boot, Java, Gradle
- **Front-end:** Quasar / Vue.js
- **Mobile:** Android (min. Android 11)
- **Database:** MySQL
- **Containerization:** Docker, Docker Compose
- **CI/CD:** GitLab CI

---

## Screenshots

<table>
  <tr>
    <td><img src="./screenshots/anmeldung.png" alt="Anmeldung" width="400"/></td>
    <td><img src="./screenshots/registrierung.png" alt="registrierung" width="400"/></td>
  </tr>
  <tr>
    <td><img src="./screenshots/vorlage-erstellen.png" alt="Vorlage erstellen" width="400"/></td>
    <td><img src="./screenshots/meldeformular-speichern.png" alt="Meldeformular speichern" width="400"/></td>
  </tr>
  
</table>

---

## How to Run

Make sure Docker and Docker Compose are installed, then run:

```bash
docker compose up --build
```
