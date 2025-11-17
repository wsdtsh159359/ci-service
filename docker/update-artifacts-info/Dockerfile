FROM 172.17.54.12:1180/tekton/python:383-trace
USER root
VOLUME /tmp
ADD run.sh /tmp/
ADD ./*.py /tmp/
RUN chmod a+x /tmp/run.sh