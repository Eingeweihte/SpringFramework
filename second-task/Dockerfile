FROM openjdk:21
RUN echo 'alias la="ls -la"' >> ~/.bashrc
WORKDIR /app
COPY build/artifacts/. /app
CMD ["java", "-jar", "students-list-0.0.1-SNAPSHOT.jar"]
