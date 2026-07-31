# Employee Management System (GraphQL)

Production-oriented Spring Boot 3 / Java 21 Employee Management System using GraphQL, Spring Data JPA, Hibernate, MySQL, Flyway, JWT security, MapStruct, Lombok, JUnit 5, Mockito, and Docker.

## Run Locally

```bash
docker compose up --build
```

GraphiQL is available at:

```text
http://localhost:8080/graphiql
```

Default seeded administrator:

```text
username: admin
password: password
```

## Authentication

Login mutation:

```graphql
mutation {
  login(input: { usernameOrEmail: "admin", password: "password" }) {
    token
    tokenType
    expiresIn
    user {
      username
      roles
    }
  }
}
```

Use the returned JWT as:

```text
Authorization: Bearer <token>
```

## Example Query

```graphql
query {
  getAllEmployees(page: 0, size: 10, sort: { field: "lastName", direction: ASC }) {
    content {
      id
      employeeCode
      fullName
      email
      status
      department {
        departmentName
      }
    }
    pageInfo {
      totalElements
      totalPages
      hasNext
    }
  }
}
```

## Build and Test

```bash
mvn clean verify
```

The project includes Flyway migrations, unit tests, repository tests, GraphQL slice tests, and security/JWT tests.
