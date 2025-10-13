# shopApp

This is a Spring Boot backend project scaffold for `shopApp` (package `com.yash.shopapp`).

## Notes

- Java 17, Spring Boot 3.1.4
- Uses MySQL. Update `application.properties` with DB credentials (default: root/root).
- Replace `jwt.secret` in `application.properties` with a secure secret.
- Upload directory is `uploads/` relative to app working dir.
- Import into IntelliJ as a Maven project.

## What I included

- Entities, repositories, DTOs
- JWT-based security (Auth endpoints)
- Product CRUD with image upload handling
- Exception handling
- ModelMapper config
- Sample SQL to create roles

## Next steps

If you want, I can:
- expand cart/order endpoints and services fully,
- add unit & integration tests,
- produce a ready-to-run ZIP with an application runner to seed roles/admin user,
- or generate the full set of controllers/services that are currently skeletons.

