# ---- compilacion ----
FROM node:22-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY public ./public
COPY src ./src

# Los valores REACT_APP_* quedan fijados dentro del JavaScript al compilar.
ARG REACT_APP_API_URL
ARG REACT_APP_TENANT_ID
ARG REACT_APP_CLIENT_ID
ARG REACT_APP_API_CLIENT_ID
ENV REACT_APP_API_URL=$REACT_APP_API_URL \
    REACT_APP_TENANT_ID=$REACT_APP_TENANT_ID \
    REACT_APP_CLIENT_ID=$REACT_APP_CLIENT_ID \
    REACT_APP_API_CLIENT_ID=$REACT_APP_API_CLIENT_ID
RUN npm run build

# ---- servidor ----
FROM nginx:alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/build /usr/share/nginx/html
EXPOSE 80
