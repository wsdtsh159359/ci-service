FROM  mirrors.kingdee.com:32060/tekton/java:8
#USER root
VOLUME /tmp
ADD ./target/*.jar app.jar
RUN cp /usr/share/zoneinfo/Asia/Shanghai /etc/localtime \
&& echo 'Asia/Shanghai' >/etc/timezone
ADD ./src/main/docker/run.sh /tmp
# 添加测试日志文件到镜像工作目录中
ADD ./src/main/resources/log/log.txt /tmp
#RUN chmod a+x /tmp/run.sh
# 应用端口地址
ENV SERVER_PORT="8998"
# 服务地址
ENV SERVER_ADDR=""
# 命名空间
ENV NAMESPACE=""
#ENTRYPOINT [ "sh", "-c", "/tmp/run.sh" ]
CMD ["sh","/tmp/run.sh"]
