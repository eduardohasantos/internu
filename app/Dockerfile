FROM --platform=$BUILDPLATFORM eclipse-temurin:25-jdk AS build
WORKDIR /build

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src/ src/
RUN ./mvnw -B -q package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app

ENV TZ=America/Recife \
    DB_URL=jdbc:postgresql://db:5432/internu \
    DB_USUARIO=internu

RUN groupadd --system internu && useradd --system --gid internu internu
COPY --from=build /build/target/internu.jar internu.jar
USER internu

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/internu.jar"]
