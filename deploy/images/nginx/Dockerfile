FROM nginx:stable-alpine@sha256:e34b30a4e3653605a212b827a52133b54fb40b187547e5899ecd5f0cbe5f9e90

RUN apk add --no-cache --upgrade \
    busybox=1.37.0-r35 \
    busybox-binsh=1.37.0-r35 \
    ssl_client=1.37.0-r35 \
    zlib=1.4-r0 \
    && nginx -t \
    && test "$(nginx -v 2>&1)" = "nginx version: nginx/1.30.9"
