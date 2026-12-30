# syntax=docker/dockerfile:1.7
FROM maven:3.9.9-eclipse-temurin-21 AS builder
ARG SERVICE_NAME
WORKDIR /workspace

COPY pom.xml .
COPY common-lib/pom.xml common-lib/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY user-service/pom.xml user-service/pom.xml
COPY product-service/pom.xml product-service/pom.xml
COPY order-service/pom.xml order-service/pom.xml
COPY staff-service/pom.xml staff-service/pom.xml

COPY common-lib/src common-lib/src
COPY ${SERVICE_NAME}/src ${SERVICE_NAME}/src

RUN --mount=type=cache,id=bej-m2,target=/root/.m2,sharing=locked \
    mvn -B -pl ${SERVICE_NAME} -am package -DskipTests

FROM eclipse-temurin:21-jre-jammy
ARG SERVICE_NAME
WORKDIR /app

RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && addgroup --system spring && adduser --system --ingroup spring spring

COPY --from=builder /workspace/${SERVICE_NAME}/target/*.jar /app/app.jar
RUN chown spring:spring /app/app.jar

USER spring
ENV JAVA_OPTS="-Xms128m -Xmx384m"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
