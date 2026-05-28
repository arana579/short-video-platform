FROM openjdk:8-jre-slim
WORKDIR /app
# 复制你刚编译好的 jar 包
COPY target/*-SNAPSHOT.jar app.jar
# 🎯 强行指定我们刚刚打进根目录的物理 java 绝对路径
ENTRYPOINT ["/jdk1.8.0_202/bin/java", "-jar", "app.jar"]