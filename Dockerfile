# Этап сборки (build stage)
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Копируем pom.xml для кэширования зависимостей
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Копируем исходный код и собираем приложение
COPY src ./src
RUN mvn clean package -DskipTests

# Финальный этап (runtime stage) – используем Amazon Corretto 21 на Alpine
FROM amazoncorretto:21-alpine

WORKDIR /app

# Копируем собранный JAR из первого этапа
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]