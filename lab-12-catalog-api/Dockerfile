# From the folder java-lab:
#   mvn -f lab-12-catalog-api/pom.xml package spring-boot:repackage -DskipTests
#   docker build -f lab-12-catalog-api/Dockerfile -t catalog .
#   docker run --rm -p 8080:8080 catalog
FROM eclipse-temurin:25-jre AS parts
WORKDIR /parts
COPY target/lab-12-catalog-api/solution/lab-12-catalog-api-0.1.0.jar app.jar
RUN java -Djarmode=tools -jar app.jar extract --layers --destination layers

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=parts /parts/layers/dependencies/ ./
COPY --from=parts /parts/layers/spring-boot-loader/ ./
COPY --from=parts /parts/layers/snapshot-dependencies/ ./
COPY --from=parts /parts/layers/application/ ./
USER 1000
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
