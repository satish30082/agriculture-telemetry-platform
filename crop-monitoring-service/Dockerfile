FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY eureka-server/pom.xml eureka-server/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY auth-service/pom.xml auth-service/pom.xml
COPY crop-monitoring-service/pom.xml crop-monitoring-service/pom.xml
COPY irrigation-service/pom.xml irrigation-service/pom.xml
COPY crop-monitoring-service/src crop-monitoring-service/src
RUN mvn -pl crop-monitoring-service -am clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN apk add --no-cache curl
COPY --from=build /workspace/crop-monitoring-service/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
