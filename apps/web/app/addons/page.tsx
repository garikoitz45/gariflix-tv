"use client";
import { useEffect, useState } from "react";
const API = process.env.NEXT_PUBLIC_API_URL || "http://localhost:4000";
export default function Addons() {
  const [url,setUrl]=useState("");
  const [addons,setAddons]=useState<any[]>([]);
  const [msg,setMsg]=useState("");
  async function load(){const t=localStorage.getItem("accessToken");if(!t)return; const r=await fetch(`${API}/addons`,{headers:{Authorization:`Bearer ${t}`}}); if(r.ok)setAddons(await r.json());}
  useEffect(()=>{load()},[]);
  async function install(e:React.FormEvent){e.preventDefault();setMsg("");const t=localStorage.getItem("accessToken");if(!t)return setMsg("Inicia sesión primero.");const r=await fetch(`${API}/addons/install`,{method:"POST",headers:{"Content-Type":"application/json",Authorization:`Bearer ${t}`},body:JSON.stringify({manifestUrl:url})});const d=await r.json();if(!r.ok)return setMsg(d.error||"No se pudo instalar");setMsg(`Instalado: ${d.manifest.name}`);setUrl("");load();}
  async function remove(id:string){const t=localStorage.getItem("accessToken");await fetch(`${API}/addons/${id}`,{method:"DELETE",headers:{Authorization:`Bearer ${t}`}});load();}
  return <main className="min-h-screen bg-[#070707] p-6 text-white"><a href="/" className="text-red-500">← Inicio</a><div className="mx-auto max-w-5xl"><h1 className="mt-8 text-4xl font-black">Complementos</h1><p className="mt-3 max-w-2xl text-white/50">Instala addons compatibles mediante su manifest.json. Garyflix no distribuye contenido ni fuentes no autorizadas.</p><form onSubmit={install} className="mt-8 flex gap-2"><input value={url} onChange={e=>setUrl(e.target.value)} className="min-w-0 flex-1 rounded-lg bg-white/10 p-3" placeholder="https://servidor.example/manifest.json"/><button className="rounded-lg bg-red-600 px-5 font-bold">Instalar</button></form>{msg&&<p className="mt-3 text-sm text-red-300">{msg}</p>}<div className="mt-8 grid gap-4 md:grid-cols-2">{addons.map(a=><div key={a.id} className="rounded-xl border border-white/10 bg-white/[.03] p-5"><div className="flex gap-4">{a.logo&&<img src={a.logo} className="h-14 w-14 rounded-xl object-cover"/>}<div><h2 className="font-bold">{a.name}</h2><p className="text-xs text-white/40">v{a.version}</p></div></div><p className="mt-3 text-sm text-white/60">{a.description}</p><button onClick={()=>remove(a.id)} className="mt-4 rounded-lg bg-white/10 px-3 py-2 text-sm">Desinstalar</button></div>)}</div></div></main>;
}
