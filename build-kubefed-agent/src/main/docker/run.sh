#!/usr/bin/env bash
java  -jar -Djava.security.egd=file:/dev/./urandom /app.jar \
    --server_addr=$SERVER_ADDR \
    --namespace=$NAMESPACE \
    --server.port=$SERVER_PORT