FROM gradle:jdk8 as builder
WORKDIR /app
COPY . /app
RUN gradle build -x test

FROM openjdk:8-jre-alpine
WORKDIR /app
CMD ["java", "-Djava.security.egd=file:/dev/urandom", "-Djava.awt.headless=true", "-jar", "app.jar"]
COPY --from=builder /app/build/libs/*.jar /app/app.jar