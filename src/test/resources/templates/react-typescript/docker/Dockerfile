FROM nginx:1.12-alpine
COPY ./build /usr/share/nginx/html
COPY ./docker/nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 8080
