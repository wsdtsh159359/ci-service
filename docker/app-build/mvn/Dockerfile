#FROM 172.17.54.12:1180/devops/cosmic-mvn-build:2024010502
#USER root
#VOLUME /tmp
#RUN rm -rf /tmp/*
#ADD ./* /tmp/
#RUN chmod a+x /tmp/run.sh


# 与原jenkins保持一致
FROM 172.17.54.12:1180/devops/build:20231122
USER root
VOLUME /tmp
ADD ./* /tmp/
RUN rm -rf /home/jenkins/bos/*
RUN rm -rf /home/jenkins/biz/*
RUN chmod a+x /tmp/run.sh
ENTRYPOINT ["/tmp/run.sh"]

