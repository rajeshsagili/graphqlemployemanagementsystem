FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN addgroup --system ems && adduser --system --ingroup ems ems
COPY --from=build /workspace/target/employee-management-system-graphql-1.0.0.jar app.jar
USER ems
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
