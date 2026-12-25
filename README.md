# Employee API First — Java 17 / Spring Boot

A contract-first alternative to the previous Employee OpenAPI code-first project.
OpenAPI 3.0.3 is the source of truth. The Maven plugin generates Java API interfaces
and DTO classes automatically; your handwritten controller implements the generated interface.
No handwritten duplicate DTOs or route annotations.

## 1. Prerequisites and versions
- JDK 17
- Maven 3.9.x recommended (IntelliJ bundled Maven works)
- Spring Boot 3.5.7
- OpenAPI Generator 7.15.0
- Springdoc OpenAPI 2.8.13
- H2 embedded database (no Docker or external DB required)

Versions are pinned for reproducibility, not claimed to be latest.

## 2. Open and generate
Extract the ZIP. In IntelliJ IDEA choose File > Open and select the extracted
springboot-employee-openapi-first/pom.xml (open as project). Set Project SDK and Maven runner JDK to 17.

From the project root:
```bash
mvn clean generate-sources
```

Inspect generated code:
```text
target/generated-sources/openapi/src/main/java/com/example/employee/generated/
    api/EmployeesApi.java
    model/EmployeeRequest.java
    model/EmployeeResponse.java
    model/ApiError.java
```

These files are intentionally not manually maintained or shipped under src/main/java.
If IntelliJ initially highlights generated imports in red, reload Maven after generation.
If necessary, mark target/generated-sources/openapi/src/main/java as Generated Sources Root.
Do not edit generated files. Maven regenerates them from YAML.

## 3. Build, test, run
```bash
mvn clean test
mvn package
mvn spring-boot:run
```

Alternatively, run EmployeeApplication.java from IntelliJ after generation,
or run the packaged app using:
```bash
java -jar target/springboot-employee-openapi-first-1.0.0.jar
```

## 4. Where to look
| URL | Purpose |
|---|---|
| http://localhost:8080/swagger-ui/index.html | Interactive Swagger UI, reading the original YAML |
| http://localhost:8080/openapi.yaml | Authoritative, handwritten API contract |
| http://localhost:8080/v3/api-docs | Secondary, runtime-generated view for comparison (not the contract source) |
| http://localhost:8080/h2-console | Explore H2 data (JDBC URL jdbc:h2:mem:employees;DB_CLOSE_DELAY=-1, user sa, empty password) |

## 5. Operations
| HTTP | Route | operationId / Java method | Success |
|---|---|---|---|
| POST | /api/employees | createEmployee | 201 + Location |
| GET | /api/employees | listEmployees | 200 |
| GET | /api/employees/{id} | getEmployee | 200 |
| PUT | /api/employees/{id} | updateEmployee | 200 |
| DELETE | /api/employees/{id} | deleteEmployee | 204 |

Start with POST and this sample request:
```json
{"name":"John Smith","email":"john@example.com","department":"IT","salary":85000.00}
```
Copy the returned ID into GET, PUT and DELETE. PUT replaces all four fields;
use the same payload with salary 90000. Repeating POST with the same email
returns 409. An invalid request returns 400. GET after deletion returns 404.

Use the included Postman collection, or Swagger UI > expand operation > Try it out > Execute.

## 6. Contract-first workflow
1. Design or update src/main/resources/static/openapi.yaml.
2. Review operationId, paths, requestBody, status codes, shared response and schema definitions with consumers.
3. Run mvn clean generate-sources.
4. Inspect generated EmployeesApi and DTOs. The operationId determines the Java method name;
   useTags groups operations into EmployeesApi. Changing operationId can break Java callers.
5. Implement EmployeesApi in EmployeeController. If the contract adds a new operation,
   compilation will require an implementation because skipDefaultInterface is enabled.
6. Implement business rules in EmployeeService and persist via EmployeeRepository.
7. Run mvn clean test, then test against the original contract in Swagger UI.
8. Commit YAML, pom.xml, handwritten implementation and tests. Do not commit target/.

## 7. Generator configuration
- generatorName=spring: creates Spring server code, not a client.
- library=spring-boot: targets Spring Boot.
- interfaceOnly=true: API interfaces; no generated server implementation.
- skipDefaultInterface=true: abstract API methods, so implementations are mandatory.
- useSpringBoot3=true: Jakarta imports instead of javax.
- useTags=true: group by Employees tag.
- useBeanValidation=true: translate supported YAML constraints into Jakarta annotations.
- openApiNullable=false: simple nullable types instead of JsonNullable wrapper.
- useResponseEntity=true: allows explicit status codes and headers.
- documentationProvider=springdoc / annotationLibrary=swagger2: OpenAPI 3 annotations from
  the Swagger v3 Java library (the generator's option name swagger2 refers to that library).
- generateSupportingFiles=false: don't create an extra app, pom.xml or default helpers.
- inputSpec: points to the one original YAML file; Spring serves it as a static resource.

Not all OpenAPI schema constraints are converted to Jakarta annotations. For example,
the service explicitly enforces salary increments of 0.01. HTTP semantics and business
rules remain the responsibility of your implementation; generation does not provide them.

## 8. Hands-on exercise
Add a required string property called designation to BOTH EmployeeRequest and
EmployeeResponse schemas. Run mvn clean generate-sources and inspect the new getters/setters.
Update Employee entity and the service mapping, then adjust test and sample request bodies.
Run mvn clean test. This illustrates how a contract change flows to your Java project.
Adding required request properties is a breaking change for existing API consumers, so
in real projects review/version contract changes before releasing them.

## 9. Notes
H2 data disappears when the app stops. This is a learning project with no authentication,
no database migrations and no production security setup. The H2 console and Swagger UI
are enabled for local learning. The original contract is served at /openapi.yaml; do not
replace it with the generated runtime document. Production deployment should secure or disable
development endpoints and use persistent storage with migrations.

## 10. Verification performed
The OpenAPI Generator CLI 7.15.0 validated the contract without issues and
successfully generated EmployeesApi and all three models. The actual generated
files are included as .java.txt under generated-preview for inspection only.
The five generated method signatures and DTO accessor types were checked
against the handwritten controller and service. Maven 3.9.11 was obtained,
but Maven dependency resolution was blocked in the creation environment.
Consequently the full application build and integration tests are included but
have not been executed here. Run mvn clean test locally to verify them.

Official documentation:
- https://openapi-generator.tech/docs/generators/spring/
- https://openapi-generator.tech/docs/plugins/
"# springboot-employee-openapi-first" 
