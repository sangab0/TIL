# 먼저 ./gradlew bootJar 로 jar 를 만든 뒤 이미지를 만든다
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY build/libs/*-SNAPSHOT.jar app.jar
# 컨테이너 메모리 한도의 75% 까지 힙으로 쓴다
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
