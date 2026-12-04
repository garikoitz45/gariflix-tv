"use client";
import { useEffect, useState } from "react";
const API = process.env.NEXT_PUBLIC_API_URL || "http://localhost:4000";
export default function Library() {
  const [items, setItems] = useState<any[]>([]);
  useEffect(()=>{ const t=localStorage.getItem("accessToken"); if(t) fetch(`${API}/library`,{headers:{Authorization:`Bearer ${t}`}}).then(r=>r.json()).then(setItems); },[]);
  return <main className="min-h-screen bg-[#070707] p-6 text-white"><a href="/" className="text-red-500">← Inicio</a><h1 className="mt-8 text-4xl font-black">Biblioteca</h1>{items.length===0?<p className="mt-8 text-white/50">Tu biblioteca está vacía.</p>:<div className="mt-8 grid grid-cols-2 gap-4 md:grid-cols-5">{items.map(x=><div key={x.id} className="rounded-xl border border-white/10 p-3">{x.poster&&<img src={x.poster} className="aspect-[2/3] w-full object-cover rounded-lg"/>}<p className="mt-2 font-semibold">{x.title}</p></div>)}</div>}</main>;
}
