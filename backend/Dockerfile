# Multi-stage build for cross-platform support (ARM and X86)
# Stage 1: Build
FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-11 AS builder

WORKDIR /app

# Copy pom.xml first for dependency caching
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime
FROM tomcat:9-jdk11-temurin

# Install netcat for health check
RUN apt-get update && apt-get install -y netcat-openbsd && rm -rf /var/lib/apt/lists/*

# Remove default webapps
RUN rm -rf /usr/local/tomcat/webapps/*

# Copy war file from builder stage
COPY --from=builder /app/target/smart-community.war /usr/local/tomcat/webapps/ROOT.war

# Copy configuration script
COPY docker-entrypoint.sh /docker-entrypoint.sh
RUN chmod +x /docker-entrypoint.sh

# Expose port
EXPOSE 8080

# Set JVM encoding to UTF-8
ENV JAVA_OPTS="-Dfile.encoding=UTF-8 -Dsun.jnu.encoding=UTF-8"
ENV CATALINA_OPTS="-Dfile.encoding=UTF-8"

# Set entrypoint
ENTRYPOINT ["/docker-entrypoint.sh"]
CMD ["catalina.sh", "run"]
