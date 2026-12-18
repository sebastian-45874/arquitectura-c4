FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/servicio-sri-*.jar app.jar
USER 10001:10001
EXPOSE 8081
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-jar", "/app/app.jar"]
