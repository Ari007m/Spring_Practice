# Stage 1: Build the jar
FROM maven:3.9-amazoncorretto-21-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY /src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Analyze the jar and build a custom JRE with jlink
FROM amazoncorretto:21-alpine-jdk AS jre-build

RUN apk add --no-cache binutils

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

RUN jdeps \
    --multi-release 21 \
    --ignore-missing-deps \
    --recursive \
    --print-module-deps \
    app.jar > /modules.txt

RUN jlink \
    --add-modules java.base,java.compiler,java.desktop,java.instrument,java.logging,java.management,java.naming,java.security.jgss,java.sql,java.xml,jdk.unsupported,jdk.crypto.ec,jdk.net \
    --strip-debug \
    --no-man-pages \
    --no-header-files \
    --compress=2 \
    --output /custom-jre

# Stage 3: Minimal runtime
FROM alpine:3.20 AS run
WORKDIR /app
COPY --from=jre-build /custom-jre /opt/jre
ENV PATH="/opt/jre/bin:${PATH}"
COPY --from=build /app/target/*.jar app.jar
RUN apk add --no-cache curl \
    && addgroup -S spring && adduser -S spring -G spring
USER spring:spring
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]