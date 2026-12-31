# Packages the JAR built by "mvn package". The files that speakers upload are not stored here.
FROM eclipse-temurin:21-jre
COPY target/eventos-fisi.jar /app/eventos-fisi.jar
USER 1000
# Inside a container, 127.0.0.1 would leave out the published port. compose.yaml limits who can connect.
ENV SERVER_ADDRESS=0.0.0.0
EXPOSE 8288
ENTRYPOINT ["java", "-jar", "/app/eventos-fisi.jar"]
