
# Stage 1: Build Java WAR
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Stage 2: Run on Tomcat
FROM tomcat:10.1-jre17-temurin

COPY --from=build /app/target/RajatBajarInventoryManagementSystem.war /usr/local/tomcat/webapps/ROOT.war

# Render assigns the PORT environment variable
ENV PORT=8080

EXPOSE 8080

# Configure Tomcat to listen on Render's assigned port
CMD ["sh", "-c", "sed -i 's/port=\"8080\"/port=\"'${PORT}'\"/' /usr/local/tomcat/conf/server.xml && catalina.sh run"]
