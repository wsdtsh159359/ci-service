FROM 172.17.54.12:1180/tekton/python:2022080201
USER root
VOLUME /tmp
ADD *.sh /tmp/
ADD ./*.py /tmp/
RUN chmod a+x /tmp/run.sh