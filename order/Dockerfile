

#This is the dockerfile Im adding here to check 'push' job in the pipeline
#======================================== Stage 1: Build ========================================

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

#Copy only pom.xml so  dependecies are downloaded only when pom.xml changes
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests



#======================================== Stage 2: Run ========================================

FROM eclipse-temurin:17-jre

WORKDIR /app

#Non-root user so kubernets runAsNonRoot can verify ii
RUN groupadd --system --gid 10001 app \
    && useradd --system --uid 10001 --gid app --no-create-home app

COPY --from=build --chown=app:app /build/target/*.jar app.jar

USER 10001
EXPOSE 8082

#Size the heap from container memory limit instead of host's RAM.

ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75.0"

ENTRYPOINT ["java","-jar", "app.jar"]






