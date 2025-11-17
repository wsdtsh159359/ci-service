FROM 172.17.54.12:1180/devops/java:8
VOLUME /tmp
ADD ./target/*.jar app.jar
RUN cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
&& echo 'Asia/Shanghai' >/etc/timezone
ADD ./src/main/docker/run.sh /tmp
# 应用端口地址
ENV SERVER_PORT="8994"
# 服务地址
ENV SERVER_ADDR=""
# 命名空间
ENV NAMESPACE=""
CMD ["sh","/tmp/run.sh"]