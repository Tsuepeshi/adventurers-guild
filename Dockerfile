FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn -q -DskipTests package

FROM tomcat:10.1-jdk17-temurin
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/guild-web/target/guild-web.war /usr/local/tomcat/webapps/guild-web.war
EXPOSE 8080
CMD ["catalina.sh", "run"]
