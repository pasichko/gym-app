FROM openjdk:21-jdk
WORKDIR /opt/app
COPY target/trainer-workload-0.0.1-SNAPSHOT.jar trainer-workload.jar
ENV INTEGRATION_ENABLED=false
ENTRYPOINT ["java", "-jar", "trainer-workload.jar"]