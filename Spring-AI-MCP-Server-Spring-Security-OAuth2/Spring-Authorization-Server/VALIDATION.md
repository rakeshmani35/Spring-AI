# Validation status

- Source and configuration files generated for Java 17 and Spring Boot 3.5.15.
- POM XML and Postman collection JSON parsed successfully.
- Maven 3.9.9 bootstrap was obtained for a build attempt. Maven could not resolve the Spring Boot parent from Maven Central in the execution environment (DNS/network connection failure). Compilation and the included Spring integration tests are therefore not verified here.
- Run mvn clean test in IntelliJ or on your Windows terminal with Maven Central access, then run AuthorizationServerApplication. Verify the metadata and token requests per README.md.
- Interactive Postman PKCE login has not been executed in this environment.
