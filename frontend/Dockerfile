FROM node:22-alpine

WORKDIR /app
COPY package.json server.js index.html ./
COPY src ./src

ENV PORT=5173
EXPOSE 5173

CMD ["node", "server.js"]
