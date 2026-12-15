FROM gradle:9.8.1-jdk21-alpine AS build
WORKDIR /app/usuarioCadastro
COPY usuarioCadastro/ .
RUN gradle build --no-daemon

FROM eclipse-temurin:21-jdk-alpine

WORKDIR /app

COPY --from=build /app/usuarioCadastro/build/libs/*.jar /app/usuarioCadastro.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/usuarioCadastro.jar"]
