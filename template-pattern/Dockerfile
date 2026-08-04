# 使用宿主机已存在的JDK21镜像
FROM ubuntu/jdk:21-24.04

WORKDIR /app
# 复制maven打包产出的jar包
COPY target/template-pattern.jar app.jar

# 服务端口，按需修改
EXPOSE 9999

# JVM参数，适配容器环境
ENTRYPOINT ["java","-XX:+UseContainerSupport","-Xms512m","-Xmx1024m","-jar","app.jar"]
