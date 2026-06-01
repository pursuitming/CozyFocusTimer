/* ============================================================
   栖 · Service Worker
   离线缓存(应用外壳 + 字体)+ 通知点击回到小窝
   注意:仅在 https / localhost 下注册;file:// 双击打开不会用到它。
   ============================================================ */
const VERSION = 'cozy-v1';
const RT = VERSION + '-rt';                 // 运行时缓存(字体等)
const SHELL = [
  './',
  './index.html',
  './manifest.json',
  './icon-192.png',
  './icon-512.png',
  './icon-maskable-512.png'
];

self.addEventListener('install', e => {
  e.waitUntil(
    caches.open(VERSION)
      .then(c => c.addAll(SHELL))
      .then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', e => {
  e.waitUntil(
    caches.keys()
      .then(keys => Promise.all(
        keys.filter(k => k !== VERSION && k !== RT).map(k => caches.delete(k))
      ))
      .then(() => self.clients.claim())
  );
});

const isFont = url =>
  url.hostname === 'fonts.googleapis.com' || url.hostname === 'fonts.gstatic.com';

self.addEventListener('fetch', e => {
  const req = e.request;
  if (req.method !== 'GET') return;
  const url = new URL(req.url);

  // Google Fonts:stale-while-revalidate,首次联网后离线也能用上字体
  if (isFont(url)) {
    e.respondWith(
      caches.open(RT).then(async c => {
        const cached = await c.match(req);
        const net = fetch(req)
          .then(r => { if (r && r.ok) c.put(req, r.clone()); return r; })
          .catch(() => cached);
        return cached || net;
      })
    );
    return;
  }

  if (url.origin !== self.location.origin) return;   // 其它跨源放行

  // 导航请求:网络优先(拿到更新),断网时回退到缓存的外壳 → 离线可开
  if (req.mode === 'navigate') {
    e.respondWith(
      fetch(req).catch(() =>
        caches.match('./index.html').then(r => r || caches.match('./'))
      )
    );
    return;
  }

  // 其它同源静态资源:缓存优先,缺了再联网并写入缓存
  e.respondWith(
    caches.match(req).then(cached =>
      cached || fetch(req).then(r => {
        const copy = r.clone();
        caches.open(VERSION).then(c => c.put(req, copy));
        return r;
      }).catch(() => cached)
    )
  );
});

// 点击通知:聚焦已开着的小窝(或新开一个),并把任务带回页面
self.addEventListener('notificationclick', e => {
  e.notification.close();
  const data = e.notification.data || {};
  e.waitUntil((async () => {
    const wins = await self.clients.matchAll({ type: 'window', includeUncontrolled: true });
    for (const c of wins) {
      if ('focus' in c) {
        await c.focus();
        if (data.taskId != null) c.postMessage({ type: 'reminder-open', taskId: data.taskId });
        return;
      }
    }
    if (self.clients.openWindow) return self.clients.openWindow('./index.html');
  })());
});

self.addEventListener('message', e => {
  if (e.data === 'skip-waiting') self.skipWaiting();
});
