# Stage 1: build WAR
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

# Stage 2: run on Tomcat 10.1
FROM tomcat:10.1-jdk17
# Same zone as the DB connection (connectionTimeZone=Europe/Kiev): otherwise
# test-drive times are stored shifted by the UTC offset
ENV TZ=Europe/Kiev
ENV CATALINA_OPTS="-Duser.timezone=Europe/Kiev"
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/autosalon.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080
