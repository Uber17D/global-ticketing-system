const http = require("http");
const fs = require("fs");
const path = require("path");

const port = Number(process.env.PORT || 5173);
const root = __dirname;

const services = {
  event: process.env.EVENT_SERVICE_URL || "http://localhost:8081",
  booking: process.env.BOOKING_SERVICE_URL || "http://localhost:8082",
  payment: process.env.PAYMENT_SERVICE_URL || "http://localhost:8083"
};

const mimeTypes = {
  ".html": "text/html; charset=utf-8",
  ".js": "text/javascript; charset=utf-8",
  ".css": "text/css; charset=utf-8",
  ".json": "application/json; charset=utf-8",
  ".ico": "image/x-icon"
};

function routeApi(url) {
  const pathname = url.pathname;
  if (pathname === "/api/health/event") return services.event + "/actuator/health";
  if (pathname === "/api/health/booking") return services.booking + "/actuator/health";
  if (pathname === "/api/health/payment") return services.payment + "/actuator/health";
  if (pathname.startsWith("/api/events")) return services.event + pathname.replace("/api", "") + url.search;
  if (pathname.startsWith("/api/payments")) return services.payment + pathname.replace("/api", "") + url.search;
  if (pathname.startsWith("/api/booking/")) return services.booking + pathname.replace("/api", "") + url.search;
  if (["/api/lock-seat", "/api/book", "/api/cancel", "/api/waitlist"].includes(pathname)) {
    return services.booking + pathname.replace("/api", "") + url.search;
  }
  return null;
}

function readRequestBody(request) {
  return new Promise((resolve, reject) => {
    const chunks = [];
    request.on("data", chunk => chunks.push(chunk));
    request.on("end", () => resolve(Buffer.concat(chunks)));
    request.on("error", reject);
  });
}

async function proxy(request, response, target) {
  try {
    const body = ["GET", "HEAD"].includes(request.method) ? undefined : await readRequestBody(request);
    const upstream = await fetch(target, {
      method: request.method,
      headers: {
        "content-type": request.headers["content-type"] || "application/json",
        "x-correlation-id": request.headers["x-correlation-id"] || `frontend-${Date.now()}`
      },
      body
    });
    const payload = Buffer.from(await upstream.arrayBuffer());
    response.writeHead(upstream.status, {
      "content-type": upstream.headers.get("content-type") || "application/json; charset=utf-8",
      "cache-control": "no-store"
    });
    response.end(payload);
  } catch (error) {
    response.writeHead(502, {"content-type": "application/json; charset=utf-8"});
    response.end(JSON.stringify({
      message: "Upstream service unavailable",
      detail: error.message
    }));
  }
}

function serveStatic(request, response) {
  const requestPath = new URL(request.url, `http://${request.headers.host}`).pathname;
  const safePath = requestPath === "/" ? "/index.html" : requestPath;
  const filePath = path.normalize(path.join(root, safePath));
  if (!filePath.startsWith(root)) {
    response.writeHead(403);
    response.end("Forbidden");
    return;
  }
  fs.readFile(filePath, (error, content) => {
    if (error) {
      response.writeHead(404, {"content-type": "text/plain; charset=utf-8"});
      response.end("Not found");
      return;
    }
    response.writeHead(200, {
      "content-type": mimeTypes[path.extname(filePath)] || "application/octet-stream",
      "cache-control": "no-store"
    });
    response.end(content);
  });
}

const server = http.createServer((request, response) => {
  const url = new URL(request.url, `http://${request.headers.host}`);
  const target = routeApi(url);
  if (target) {
    proxy(request, response, target);
    return;
  }
  serveStatic(request, response);
});

server.listen(port, () => {
  console.log(`Ticketing frontend running at http://localhost:${port}`);
});
