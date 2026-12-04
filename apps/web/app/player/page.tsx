"use client";

import { useEffect, useRef, useState } from "react";
import { useSearchParams } from "next/navigation";
import Hls from "hls.js";

const API = process.env.NEXT_PUBLIC_API_URL || "http://localhost:4000";

export default function Player() {
  const params = useSearchParams();
  const videoRef = useRef<HTMLVideoElement>(null);
  const [saved, setSaved] = useState(false);
  const title = params.get("title") || "Reproductor";
  const id = params.get("id") || "unknown";
  const url = params.get("url") || "";

  useEffect(() => {
    const video = videoRef.current;
    if (!video || !url) return;
    let hls: Hls | null = null;
    if (url.includes(".m3u8") && Hls.isSupported()) {
      hls = new Hls(); hls.loadSource(url); hls.attachMedia(video);
    } else video.src = url;
    return () => hls?.destroy();
  }, [url]);

  useEffect(() => {
    const video = videoRef.current;
    if (!video) return;
    const token = localStorage.getItem("accessToken");
    const save = () => {
      if (!token || !video.duration || !isFinite(video.duration)) return;
      fetch(`${API}/history`, {
        method: "POST",
        headers: { "Content-Type": "application/json", Authorization: `Bearer ${token}` },
        body: JSON.stringify({ mediaId: id, mediaType: "movie", title, positionSec: Math.floor(video.currentTime), durationSec: Math.floor(video.duration) })
      }).then(()=>setSaved(true)).catch(()=>{});
    };
    video.addEventListener("pause", save);
    video.addEventListener("ended", save);
    return () => { video.removeEventListener("pause", save); video.removeEventListener("ended", save); };
  }, [id, title]);

  return <main className="min-h-screen bg-black text-white"><header className="flex items-center justify-between border-b border-white/10 p-4"><a href="/" className="font-black"><span className="text-red-600">G</span>aryflix</a><span>{saved ? "Progreso guardado" : title}</span></header><div className="mx-auto max-w-6xl p-5"><video ref={videoRef} controls playsInline className="aspect-video w-full rounded-xl bg-black" /><h1 className="mt-5 text-2xl font-bold">{title}</h1><p className="mt-2 text-sm text-white/50">Reproductor HTML5 + HLS.js. Usa únicamente streams para los que tengas autorización.</p></div></main>;
}
