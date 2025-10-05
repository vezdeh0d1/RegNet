FROM node:20-alpine AS dev
WORKDIR /app
ENV NODE_ENV=development
RUN apk add --no-cache python3 make g++ git
COPY package.json package-lock.json ./
RUN npm ci --ignore-scripts --no-audit --no-fund
COPY . .
RUN npm rebuild esbuild || true && npm run postinstall --if-present
ENV CHOKIDAR_USEPOLLING=1 WATCHPACK_POLLING=true HOST=0.0.0.0
EXPOSE 8081
CMD ["npm","run","dev","--","--port","8081","--host","0.0.0.0"]
