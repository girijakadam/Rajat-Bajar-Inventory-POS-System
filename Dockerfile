# Stage 1: Build Java WAR
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Stage 2: Run on Tomcat
FROM tomcat:10.1-jre17-temurin

COPY --from=build /app/target/RajatBajarInventoryManagementSystem.war /usr/local/tomcat/webapps/ROOT.war

# Render injects PORT at runtime (default 10000)
ENV PORT=10000

EXPOSE 10000

# Configure the HTTP/1.1 Connector to bind to 0.0.0.0 and listen on tomcat.http.port (default 10000),
# preserving Tomcat's shutdown configuration (<Server port="8005" shutdown="SHUTDOWN">).
RUN set -eu; \
    SERVER_XML="/usr/local/tomcat/conf/server.xml"; \
    if ! grep -Fq '<Connector port="8080" protocol="HTTP/1.1"' "$SERVER_XML"; then \
        echo "ERROR: Expected Tomcat HTTP/1.1 Connector (<Connector port=\"8080\" protocol=\"HTTP/1.1\") not found in $SERVER_XML" >&2; \
        exit 1; \
    fi; \
    sed -i 's|<Connector port="8080" protocol="HTTP/1.1"|<Connector address="0.0.0.0" port="${tomcat.http.port:-10000}" protocol="HTTP/1.1"|' "$SERVER_XML"; \
    if ! grep -Fq '<Connector address="0.0.0.0" port="${tomcat.http.port:-10000}" protocol="HTTP/1.1"' "$SERVER_XML"; then \
        echo "ERROR: Failed to verify updated HTTP/1.1 Connector in $SERVER_XML" >&2; \
        exit 1; \
    fi

CMD ["sh", "-c", "export CATALINA_OPTS=\"${CATALINA_OPTS:+$CATALINA_OPTS }-Dtomcat.http.port=${PORT:-10000}\" && exec catalina.sh run"]
