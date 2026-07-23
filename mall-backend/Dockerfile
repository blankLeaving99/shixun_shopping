FROM eclipse-temurin:17-jdk AS builder

WORKDIR /app

COPY pom.xml .
COPY mall-common/pom.xml mall-common/
COPY mall-model/pom.xml mall-model/
COPY mall-dao/pom.xml mall-dao/
COPY mall-service/pom.xml mall-service/
COPY mall-controller/pom.xml mall-controller/
COPY mall-security/pom.xml mall-security/
COPY mall-admin/pom.xml mall-admin/

RUN mvn dependency:go-offline -B

COPY . .
RUN mvn clean package -DskipTests -pl mall-admin -am

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=builder /app/mall-admin/target/mall-admin-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
