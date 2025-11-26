FROM eclipse-temurin:21-jdk as build
WORKDIR /workspace/app

# Copy gradle files
COPY build.gradle settings.gradle ./
COPY gradle ./gradle
COPY gradlew ./
RUN chmod +x ./gradlew

# Copy source code
COPY src ./src

# Build the application
RUN ./gradlew build -x test

# Extract the layers
FROM eclipse-temurin:21-jre
VOLUME /tmp
ARG JAR_FILE=/workspace/app/build/libs/*.jar
COPY --from=build ${JAR_FILE} app.jar

# Set environment variables
ENV SPRING_PROFILES_ACTIVE=prod
ENV JWT_SECRET=
ENV JWT_EXPIRATION=86400000

# Run the application
ENTRYPOINT ["java", "-jar", "/app.jar"]