import { createHmac, randomBytes, scrypt as scryptCallback, timingSafeEqual } from 'node:crypto';
import { promisify } from 'node:util';
import { promises as fs } from 'node:fs';
import path from 'node:path';
const scrypt = promisify(scryptCallback);
const encode = value => Buffer.from(JSON.stringify(value)).toString('base64url');

export class AuthService {
  constructor({ secret = process.env.AUTH_SECRET || randomBytes(32).toString('hex'), file = null } = {}) {
    this.secret = secret; this.file = file; this.users = new Map(); this.ready = this.load();
  }
  async load() { if (!this.file) return; try { (JSON.parse(await fs.readFile(this.file, 'utf8'))).forEach(u => this.users.set(u.email, u)); } catch (e) { if (e.code !== 'ENOENT') throw e; } }
  async save() { if (!this.file) return; await fs.mkdir(path.dirname(this.file), { recursive: true }); const temp = `${this.file}.tmp`; await fs.writeFile(temp, JSON.stringify([...this.users.values()], null, 2)); await fs.rename(temp, this.file); }
  async register({ name, email, password }) {
    await this.ready; const normalizedEmail = String(email || '').trim().toLowerCase(); const cleanName = String(name || '').trim();
    if (cleanName.length < 2 || cleanName.length > 60 || !/^\S+@\S+\.\S+$/.test(normalizedEmail) || String(password || '').length < 8) throw Object.assign(new Error('Name, valid email and password of at least 8 characters are required.'), { status: 400 });
    if (this.users.has(normalizedEmail)) throw Object.assign(new Error('An account with this email already exists.'), { status: 409 });
    const salt = randomBytes(16).toString('hex'); const passwordHash = (await scrypt(password, salt, 64)).toString('hex');
    const user = { id: randomBytes(12).toString('hex'), name: cleanName, email: normalizedEmail, salt, passwordHash, createdAt: new Date().toISOString() };
    this.users.set(normalizedEmail, user); await this.save(); return this.session(user);
  }
  async login({ email, password }) {
    await this.ready; const user = this.users.get(String(email || '').trim().toLowerCase());
    if (!user) throw Object.assign(new Error('Email or password is incorrect.'), { status: 401 });
    const supplied = await scrypt(String(password || ''), user.salt, 64); const expected = Buffer.from(user.passwordHash, 'hex');
    if (supplied.length !== expected.length || !timingSafeEqual(supplied, expected)) throw Object.assign(new Error('Email or password is incorrect.'), { status: 401 });
    return this.session(user);
  }
  session(user) { const publicUser = { id: user.id, name: user.name, email: user.email }; const payload = encode({ sub: user.id, email: user.email, exp: Math.floor(Date.now() / 1000) + 2592000 }); const signature = createHmac('sha256', this.secret).update(payload).digest('base64url'); return { user: publicUser, token: `${payload}.${signature}` }; }
  verify(token) { const [payload, signature] = String(token || '').split('.'); if (!payload || !signature) return null; const expected = createHmac('sha256', this.secret).update(payload).digest('base64url'); if (signature.length !== expected.length || !timingSafeEqual(Buffer.from(signature), Buffer.from(expected))) return null; const claims = JSON.parse(Buffer.from(payload, 'base64url').toString()); return claims.exp > Date.now() / 1000 ? claims : null; }
}
