import fs from 'node:fs';
import path from 'node:path';
import type { IncomingMessage, ServerResponse } from 'node:http';
import { defineConfig, type Plugin } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';

const DIST_ROOT = path.resolve(process.cwd(), 'dist');
const ALLOWED_BUCKETS = new Set(['jars', 'sources', 'javadoc', 'examples', 'documentation']);

function listFiles(dir: string) {
  if (!fs.existsSync(dir)) return [];
  return fs
    .readdirSync(dir)
    .filter((name) => {
      const full = path.join(dir, name);
      return fs.statSync(full).isFile();
    })
    .sort()
    .map((name) => {
      const stat = fs.statSync(path.join(dir, name));
      return { name, size: stat.size };
    });
}

function createDistMiddleware() {
  return (req: IncomingMessage, res: ServerResponse, next: () => void) => {
    const rawUrl = (req.url || '/').split('?')[0];

    if (rawUrl === '/api/dist-manifest') {
      const zipPath = path.join(DIST_ROOT, 'swingx-modern-2.3-SNAPSHOT-complete.zip');
      const zipInfo = fs.existsSync(zipPath)
        ? {
            name: 'swingx-modern-2.3-SNAPSHOT-complete.zip',
            size: fs.statSync(zipPath).size,
            url: '/downloads/swingx-modern-2.3-SNAPSHOT-complete.zip',
          }
        : null;

      const payload = {
        zip: zipInfo,
        jars: listFiles(path.join(DIST_ROOT, 'jars')),
        sources: listFiles(path.join(DIST_ROOT, 'sources')),
        javadoc: listFiles(path.join(DIST_ROOT, 'javadoc')),
        examples: listFiles(path.join(DIST_ROOT, 'examples')),
        documentation: listFiles(path.join(DIST_ROOT, 'documentation')),
      };

      res.statusCode = 200;
      res.setHeader('Content-Type', 'application/json; charset=utf-8');
      res.end(JSON.stringify(payload));
      return;
    }

    if (rawUrl.startsWith('/api/doc/')) {
      const fileName = path.basename(decodeURIComponent(rawUrl.slice('/api/doc/'.length)));
      const docPath = path.join(DIST_ROOT, 'documentation', fileName);
      if (fs.existsSync(docPath) && fs.statSync(docPath).isFile()) {
        res.statusCode = 200;
        res.setHeader('Content-Type', 'text/plain; charset=utf-8');
        fs.createReadStream(docPath).pipe(res);
        return;
      }
      res.statusCode = 404;
      res.end('Document not found');
      return;
    }

    if (rawUrl === '/downloads/swingx-modern-2.3-SNAPSHOT-complete.zip') {
      const zipPath = path.join(DIST_ROOT, 'swingx-modern-2.3-SNAPSHOT-complete.zip');
      if (fs.existsSync(zipPath)) {
        const stat = fs.statSync(zipPath);
        res.statusCode = 200;
        res.setHeader('Content-Type', 'application/zip');
        res.setHeader('Content-Length', String(stat.size));
        res.setHeader(
          'Content-Disposition',
          'attachment; filename="swingx-modern-2.3-SNAPSHOT-complete.zip"'
        );
        fs.createReadStream(zipPath).pipe(res);
        return;
      }
      res.statusCode = 404;
      res.end('Archive not found');
      return;
    }

    if (rawUrl.startsWith('/downloads/')) {
      const parts = rawUrl.slice('/downloads/'.length).split('/');
      if (parts.length === 2 && ALLOWED_BUCKETS.has(parts[0])) {
        const safeName = path.basename(decodeURIComponent(parts[1]));
        const target = path.join(DIST_ROOT, parts[0], safeName);
        if (fs.existsSync(target) && fs.statSync(target).isFile()) {
          const stat = fs.statSync(target);
          res.statusCode = 200;
          res.setHeader(
            'Content-Type',
            safeName.endsWith('.jar') ? 'application/java-archive' : 'application/octet-stream'
          );
          res.setHeader('Content-Length', String(stat.size));
          res.setHeader('Content-Disposition', `attachment; filename="${safeName}"`);
          fs.createReadStream(target).pipe(res);
          return;
        }
      }
      res.statusCode = 404;
      res.end('File not found');
      return;
    }

    next();
  };
}

function swingxDistPlugin(): Plugin {
  return {
    name: 'swingx-dist-downloads',
    configureServer(server) {
      server.middlewares.use(createDistMiddleware());
    },
    configurePreviewServer(server) {
      server.middlewares.use(createDistMiddleware());
    },
  };
}

export default defineConfig({
  plugins: [react(), tailwindcss(), swingxDistPlugin()],
  build: {
    // Keep Vite web bundle separate so Maven's Java dist/ folder is never overwritten
    outDir: 'web-dist',
    emptyOutDir: true,
  },
  server: {
    host: '0.0.0.0',
    port: 3000,
    allowedHosts: true,
    hmr: process.env.DISABLE_HMR !== 'true',
  },
  preview: {
    host: '0.0.0.0',
    port: 3000,
  },
});
