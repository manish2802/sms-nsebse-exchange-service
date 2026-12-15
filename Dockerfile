FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/*.jar smsnsebseexchangeservice.jar


EXPOSE 9101

ENTRYPOINT ["java","-javaagent:/app/opentelemetry-javaagent.jar","-jar","smsnsebseexchangeservice.jar"]