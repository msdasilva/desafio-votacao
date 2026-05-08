FROM maven:3.9.5-eclipse-temurin-21-alpine AS build

ENV LANG=en_US.UTF-8
ENV LC_ALL=en_US.UTF-8

COPY . .
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
COPY --from=build /target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]