FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="atguigu"
LABEL description="尚品甄选 - 服务网关"

ENV TZ=Asia/Shanghai
WORKDIR /app

COPY target/spzx-server-gateway-1.0-SNAPSHOT.jar app.jar

EXPOSE 8500

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]