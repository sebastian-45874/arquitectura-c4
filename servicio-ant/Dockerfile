FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/servicio-ant-*.jar app.jar
USER 10001:10001
EXPOSE 8082
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-jar", "/app/app.jar"]
