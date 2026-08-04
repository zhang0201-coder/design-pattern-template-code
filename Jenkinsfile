pipeline {
    agent any
    options {
        timestamps()
        disableConcurrentBuilds()
    }
    tools {
        jdk 'jdk21'
        maven 'maven3.9.16'
    }
    environment {
        BACKEND_JAR = 'template-pattern/target/template-pattern.jar'
        IMAGE_NAME = 'template-pattern-app'
        CONTAINER_NAME = 'template-pattern-app'
        APP_PORT_HOST = '9999'       // 宿主机对外开放访问端口
        APP_PORT_INNER = '9999'      // ⭐yml中springboot真实端口，固定9999
        XXL_EXECUTOR_PORT = '9998'   // ⭐xxl-job执行器端口，需要调度必须映射
        HOST_WORK = '/data/application/design-pattern-template-code'
        SPRING_PROFILES_ACTIVE = 'prod'  // Jenkins 部署使用 prod 配置
        FRONTEND_DIR = 'vue'
        FRONTEND_DIST = 'vue/dist'
        NGINX_HTML = '/data/soft/nginx/html'
    }
    stages {
        stage('编译打包后端') {
            steps {
                script {
                    echo "Git分支：${env.BRANCH_NAME}"
                    echo "Git提交号：${env.GIT_COMMIT}"
                    echo "产物Jar路径：${env.BACKEND_JAR}"
                }
                sh '''
                    java -version
                    mvn -version
                    mvn clean package -DskipTests
                '''
                script {
                    if (!fileExists(env.BACKEND_JAR)) {
                        error("❌ 缺失产物：${env.BACKEND_JAR}")
                    }
                    echo "✅ Jar构建完成"
                }
            }
        }

        stage('编译打包前端') {
            steps {
                sh '''
                    set -e
                    # 映射关系：容器 /var/jenkins_home <--> 宿主机 /data/soft/jenkins
                    HOST_WS=/data/soft/jenkins/workspace/design-pattern-project
                    echo "宿主机workspace路径: ${HOST_WS}"

                    docker run --rm \
                        -v ${HOST_WS}/vue:/app \
                        -w /app \
                        node:24-alpine \
                        sh -c "npm config set registry https://registry.npmmirror.com && npm install --no-cache && npm run build"

                    # 修复权限：node容器root生成dist，uid改成jenkins的1000，避免后续复制权限拒绝
                    chown -R 1000:1000 ${HOST_WS}/vue/dist
                '''
            }
        }

        stage('复制Jar到宿主机工作目录') {
            steps {
                sh '''
                    mkdir -p ${HOST_WORK}
                    cp ${BACKEND_JAR} ${HOST_WORK}/template-pattern.jar
                    mkdir -p ${HOST_WORK}/logs
                '''
            }
        }

        stage('部署前端到Nginx') {
            steps {
                sh '''
                    set -e
                    mkdir -p ${NGINX_HTML}
                    # 清空旧静态资源后同步 dist，避免残留旧 hash 文件
                    find ${NGINX_HTML} -mindepth 1 -maxdepth 1 -exec rm -rf {} +
                    cp -r ${FRONTEND_DIST}/. ${NGINX_HTML}/
                    echo "✅ 前端已部署到 ${NGINX_HTML}"
                    ls -la ${NGINX_HTML}
                '''
            }
        }

        stage('构建Docker基础镜像') {
            steps {
                sh '''
                    set -e
                    docker build \
                      -t ${IMAGE_NAME}:base \
                      -f template-pattern/Dockerfile template-pattern
                '''
            }
        }

        stage('部署后端容器') {
            steps {
                echo "🎉 开始部署容器 ${env.CONTAINER_NAME}"
                sh '''
                    set -e
                    echo "🎉停止并清理旧容器"
                    if docker ps -a | grep -q ${CONTAINER_NAME}; then
                        docker stop ${CONTAINER_NAME}
                        docker rm ${CONTAINER_NAME}
                    fi
                    echo "🎉启动容器：端口映射【宿主机${APP_PORT_HOST}:容器${APP_PORT_INNER}】，profile=${SPRING_PROFILES_ACTIVE}"
                    docker run -d \
                      --name ${CONTAINER_NAME} \
                      -p ${APP_PORT_HOST}:${APP_PORT_INNER} \
                      -p ${XXL_EXECUTOR_PORT}:${XXL_EXECUTOR_PORT} \
                      --restart always \
                      -e SPRING_PROFILES_ACTIVE=${SPRING_PROFILES_ACTIVE} \
                      -e TZ=Asia/Shanghai \
                      -v ${HOST_WORK}/template-pattern.jar:/app/app.jar \
                      -v ${HOST_WORK}/logs:/app/logs \
                      ${IMAGE_NAME}:base
                '''
            }
        }
    }
    post {
        success {
            echo "✅ 部署完成！"
            echo "Spring Profile：${env.SPRING_PROFILES_ACTIVE}"
            echo "前端静态目录：${env.NGINX_HTML}"
            echo "前端访问（需 Nginx 已配置反代）：http://192.168.153.130/"
            echo "后端直连：http://192.168.153.130:${APP_PORT_HOST}"
            echo "宿主机Jar位置：${env.HOST_WORK}/template-pattern.jar"
            echo "宿主机日志位置：${env.HOST_WORK}/logs"
        }
        failure {
            echo "❌ 流水线执行失败，请查看日志"
        }
    }
}
