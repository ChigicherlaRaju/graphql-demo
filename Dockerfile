# Use the official OpenJDK base image
FROM eclipse-temurin:25-jre-alpine

# Install bash and clean up package cache in a single step
RUN apk update && \
    apk add --no-cache bash && \
    rm -rf /var/cache/apk/*

# Set the working directory in the container
WORKDIR /app

# Create a non-root user and the logs directory with proper ownership
RUN addgroup -S appgroup && adduser -S appuser -G appgroup && \
    mkdir -p /app/logs && \
    chown -R appuser:appgroup /app

# Copy the application JAR file into the container
COPY --chown=appuser:appgroup target/graphql-demo.jar /app/graphql-demo.jar

# Switch to the non-root user
USER appuser

# Expose the port the application runs on
EXPOSE 8080

# Command to run the application with container-aware memory limits
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/graphql-demo.jar"]
