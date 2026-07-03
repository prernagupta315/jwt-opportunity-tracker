# -------- Build stage --------
FROM eclipse-temurin:17-jdk-alpine AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
# Use a fresh Maven install (slim image); build a runnable jar
RUN apk add --no-cache maven \
 && mvn -B -DskipTests package \
 && cp target/opportunity-tracker-*.jar app.jar

# -------- Runtime stage --------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /workspace/app.jar app.jar
EXPOSE 8080
ENV JAVA_OPTS=""
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar app.jar"]
