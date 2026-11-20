/* Service worker mínimo: cache de shell para PWA instalable. */
const CACHE = "abonva-shell-v1";
const SHELL = ["/", "/index.html", "/manifest.webmanifest", "/abonva.svg"];

self.addEventListener("install", (event) => {
  event.waitUntil(caches.open(CACHE).then((c) => c.addAll(SHELL)).then(() => self.skipWaiting()));
});

self.addEventListener("activate", (event) => {
  event.waitUntil(self.clients.claim());
});

self.addEventListener("fetch", (event) => {
  const req = event.request;
  if (req.method !== "GET") return;
  event.respondWith(
    caches.match(req).then((cached) => cached || fetch(req).catch(() => cached)),
  );
});
