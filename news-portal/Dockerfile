FROM openjdk:21-jdk
WORKDIR /app
COPY build/libs/. /app
ENTRYPOINT ["java", "-jar", "news-portal-0.0.1-SNAPSHOT.jar"]
EXPOSE 8080
