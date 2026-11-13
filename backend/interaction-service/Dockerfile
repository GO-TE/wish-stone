FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY build/libs/interaction-service-0.1.0-SNAPSHOT.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-XX:+UseG1GC", "-Xms128m", "-Xmx256m", "-jar", "app.jar"]
