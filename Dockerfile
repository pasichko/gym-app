FROM openjdk:21-jdk
WORKDIR /opt/app
COPY target/springmvcdeploy.jar gym-app.jar
ENV INTEGRATION_ENABLED=false
ENTRYPOINT ["java", "-jar", "gym-app.jar"]