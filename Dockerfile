FROM eclipse-temurin:17-jdk

WORKDIR /app

COPY . .

RUN chmod +x mvnw
RUN ./mvnw clean package

CMD ["java", "-jar", "target/cloud-storage-signup-1.0.jar"]
