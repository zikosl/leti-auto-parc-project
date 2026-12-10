FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml ./pom.xml
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -DskipTests dependency:go-offline
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn -B -o -DskipTests package dependency:copy-dependencies -DoutputDirectory=target/dependency

FROM eclipse-temurin:17-jre
WORKDIR /app
RUN apt-get update && apt-get install -y --no-install-recommends \
      libxext6 libxrender1 libxtst6 libxi6 libx11-6 \
    && rm -rf /var/lib/apt/lists/*
COPY --from=build /build/target/parc-automobile-1.0.0.jar ./app.jar
COPY --from=build /build/target/dependency ./lib
CMD ["java", "-Djava.util.prefs.userRoot=/app/prefs", "-cp", "app.jar:lib/*", "glaaplication.parcAutomobile"]
