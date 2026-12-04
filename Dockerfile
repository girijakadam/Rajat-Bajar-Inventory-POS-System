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

# Verify default Tomcat server.xml entries, disable the TCP shutdown port (8005)
# so Render's port scanner never probes it (Render uses SIGTERM for shutdown),
# and prepare a server.xml template that binds the HTTP/1.1 Connector to 0.0.0.0.
RUN set -eu; \
    SERVER_XML="/usr/local/tomcat/conf/server.xml"; \
    TEMPLATE_XML="/usr/local/tomcat/conf/server.xml.template"; \
    if ! grep -Fq '<Server port="8005" shutdown="SHUTDOWN">' "$SERVER_XML"; then \
        echo "ERROR: Expected Tomcat Server shutdown element not found in $SERVER_XML" >&2; \
        exit 1; \
    fi; \
    if ! grep -Fq '<Connector port="8080" protocol="HTTP/1.1"' "$SERVER_XML"; then \
        echo "ERROR: Expected Tomcat HTTP/1.1 Connector not found in $SERVER_XML" >&2; \
        exit 1; \
    fi; \
    sed -e 's|<Server port="8005" shutdown="SHUTDOWN">|<Server port="-1" shutdown="SHUTDOWN">|' \
        -e 's|<Connector port="8080" protocol="HTTP/1.1"|<Connector address="0.0.0.0" port="__TOMCAT_HTTP_PORT__" protocol="HTTP/1.1"|' \
        "$SERVER_XML" > "$TEMPLATE_XML"; \
    if ! grep -Fq '<Server port="-1" shutdown="SHUTDOWN">' "$TEMPLATE_XML" || \
       ! grep -Fq '<Connector address="0.0.0.0" port="__TOMCAT_HTTP_PORT__" protocol="HTTP/1.1"' "$TEMPLATE_XML"; then \
        echo "ERROR: Failed to generate verified $TEMPLATE_XML" >&2; \
        exit 1; \
    fi; \
    sed 's|__TOMCAT_HTTP_PORT__|10000|' "$TEMPLATE_XML" > "$SERVER_XML"; \
    if ! grep -Fq '<Server port="-1" shutdown="SHUTDOWN">' "$SERVER_XML" || \
       ! grep -Fq '<Connector address="0.0.0.0" port="10000" protocol="HTTP/1.1"' "$SERVER_XML"; then \
        echo "ERROR: Failed to verify generated $SERVER_XML" >&2; \
        exit 1; \
    fi

CMD set -eu; \
    RUNTIME_PORT="${PORT:-10000}"; \
    case "$RUNTIME_PORT" in ''|*[!0-9]*) echo "ERROR: Invalid PORT='$RUNTIME_PORT'" >&2; exit 1;; esac; \
    sed "s|__TOMCAT_HTTP_PORT__|${RUNTIME_PORT}|" /usr/local/tomcat/conf/server.xml.template > /usr/local/tomcat/conf/server.xml; \
    if ! grep -Fq '<Server port="-1" shutdown="SHUTDOWN">' /usr/local/tomcat/conf/server.xml || \
       ! grep -Fq '<Connector address="0.0.0.0" port="'"${RUNTIME_PORT}"'" protocol="HTTP/1.1"' /usr/local/tomcat/conf/server.xml; then \
        echo "ERROR: Failed to verify HTTP/1.1 Connector for port $RUNTIME_PORT in /usr/local/tomcat/conf/server.xml" >&2; \
        exit 1; \
    fi; \
    exec catalina.sh run
