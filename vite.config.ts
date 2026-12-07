import tailwindcss from '@tailwindcss/vite';
import react from '@vitejs/plugin-react';
import fs from 'fs';
import path from 'path';
import {defineConfig} from 'vite';
import {VitePWA} from 'vite-plugin-pwa';
import {createYTMusicSearchMiddleware} from './src/services/ytmusicServer.ts';

function stripGiantViteDepsSourcemaps() {
  try {
    const depsDir = path.resolve('./node_modules/.vite/deps');
    if (!fs.existsSync(depsDir)) return;
    const minimalMap = JSON.stringify({
      version: 3,
      sources: [],
      names: [],
      mappings: '',
    });
    for (const file of fs.readdirSync(depsDir)) {
      if (file.endsWith('.js.map')) {
        const fullPath = path.join(depsDir, file);
        const stat = fs.statSync(fullPath);
        if (stat.size > 128) {
          fs.writeFileSync(fullPath, minimalMap, 'utf8');
        }
      }
    }
  } catch {
    // Ignore filesystem errors
  }
}

const SELF_DESTRUCT_SW_SCRIPT = `
self.addEventListener('install', function () {
  self.skipWaiting();
});
self.addEventListener('activate', function (event) {
  event.waitUntil(
    (async function () {
      try {
        var keys = await caches.keys();
        await Promise.all(keys.map(function (k) { return caches.delete(k); }));
      } catch (e) {}
      try {
        await self.registration.unregister();
      } catch (e) {}
      try {
        var clientsList = await self.clients.matchAll({ type: 'window', includeUncontrolled: true });
        for (var i = 0; i < clientsList.length; i++) {
          var c = clientsList[i];
          if (c && typeof c.navigate === 'function') {
            await c.navigate(c.url);
          }
        }
      } catch (e) {}
    })()
  );
});
`;

const STALE_ASSET_DEV_BRIDGE_SCRIPT = `
(async function () {
  try {
    if ('serviceWorker' in navigator) {
      var regs = await navigator.serviceWorker.getRegistrations();
      await Promise.all(regs.map(function (r) { return r.unregister(); }));
    }
    if ('caches' in window) {
      var keys = await caches.keys();
      await Promise.all(keys.map(function (k) { return caches.delete(k); }));
    }
  } catch (e) {}
  try {
    if (!document.querySelector('link[href*="/src/index.css"]')) {
      var link = document.createElement('link');
      link.rel = 'stylesheet';
      link.href = '/src/index.css';
      document.head.appendChild(link);
    }
  } catch (e) {}
})();
import('/src/main.tsx');
`;

export default defineConfig(() => {
  stripGiantViteDepsSourcemaps();
  const ytMusicMiddleware = createYTMusicSearchMiddleware();

  const previewRecoveryMiddleware = (req: any, res: any, next: any) => {
    const rawUrl = String(req.url || '');
    const cleanPath = rawUrl.split('?')[0];

    // 1. Always serve a self-unregistering, cache-purging Service Worker for /sw.js or /workbox-*.js
    // so browsers with a stale cached PWA Service Worker immediately self-heal and reload.
    if (
      cleanPath === '/sw.js' ||
      cleanPath === '/registerSW.js' ||
      /^\/workbox-[a-f0-9]+\.js$/i.test(cleanPath)
    ) {
      res.statusCode = 200;
      res.setHeader('Content-Type', 'application/javascript; charset=utf-8');
      res.setHeader('Cache-Control', 'no-store, no-cache, must-revalidate, max-age=0');
      res.end(SELF_DESTRUCT_SW_SCRIPT);
      return;
    }

    // 2. If a browser holding a stale cached production index.html requests /assets/index-*.js or /assets/*.css
    // from the Vite dev server, bridge it directly to /src/main.tsx and /src/index.css instead of returning text/html.
    if (/^\/assets\/index-[A-Za-z0-9_-]+\.js$/i.test(cleanPath)) {
      res.statusCode = 200;
      res.setHeader('Content-Type', 'application/javascript; charset=utf-8');
      res.setHeader('Cache-Control', 'no-store, no-cache, must-revalidate, max-age=0');
      res.end(STALE_ASSET_DEV_BRIDGE_SCRIPT);
      return;
    }

    if (/^\/assets\/index-[A-Za-z0-9_-]+\.css$/i.test(cleanPath)) {
      res.statusCode = 302;
      res.setHeader('Location', '/src/index.css');
      res.setHeader('Cache-Control', 'no-store');
      res.end();
      return;
    }

    if (/^\/assets\/(rolldown-runtime|vendor-|workbox-window)[A-Za-z0-9_.-]+\.js$/i.test(cleanPath)) {
      res.statusCode = 200;
      res.setHeader('Content-Type', 'application/javascript; charset=utf-8');
      res.setHeader('Cache-Control', 'no-store');
      res.end('export default {};');
      return;
    }

    if (cleanPath.startsWith('/node_modules/.vite/deps/')) {
      stripGiantViteDepsSourcemaps();
    }

    next();
  };

  return {
    plugins: [
      {
        name: 'kashish-preview-recovery-and-ytmusic-api',
         buildStart() {
          stripGiantViteDepsSourcemaps();
        },
        configureServer(server) {
          stripGiantViteDepsSourcemaps();
          server.middlewares.use(previewRecoveryMiddleware);
          server.middlewares.use(ytMusicMiddleware);
        },
        configurePreviewServer(server) {
          server.middlewares.use(previewRecoveryMiddleware);
          server.middlewares.use(ytMusicMiddleware);
        },
      },
      react(),
      tailwindcss(),
      VitePWA({
        registerType: 'autoUpdate',
        manifest: {
          name: "Kashish's World",
          short_name: "Kashish",
          description: "A deeply romantic, heart-touching interactive surprise gift world for Kashish.",
          theme_color: "#11061b",
          background_color: "#11061b",
          display: "standalone",
          orientation: "portrait",
          icons: [
            {
              src: "/pwa-192x192.png",
              sizes: "192x192",
              type: "image/png",
              purpose: "any"
            },
            {
              src: "/pwa-512x512.png",
              sizes: "512x512",
              type: "image/png",
              purpose: "any"
            },
            {
              src: "/pwa-maskable-192x192.png",
              sizes: "192x192",
              type: "image/png",
              purpose: "maskable"
            },
            {
              src: "/pwa-maskable-512x512.png",
              sizes: "512x512",
              type: "image/png",
              purpose: "maskable"
            }
          ]
        },
        workbox: {
          globPatterns: ['**/*.{js,css,html,ico,png,svg,woff2}'],
          maximumFileSizeToCacheInBytes: 5 * 1024 * 1024, // 5MB limit
          cleanupOutdatedCaches: true,
          runtimeCaching: [
            {
              urlPattern: /^https:\/\/fonts\.(?:googleapis|gstatic)\.com\/.*/i,
              handler: 'CacheFirst',
              options: {
                cacheName: 'google-fonts-cache',
                expiration: {
                  maxEntries: 20,
                  maxAgeSeconds: 365 * 24 * 60 * 60,
                },
                cacheableResponse: {
                  statuses: [0, 200],
                },
              },
            },
            {
              urlPattern: /^https:\/\/res\.cloudinary\.com\/.*/i,
              handler: 'CacheFirst',
              options: {
                cacheName: 'cloudinary-media-cache',
                expiration: {
                  maxEntries: 60,
                  maxAgeSeconds: 30 * 24 * 60 * 60,
                },
                cacheableResponse: {
                  statuses: [0, 200],
                },
              },
            },
            {
              urlPattern: /^https:\/\/(?:www\.youtube\.com\/(?:iframe_api|s\/player\/.*)|s\.ytimg\.com\/.*)/i,
              handler: 'StaleWhileRevalidate',
              options: {
                cacheName: 'youtube-player-script-cache',
                expiration: {
                  maxEntries: 15,
                  maxAgeSeconds: 7 * 24 * 60 * 60,
                },
                cacheableResponse: {
                  statuses: [0, 200],
                },
              },
            },
            {
              urlPattern: /^https:\/\/(?:(?:i|i9)\.ytimg\.com|(?:yt3|lh3)\.googleusercontent\.com)\/.*/i,
              handler: 'CacheFirst',
              options: {
                cacheName: 'youtube-thumbnails-cache',
                expiration: {
                  maxEntries: 150,
                  maxAgeSeconds: 30 * 24 * 60 * 60,
                },
                cacheableResponse: {
                  statuses: [0, 200],
                },
              },
            },
          ],
        },
      }),
    ],
    resolve: {
      alias: {
        '@': path.resolve('./'),
      },
      dedupe: [
        'firebase',
        '@firebase/app',
        '@firebase/auth',
        '@firebase/firestore',
        '@firebase/analytics',
        '@firebase/component',
        '@firebase/util',
      ],
    },
    optimizeDeps: {
      include: [
        'react',
        'react-dom',
        'react-dom/client',
        'react/jsx-runtime',
        'react/jsx-dev-runtime',
        'firebase/app',
        'firebase/auth',
        'firebase/firestore',
        'firebase/analytics',
        'lucide-react',
        'framer-motion',
      ],
    },
    build: {
      rollupOptions: {
        output: {
          manualChunks(id: string) {
            if (!id.includes('node_modules')) return undefined;
            if (
              id.includes('/node_modules/react/') ||
              id.includes('/node_modules/react-dom/') ||
              id.includes('/node_modules/scheduler/')
            ) {
              return 'vendor-react';
            }
            if (
              id.includes('/node_modules/firebase/') ||
              id.includes('/node_modules/@firebase/')
            ) {
              return 'vendor-firebase';
            }
            if (
              id.includes('/node_modules/framer-motion/') ||
              id.includes('/node_modules/motion/') ||
              id.includes('/node_modules/motion-dom/') ||
              id.includes('/node_modules/motion-utils/')
            ) {
              return 'vendor-motion';
            }
            if (id.includes('/node_modules/lucide-react/')) {
              return 'vendor-icons';
            }
            return undefined;
          },
        },
      },
    },
    server: {
      port: 3000,
      host: '0.0.0.0',
      allowedHosts: true,
      // HMR is disabled in AI Studio via DISABLE_HMR env var.
      // Do not modify—file watching is disabled to prevent flickering during agent edits.
      hmr: process.env.DISABLE_HMR !== 'true',
      // Disable file watching when DISABLE_HMR is true to save CPU during agent edits.
      watch: process.env.DISABLE_HMR === 'true' ? null : {},
    },
    preview: {
      port: 3000,
      host: '0.0.0.0',
      allowedHosts: true,
    },
  };
});
