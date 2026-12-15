// Skeleton: Admin API + Client API. Data iko kwenye db.json (badilisha na SQLite/Postgres baadaye)
const express = require('express'), fs = require('fs'), crypto = require('crypto'), path = require('path');
const app = express(); app.use(express.json());
const ADMIN_PASS = process.env.ADMIN_PASSWORD || 'badilisha-hii';
const DB = path.join(__dirname, 'db.json');
const load = () => fs.existsSync(DB) ? JSON.parse(fs.readFileSync(DB)) : { servers: [], users: [] };
const save = d => fs.writeFileSync(DB, JSON.stringify(d, null, 2));
const id = () => crypto.randomBytes(6).toString('hex');
const sessions = new Set();

// ---------- ADMIN ----------
app.post('/admin/login', (req, res) => {
  if (req.body.password !== ADMIN_PASS) return res.status(401).json({ error: 'Password si sahihi' });
  const t = crypto.randomBytes(24).toString('hex'); sessions.add(t); res.json({ token: t });
});
const adminOnly = (req, res, next) =>
  sessions.has((req.headers.authorization || '').replace('Bearer ', '')) ? next() : res.status(401).json({ error: 'Ingia kwanza' });

// Servers (DNSTT profiles): name, nsDomain, pubKey, resolver, sshHost, sshPort
app.get('/admin/servers', adminOnly, (req, res) => res.json(load().servers));
app.post('/admin/servers', adminOnly, (req, res) => {
  const d = load(); const s = { id: id(), ...req.body }; d.servers.push(s); save(d); res.json(s);
});
app.delete('/admin/servers/:id', adminOnly, (req, res) => {
  const d = load(); d.servers = d.servers.filter(s => s.id !== req.params.id); save(d); res.json({ ok: true });
});

// Users (SSH accounts): username, password, expiresAt, serverIds[], active
app.get('/admin/users', adminOnly, (req, res) => res.json(load().users));
app.post('/admin/users', adminOnly, (req, res) => {
  const d = load(); const u = { id: id(), active: true, ...req.body }; d.users.push(u); save(d);
  // TODO: tengeneza akaunti halisi ya SSH kwenye VPS (angalia scripts/add-ssh-user.sh)
  res.json(u);
});
app.patch('/admin/users/:id', adminOnly, (req, res) => {
  const d = load(); const u = d.users.find(x => x.id === req.params.id);
  if (!u) return res.status(404).json({ error: 'Hakuna' }); Object.assign(u, req.body); save(d); res.json(u);
});
app.delete('/admin/users/:id', adminOnly, (req, res) => {
  const d = load(); d.users = d.users.filter(u => u.id !== req.params.id); save(d); res.json({ ok: true });
});

// ---------- CLIENT (app ya Android inaita hii) ----------
app.post('/api/login', (req, res) => {
  const { username, password } = req.body; const d = load();
  const u = d.users.find(x => x.username === username && x.password === password && x.active);
  if (!u) return res.status(401).json({ error: 'Akaunti si sahihi' });
  if (u.expiresAt && new Date(u.expiresAt) < new Date()) return res.status(403).json({ error: 'Akaunti imeisha muda' });
  res.json({ username: u.username, expiresAt: u.expiresAt,
    servers: d.servers.filter(s => !u.serverIds?.length || u.serverIds.includes(s.id)) });
});

app.use('/admin-ui', express.static(path.join(__dirname, 'public'), { index: 'admin.html' }));
app.listen(process.env.PORT || 3000, () => console.log('Inafanya kazi: http://localhost:3000/admin-ui'));
