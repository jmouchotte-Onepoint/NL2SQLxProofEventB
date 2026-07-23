# ---- Build Stage ----
#FROM node:lts-alpine AS dockerfile-front-builder
#WORKDIR /app
#COPY front/package*.json ./ 
#RUN npm install
#COPY front/ ./
#RUN npm run build

# ---- Production Stage ----
# FROM nginx:stable-alpine AS dockerfile-front
# COPY --from=dockerfile-front-builder /app/dist /usr/share/nginx/html
# CMD ["nginx", "-g", "daemon off;"]

FROM quay.io/keycloak/keycloak:26.2.5 AS keycloak

# build Keycloak avec les extensions
RUN /opt/keycloak/bin/kc.sh build
# au runtime, on lance`kc.sh start`
ENTRYPOINT ["/opt/keycloak/bin/kc.sh", "start-dev","--import-realm"]