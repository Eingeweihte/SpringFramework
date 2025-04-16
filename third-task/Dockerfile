FROM openjdk:21-jdk
WORKDIR /app
COPY build/libs/. /app
ENTRYPOINT ["java", "-jar", "contact-list-0.0.1-SNAPSHOT.jar"]
EXPOSE 8080
