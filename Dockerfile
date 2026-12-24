# Packages the JAR built by "mvn package". The files that speakers upload are not stored here.
FROM eclipse-temurin:21-jre
COPY target/eventos-fisi.jar /app/eventos-fisi.jar
USER 1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/eventos-fisi.jar"]
