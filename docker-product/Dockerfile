FROM openjdk:21-jdk-slim
LABEL authors="ivikto"

WORKDIR /app
COPY ../target/product-service-*.jar product-service.jar
EXPOSE 8080
EXPOSE 8443
EXPOSE 5005

ENTRYPOINT ["java", "-jar", "product-service.jar"]