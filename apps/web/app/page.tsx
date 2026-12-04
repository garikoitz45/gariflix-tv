"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

const API = process.env.NEXT_PUBLIC_API_URL || "http://localhost:4000";

type User = { id: string; email: string; displayName: string };
type History = { mediaId: string; title: string; poster?: string; positionSec: number; durationSec: number };
type Library = { mediaId: string; title: string; poster?: string; mediaType: string };

const demo = [
  { id: "demo-bbb", title: "Big Buck Bunny", poster: "https://peach.blender.org/wp-content/uploads/title_anouncement.jpg?x11217", stream: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4" },
  { id: "demo-elephants", title: "Elephants Dream", poster: "https://upload.wikimedia.org/wikipedia/commons/9/90/Elephants_Dream_s5_both.jpg", stream: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4" }
];

export default function Home() {
  const [user, setUser] = useState<User | null>(null);
  const [history, setHistory] = useState<History[]>([]);
  const [library, setLibrary] = useState<Library[]>([]);
  const [showLogin, setShowLogin] = useState(false);

  useEffect(() => {
    const token = localStorage.getItem("accessToken");
    if (!token) return;
    fetch(`${API}/me`, { headers: { Authorization: `Bearer ${token}` } })
      .then(r => r.ok ? r.json() : null).then(setUser);
    fetch(`${API}/history`, { headers: { Authorization: `Bearer ${token}` } })
      .then(r => r.ok ? r.json() : []).then(setHistory);
    fetch(`${API}/library`, { headers: { Authorization: `Bearer ${token}` } })
      .then(r => r.ok ? r.json() : []).then(setLibrary);
  }, []);

  async function logout() {
    localStorage.removeItem("accessToken");
    localStorage.removeItem("refreshToken");
    setUser(null);
  }

  return (
    <main className="min-h-screen bg-[#070707]">
      <header className="sticky top-0 z-20 flex items-center justify-between border-b border-white/10 bg-black/85 px-5 py-4 backdrop-blur">
        <div className="flex items-center gap-8">
          <div className="text-2xl font-black tracking-tight"><span className="text-red-600">G</span>aryflix</div>
          <nav className="hidden gap-5 text-sm text-white/70 md:flex">
            <Link href="/">Inicio</Link>
            <Link href="/library">Biblioteca</Link>
            <Link href="/addons">Complementos</Link>
          </nav>
        </div>
        {user ? <div className="flex items-center gap-3 text-sm"><span>{user.displayName}</span><button onClick={logout} className="rounded-lg bg-white/10 px-3 py-2">Salir</button></div>
          : <button onClick={() => setShowLogin(true)} className="rounded-lg bg-red-600 px-4 py-2 font-semibold">Iniciar sesión</button>}
      </header>

      <section className="relative min-h-[460px] overflow-hidden border-b border-white/10">
        <div className="absolute inset-0 bg-[radial-gradient(circle_at_70%_20%,rgba(227,27,35,.45),transparent_40%),linear-gradient(90deg,#070707_20%,rgba(7,7,7,.65),rgba(7,7,7,.1))]" />
        <div className="relative mx-auto flex max-w-7xl flex-col justify-end px-5 pb-16 pt-24">
          <div className="max-w-2xl">
            <p className="mb-3 text-sm font-bold uppercase tracking-[.25em] text-red-500">Garyflix Original UI</p>
            <h1 className="text-5xl font-black md:text-7xl">Todo tu entretenimiento.</h1>
            <p className="mt-5 max-w-xl text-white/65">Catálogos, biblioteca, addons y reproducción desde una sola interfaz.</p>
            <div className="mt-7 flex gap-3">
              <Link href="/player?title=Big%20Buck%20Bunny&url=https%3A%2F%2Fcommondatastorage.googleapis.com%2Fgtv-videos-bucket%2Fsample%2FBigBuckBunny.mp4&id=demo-bbb" className="rounded-lg bg-red-600 px-5 py-3 font-bold">▶ Reproducir demo</Link>
              <Link href="/addons" className="rounded-lg bg-white/10 px-5 py-3 font-bold">🧩 Complementos</Link>
            </div>
          </div>
        </div>
      </section>

      <section className="mx-auto max-w-7xl px-5 py-10">
        {history.length > 0 && <Row title="Continuar viendo" items={history.map(x => ({ id: x.mediaId, title: x.title, poster: x.poster, href: `/player?id=${encodeURIComponent(x.mediaId)}&title=${encodeURIComponent(x.title)}&url=${encodeURIComponent(demo[0].stream)}` }))} />}
        <Row title="Demo / contenido de ejemplo" items={demo.map(x => ({ ...x, href: `/player?id=${x.id}&title=${encodeURIComponent(x.title)}&url=${encodeURIComponent(x.stream)}` }))} />
        {library.length > 0 && <Row title="Mi biblioteca" items={library.map(x => ({ id: x.mediaId, title: x.title, poster: x.poster, href: `/player?id=${encodeURIComponent(x.mediaId)}&title=${encodeURIComponent(x.title)}&url=${encodeURIComponent(demo[0].stream)}` }))} />}
      </section>

      {showLogin && <Login onClose={() => setShowLogin(false)} onLogin={(u) => { setUser(u); setShowLogin(false); }} />}
    </main>
  );
}

function Row({ title, items }: any) {
  return <section className="mb-10"><h2 className="mb-4 text-xl font-bold">{title}</h2><div className="scroll-row flex gap-4 overflow-x-auto pb-3">{items.map((x: any) => <Link key={x.id} href={x.href} className="g-card min-w-[190px] overflow-hidden rounded-xl border border-white/10 bg-white/[.04]"><div className="aspect-[2/3] bg-white/5">{x.poster && <img src={x.poster} alt="" className="h-full w-full object-cover" />}</div><div className="p-3 text-sm font-semibold">{x.title}</div></Link>)}</div></section>;
}

function Login({ onClose, onLogin }: { onClose: () => void; onLogin: (u: User) => void }) {
  const [email, setEmail] = useState("demo@garyflix.local");
  const [password, setPassword] = useState("Demo123!");
  const [error, setError] = useState("");
  async function submit(e: React.FormEvent) {
    e.preventDefault();
    const r = await fetch(`${API}/auth/login`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ email, password }) });
    const d = await r.json();
    if (!r.ok) return setError(d.error || "Error");
    localStorage.setItem("accessToken", d.accessToken); localStorage.setItem("refreshToken", d.refreshToken); onLogin(d.user);
  }
  return <div className="fixed inset-0 z-50 grid place-items-center bg-black/80 p-5"><form onSubmit={submit} className="w-full max-w-md rounded-2xl border border-white/10 bg-[#111] p-7"><div className="mb-6 flex justify-between"><h2 className="text-2xl font-black">Entrar</h2><button type="button" onClick={onClose}>✕</button></div><input className="mb-3 w-full rounded-lg bg-white/10 p-3" value={email} onChange={e=>setEmail(e.target.value)} placeholder="Email"/><input className="mb-3 w-full rounded-lg bg-white/10 p-3" type="password" value={password} onChange={e=>setPassword(e.target.value)} placeholder="Contraseña"/>{error && <p className="mb-3 text-sm text-red-400">{error}</p>}<button className="w-full rounded-lg bg-red-600 p-3 font-bold">Entrar</button><p className="mt-4 text-xs text-white/40">Demo: demo@garyflix.local / Demo123!</p></form></div>;
}
