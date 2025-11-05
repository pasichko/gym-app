FROM openjdk:21-jdk
WORKDIR /opt/app
COPY target/eureka-server-0.0.1-SNAPSHOT.jar eureka-server.jar
ENV INTEGRATION_ENABLED=false
ENTRYPOINT ["java", "-jar", "eureka-server.jar"]