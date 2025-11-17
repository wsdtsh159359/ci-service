FROM 172.17.54.12:1180/devops/cosmic-trd-build:20230419
USER root
VOLUME /tmp
RUN rm -rf /tmp/*.sh
RUN rm -f Dockerfile
ADD ./* /tmp/
RUN chmod a+x /tmp/run.sh
