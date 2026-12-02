FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /workspace

COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /workspace/target/*.jar /app/app.jar
RUN mkdir -p /app/keys && chown 10001:10001 /app/keys
USER 10001:10001

EXPOSE 9000
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
