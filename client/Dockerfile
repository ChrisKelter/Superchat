FROM node:12.13-alpine as builder
WORKDIR /app
COPY . /app
RUN npm install && npm run build

FROM nginx:alpine
ADD nginx-default.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /app/dist/graphql-skeleton /usr/share/nginx/html

