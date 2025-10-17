FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -e -B -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -e -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
ENV JAVA_OPTS=""
COPY --from=build /app/target/app.jar /app/app.jar
EXPOSE ${SERVER_PORT}
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
