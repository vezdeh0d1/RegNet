Web Application Project Template
---

Minimal web application project template (using Spring Boot, Spring MVC, Thymeleaf HTML template engine and H2 database) for the CAU Kiel software project

See README.md in [demo project](https://cau-git.rz.uni-kiel.de/ifi-ag-se/softwareprojekt/spring-demo.git) for further details how to setup and start this project

### How to use this template for your own project

- Replace "spring-template" by your own project name in files settings.gradle, Dockerfile, docker-compose.yml, .gitlab-ci.yml
- See build.gradle for all dependencies used by this project and adapt as needed
- Note that dependencies related to authentication (spring-boot-starter-security, thymeleaf-extras-springsecurity6, spring-security-test) are disabled for the beginning, just uncomment the lines to enable them

### How to start creating your project

#### Web backend (API) for Android app and separate frontend

- Design and implement your data model with plain Java classes (annotated with @Entity) with specific annotations for relations and constraints (see src/main/java/de/sopro/model in demo project)
- Define repository interfaces for data extending CrudRepository<DATA_CLASS, ID_TYPE> to access the database (see src/main/java/de/sopro/repository in demo project)
- Specify your API routes and methods (e.g., GET /api/book/{id} should return the Book instance with given ID)
- Implement REST controllers (annotated with @RestController) with request handlers for specified API routes and methods (see BookRestController.java and GenreRestController.java in src/main/java/de/sopro/controller in demo project)

#### Web application (incl. plain HTML-based frontend)

- All files in src/main/resources/static are served by default (e.g., image src/main/resources/static/images/se-logo.ico is served by GET /images/se-logo.ico)
- Implement controllers (annotated with @Controller) with request handlers to access web pages (e.g., GET / for home page, GET /register for registration page), returning the name of the HTML template page (e.g., "home", "register"; see src/main/java/de/sopro/controller in demo project)
- Implement HTML template pages in src/main/resources/templates (e.g., home.html, register.html), use static dummy data for the beginning
- Add control logic to request handlers in controller classes (request data from repositories, create, update or delete data), populate context (Model) for template engine
- Add Thymeleaf logic to HTML templates to create content dynamically from data in context
- Add authentication later, adapt UI and access for specific user roles
