FROM 172.17.54.12:1180/devops/java:8
#USER root
VOLUME /tmp
ADD ./target/*.jar app.jar
RUN cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
&& echo 'Asia/Shanghai' >/etc/timezone
ADD ./src/main/docker/run.sh /tmp
#RUN chmod a+x /tmp/run.sh
# 应用端口地址
ENV SERVER_PORT="8995"
# 服务地址
ENV SERVER_ADDR=""
# 命名空间
ENV NAMESPACE=""
#JVM 参数
ENV JVM_OPS="-Xms4g -Xmx4g"
#ENTRYPOINT [ "sh", "-c", "/tmp/run.sh" ]
CMD ["sh","/tmp/run.sh"]