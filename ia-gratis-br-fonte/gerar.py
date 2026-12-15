# -*- coding: utf-8 -*-
import json, os, shutil, html
from dados import SITE, CATS, IAS, NOVIDADES

OUT = os.path.join(os.path.dirname(__file__), "public")
shutil.rmtree(OUT, ignore_errors=True); os.makedirs(OUT)
ASSETS = os.path.join(os.path.dirname(__file__), "assets")
ULT = NOVIDADES[0]
NOVOS = {it[2] for it in ULT["itens"] if it[2]}
PARCEIROS = {"elevenlabs": "https://try.elevenlabs.io/0daelw11vc62"}
def data_br(d):
    a, m, dd = d.split("-"); return f"{dd}/{m}/{a}"
CAT = {c[0]: c for c in CATS}
for ia in IAS:
    assert ia["cat"] in CAT, ia["slug"]
e = html.escape
DOM = SITE["dominio"]

CSS = r"""
*{box-sizing:border-box;margin:0;padding:0}
:root{--bg:#0b0b14;--card:#131320;--borda:#23233a;--txt:#f2f2f7;--sub:#a1a1b5;--ciano:#22d3ee;--roxo:#a78bfa;--rosa:#f472b6}
html{scroll-behavior:smooth}
body{background:var(--bg);color:var(--txt);font-family:system-ui,-apple-system,"Segoe UI",Roboto,sans-serif;line-height:1.5;-webkit-font-smoothing:antialiased}
a{color:inherit;text-decoration:none}
.wrap{max-width:980px;margin:0 auto;padding:0 18px}
header.top{position:sticky;top:0;z-index:10;background:rgba(11,11,20,.88);backdrop-filter:blur(10px);border-bottom:1px solid #191928}
header.top .wrap{display:flex;align-items:center;justify-content:space-between;height:60px}
.logo{font-weight:900;font-size:20px;letter-spacing:-.5px}.logo span,.grad{background:linear-gradient(90deg,var(--ciano),var(--roxo),var(--rosa));-webkit-background-clip:text;background-clip:text;color:transparent}
nav.menu{display:flex;gap:16px;font-size:14px;color:var(--sub)}nav.menu a:hover{color:#fff}
@media(max-width:640px){nav.menu .esc{display:none}}
.hero{padding:34px 0 22px;position:relative;overflow:hidden}
.hero:before{content:"";position:absolute;width:420px;height:420px;right:-160px;top:-160px;background:radial-gradient(circle,#7c3aed44,transparent 65%);pointer-events:none}
.pill{display:inline-block;font-size:12px;font-weight:700;color:#a5f3fc;background:#0e3a44;border:1px solid #155e6e;padding:5px 11px;border-radius:99px}
h1{font-size:clamp(30px,7vw,48px);line-height:1.08;font-weight:900;margin:14px 0 10px;letter-spacing:-1px}
.sub{color:var(--sub);font-size:16px;max-width:620px}
.busca{margin-top:20px;display:flex;align-items:center;gap:10px;background:#161625;border:1px solid #2a2a40;border-radius:16px;padding:0 16px}
.busca input{flex:1;background:none;border:0;outline:0;color:#fff;font-size:16px;padding:15px 0}
.busca input::placeholder{color:#77778f}
.stats{display:flex;gap:22px;margin-top:14px;font-size:12px;color:#8a8aa3}.stats b{color:#fff;font-size:16px;display:block}
.cats{display:flex;gap:8px;flex-wrap:wrap;margin:8px 0 4px}
.cat{padding:9px 13px;border-radius:12px;background:#161625;border:1px solid #26263a;font-size:13.5px;font-weight:600;cursor:pointer;color:#fff;font-family:inherit}
.cat.on,.cat:hover{background:linear-gradient(90deg,#0891b2,#7c3aed);border-color:transparent}
.sec{display:flex;justify-content:space-between;align-items:baseline;margin:28px 0 12px}.sec h2{font-size:21px;font-weight:800}.sec a{font-size:13.5px;color:var(--roxo)}
.destaque{display:block;border-radius:20px;padding:20px;background:linear-gradient(135deg,#1e1b4b,#312e81 55%,#6d28d9);position:relative;overflow:hidden}
.destaque .tag{font-size:11px;font-weight:800;color:#fde68a;letter-spacing:.5px}.destaque h3{font-size:23px;margin:6px 0 4px}.destaque p{font-size:14px;color:#d4d4f5;max-width:80%}
.destaque .bt{margin-top:14px;display:inline-block;background:#fff;color:#312e81;font-weight:800;padding:10px 16px;border-radius:12px;font-size:14px}
.destaque .big{position:absolute;right:-4px;bottom:-16px;font-size:96px;opacity:.9}
.lista{display:grid;grid-template-columns:1fr;gap:10px}
@media(min-width:760px){.lista{grid-template-columns:1fr 1fr}}
.card{display:flex;gap:12px;align-items:center;background:var(--card);border:1px solid var(--borda);border-radius:18px;padding:13px;transition:border-color .15s}
.card:hover{border-color:#4c3d8f}
.ic{width:50px;height:50px;border-radius:14px;display:grid;place-items:center;font-weight:900;font-size:21px;flex:none;color:#fff;box-shadow:inset 0 0 0 1px rgba(255,255,255,.08)}
.inf{flex:1;min-width:0}.inf b{font-size:16px}.inf p{font-size:13px;color:#9a9ab0;margin-top:2px;line-height:1.35}
.tags{display:flex;gap:6px;margin-top:6px;flex-wrap:wrap}.t{font-size:10.5px;font-weight:700;padding:3px 7px;border-radius:7px}
.t.ualto{background:#052e1a;color:#4ade80}.t.umedio{background:#2e2405;color:#fbbf24}.t.ubaixo{background:#2e0a0a;color:#f87171}
.legenda{font-size:12.5px;color:#9a9ab0;margin-top:10px;display:flex;gap:12px;flex-wrap:wrap}
.t.g{background:#052e1a;color:#4ade80}.t.l{background:#2e1a05;color:#fbbf24}.t.c{background:#1e1b3a;color:#c4b5fd}.t.x{background:#2a0d1a;color:#f9a8d4}
.go{flex:none;width:40px;height:40px;border-radius:12px;background:#1f1f33;display:grid;place-items:center;color:#a5f3fc;font-size:18px}
.grade{display:grid;grid-template-columns:1fr 1fr;gap:10px}@media(min-width:760px){.grade{grid-template-columns:repeat(5,1fr)}}
.mini{background:var(--card);border:1px solid var(--borda);border-radius:16px;padding:14px;display:block}
.mini .e{font-size:26px}.mini b{display:block;margin-top:8px;font-size:14.5px}.mini small{color:#8a8aa3;font-size:12px}
.ad{margin:22px 0;min-height:90px;text-align:center}.ad:empty{display:none}
.vazio{display:none;color:var(--sub);text-align:center;padding:30px 0}
footer{margin-top:40px;padding:26px 0 36px;border-top:1px solid #1f1f30;color:#77778f;font-size:13px;line-height:1.8}
footer .logo{font-size:17px;margin-bottom:6px;color:#fff}footer a:hover{color:#fff}
.migalha{font-size:13px;color:#8a8aa3;margin:18px 0 6px}.migalha a{color:var(--roxo)}
.ficha{display:flex;gap:16px;align-items:center;margin:14px 0 6px}.ficha .ic{width:68px;height:68px;font-size:28px;border-radius:18px}
.ficha h1{font-size:clamp(28px,6vw,40px);margin:0}
.acao{display:flex;gap:10px;flex-wrap:wrap;margin:18px 0 8px}
.btn{display:inline-flex;align-items:center;gap:8px;padding:14px 20px;border-radius:14px;font-weight:800;font-size:15.5px;background:linear-gradient(90deg,#0891b2,#7c3aed);color:#fff}
.btn.sec2{background:#1a1a2b;border:1px solid #2a2a40}
.box{background:var(--card);border:1px solid var(--borda);border-radius:18px;padding:18px;margin-top:14px}
.box h2{font-size:18px;margin-bottom:8px}.box p{color:#cfcfe0;font-size:15.5px}
.box ol{padding-left:22px;color:#cfcfe0;font-size:15.5px}.box ol li{margin:7px 0}
.dica{background:linear-gradient(135deg,#0c2a33,#1b1740);border-color:#1f4b58}
.texto{max-width:720px}.texto h1{font-size:32px}.texto h2{font-size:20px;margin:22px 0 8px}.texto p,.texto li{color:#cfcfe0;font-size:15.5px;margin:8px 0}.texto ul{padding-left:20px}
form .campo{display:block;margin:12px 0}form label{font-size:14px;color:var(--sub)}form input,form textarea{width:100%;margin-top:6px;background:#161625;border:1px solid #2a2a40;border-radius:12px;padding:13px;color:#fff;font-size:16px;font-family:inherit}
.aviso{font-size:12.5px;color:#8a8aa3;margin-top:14px}
nav.menu{align-items:center}.nv{position:relative}.nv i{display:none;position:absolute;top:-3px;right:-9px;width:8px;height:8px;border-radius:50%;background:#f43f5e;box-shadow:0 0 0 2px #0b0b14}.nv.tem i{display:block}
.inst{font-family:inherit;font-size:13px;font-weight:800;color:#fff;background:linear-gradient(90deg,#0891b2,#7c3aed);border:0;border-radius:10px;padding:8px 11px;cursor:pointer}
.app .inst,.app .instbox{display:none!important}
.instbox{display:flex;gap:14px;align-items:center;margin-top:22px;padding:16px;border-radius:18px;background:linear-gradient(135deg,#0c2a33,#1b1740);border:1px solid #1f4b58}
.instbox .ico{width:54px;height:54px;flex:none;border-radius:14px}.instbox b{font-size:16px}.instbox p{font-size:13px;color:#b9b9cf;margin-top:2px}.instbox .inst{margin-top:9px;padding:10px 14px;font-size:14px}
.t.n{background:#3a0d1d;color:#fda4af}
.nov{display:grid;gap:10px}.ni{display:flex;gap:12px;background:var(--card);border:1px solid var(--borda);border-radius:16px;padding:14px}
.ni .em{font-size:22px;flex:none;width:30px;text-align:center}.ni b{font-size:15.5px;display:block}.ni p{font-size:13.5px;color:#a9a9c0;margin-top:3px}.ni .lk{display:inline-block;margin-top:6px;font-size:13px;font-weight:700;color:var(--roxo)}
.semana{margin:26px 0 10px;font-size:19px;font-weight:800}.semana small{display:block;font-size:12.5px;color:#8a8aa3;font-weight:600}
.modal{position:fixed;inset:0;background:rgba(0,0,0,.65);display:none;align-items:flex-end;justify-content:center;z-index:50;padding:14px}.modal.on{display:flex}
.modal .mc{background:#151524;border:1px solid #2a2a40;border-radius:22px;max-width:460px;width:100%;padding:22px}.modal h3{font-size:20px;margin-bottom:10px}.modal ol{padding-left:22px;color:#d4d4e6;font-size:15.5px}.modal li{margin:8px 0}.modal .btn{margin-top:14px;width:100%;justify-content:center;border:0;cursor:pointer;font-family:inherit}
.escolha{margin-top:22px;padding:18px;border-radius:20px;background:linear-gradient(135deg,#14122b,#1b1740);border:1px solid #2e2a5a}
.escolha h2{font-size:21px;font-weight:900}.escolha .sub2{font-size:13.5px;color:#b9b9cf;margin:2px 0 12px}
.opcoes{display:grid;grid-template-columns:1fr 1fr;gap:8px}@media(min-width:760px){.opcoes{grid-template-columns:repeat(5,1fr)}}
.op{font-family:inherit;color:#fff;background:#1d1b36;border:1px solid #34306a;border-radius:14px;padding:12px 10px;font-size:14.5px;font-weight:800;cursor:pointer;display:flex;align-items:center;gap:8px;text-align:left}
.op span{font-size:22px}.op.on{background:linear-gradient(90deg,#0891b2,#7c3aed);border-color:transparent}
.res{display:none;margin-top:14px}.res.on{display:block}.res h3{font-size:16px;margin-bottom:8px}
.ri{display:flex;gap:12px;align-items:center;background:var(--card);border:1px solid var(--borda);border-radius:16px;padding:12px;margin-bottom:8px}
.ri .ic{width:44px;height:44px;font-size:19px;border-radius:12px}.ri .tut{font-size:12.5px;font-weight:700;color:var(--roxo);display:inline-block;margin-top:4px}
.abrir{flex:none;background:linear-gradient(90deg,#0891b2,#7c3aed);color:#fff;font-weight:800;font-size:14px;padding:10px 13px;border-radius:12px}
.vertodas{display:block;text-align:center;font-size:14px;font-weight:700;color:var(--roxo);padding:8px}
"""

ICONE_SVG = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512"><defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#0891b2"/><stop offset=".55" stop-color="#7c3aed"/><stop offset="1" stop-color="#db2777"/></linearGradient><linearGradient id="h" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#ffffff"/><stop offset="1" stop-color="#e4e4f7"/></linearGradient></defs><rect width="512" height="512" rx="112" fill="url(#g)"/><g transform="translate(256 262) scale(1.28) translate(-256 -221)"><line x1="256" y1="148" x2="256" y2="104" stroke="#f8fafc" stroke-width="14" stroke-linecap="round"/>
<circle cx="256" cy="92" r="24" fill="#fde68a"/><circle cx="249" cy="85" r="7" fill="#fff" opacity=".8"/>
<rect x="98" y="222" width="40" height="84" rx="18" fill="#c7c3f2"/><rect x="374" y="222" width="40" height="84" rx="18" fill="#c7c3f2"/>
<rect x="120" y="146" width="272" height="228" rx="78" fill="url(#h)"/>
<rect x="154" y="186" width="204" height="150" rx="56" fill="#1e1b4b"/>
<ellipse cx="212" cy="250" rx="25" ry="29" fill="#22d3ee"/><ellipse cx="300" cy="250" rx="25" ry="29" fill="#22d3ee"/>
<circle cx="220" cy="240" r="8" fill="#fff"/><circle cx="308" cy="240" r="8" fill="#fff"/>
<path d="M222 294 Q256 320 290 294" fill="none" stroke="#22d3ee" stroke-width="11" stroke-linecap="round"/>
<circle cx="180" cy="300" r="11" fill="#f472b6" opacity=".55"/><circle cx="332" cy="300" r="11" fill="#f472b6" opacity=".55"/>
</g></svg>"""
ICONE_MASK_SVG = """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512"><defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#0891b2"/><stop offset=".55" stop-color="#7c3aed"/><stop offset="1" stop-color="#db2777"/></linearGradient><linearGradient id="h" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#ffffff"/><stop offset="1" stop-color="#e4e4f7"/></linearGradient></defs><rect width="512" height="512" fill="url(#g)"/><g transform="translate(256 250) scale(1.04) translate(-256 -221)"><line x1="256" y1="148" x2="256" y2="104" stroke="#f8fafc" stroke-width="14" stroke-linecap="round"/>
<circle cx="256" cy="92" r="24" fill="#fde68a"/><circle cx="249" cy="85" r="7" fill="#fff" opacity=".8"/>
<rect x="98" y="222" width="40" height="84" rx="18" fill="#c7c3f2"/><rect x="374" y="222" width="40" height="84" rx="18" fill="#c7c3f2"/>
<rect x="120" y="146" width="272" height="228" rx="78" fill="url(#h)"/>
<rect x="154" y="186" width="204" height="150" rx="56" fill="#1e1b4b"/>
<ellipse cx="212" cy="250" rx="25" ry="29" fill="#22d3ee"/><ellipse cx="300" cy="250" rx="25" ry="29" fill="#22d3ee"/>
<circle cx="220" cy="240" r="8" fill="#fff"/><circle cx="308" cy="240" r="8" fill="#fff"/>
<path d="M222 294 Q256 320 290 294" fill="none" stroke="#22d3ee" stroke-width="11" stroke-linecap="round"/>
<circle cx="180" cy="300" r="11" fill="#f472b6" opacity=".55"/><circle cx="332" cy="300" r="11" fill="#f472b6" opacity=".55"/>
</g></svg>"""


USO_TXT = {"alto": ("🟢", "Dá pra usar bastante"), "medio": ("🟡", "Grátis, mas limitado"), "baixo": ("🔴", "Só dá pra testar")}
def uso_tag(ia):
    i, t = USO_TXT[ia["uso"]]
    return f'<span class="t u{ia["uso"]}">{i} {t}</span>'

def selo_cls(s):
    return {"Grátis": "g", "Plano grátis": "l", "Créditos grátis": "x", "Teste grátis": "x"}.get(s, "g")


def head(titulo, desc, caminho, extra=""):
    url = DOM + caminho
    return f"""<!DOCTYPE html>
<html lang="pt-BR"><head>
<script async src="https://www.googletagmanager.com/gtm.js?id=GTM-NLXZNG2K"></script>
<script>window.dataLayer=window.dataLayer||[];function gtag(){{dataLayer.push(arguments);}}gtag('js',new Date());</script>
<meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>{e(titulo)}</title>
<meta name="description" content="{e(desc)}">
<link rel="canonical" href="{url}">
<meta property="og:type" content="website"><meta property="og:title" content="{e(titulo)}"><meta property="og:description" content="{e(desc)}"><meta property="og:url" content="{url}"><meta property="og:image" content="{DOM}/og.png"><meta property="og:image:width" content="1200"><meta property="og:image:height" content="630"><meta name="twitter:card" content="summary_large_image"><meta property="og:locale" content="pt_BR">
<meta name="theme-color" content="#0b0b14">
<link rel="icon" href="/icone.svg" type="image/svg+xml"><link rel="apple-touch-icon" href="/icone-180.png"><link rel="manifest" href="/manifest.webmanifest"><meta name="apple-mobile-web-app-capable" content="yes"><meta name="apple-mobile-web-app-title" content="IA Grátis">
<link rel="stylesheet" href="/estilo.css">
<script async src="https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js?client=ca-pub-4284149598671594" crossorigin="anonymous"></script>
{extra}
</head><body>
<aside class="lado" aria-label="Menu lateral"><a class="llogo" href="/"><img src="/icone-192.png" alt="" width="40" height="40"><span><b>IA Grátis <i>BR</i></b><small>IA grátis ao seu alcance</small></span></a>
<nav><a href="/" data-l="/">🏠 Início</a><a href="/#categorias" data-l="/categoria/">📂 Categorias</a><a href="/#todas" data-l="/ia/">🤖 Todas as IAs</a><a href="/ferramentas/" data-l="/ferramentas/ /ingles/ /digitacao/ /tradutor/ /prompts/ /calculadoras/">🧰 Ferramentas</a><a href="/guias/" data-l="/guias/">📖 Guias</a><a href="/novidades/" data-l="/novidades/">🆕 Novidades</a><a href="/sobre/" data-l="/sobre/">ℹ️ Sobre o site</a><a href="/contato/" data-l="/contato/">✉️ Contato</a></nav>
<div class="lbox"><div style="font-size:26px">📲</div><b>Leve no celular</b><p>Instale o app grátis e receba as IAs novas toda semana.</p><button class="inst" type="button" data-inst>Instalar o app</button></div></aside>
<script>(function(){{var p=location.pathname,m=null;document.querySelectorAll('.lado nav a').forEach(function(a){{a.getAttribute('data-l').split(' ').forEach(function(l){{if(l==='/'?p==='/':p.indexOf(l)===0)m=a}})}});if(m)m.className='on'}})();</script>
<header class="top"><div class="wrap"><a class="logo" href="/">IA Grátis <span>BR</span></a>
<nav class="menu"><a class="esc" href="/#categorias">Categorias</a><a class="esc" href="/#todas">Todas as IAs</a><a href="/ferramentas/">🧰 Ferramentas</a><a class="esc" href="/guias/">Guias</a><a class="nv" id="nv" href="/novidades/" aria-label="Novidades">🆕<span class="tx"> Novidades</span><i></i></a><button class="inst" type="button" data-inst>📲 Instalar</button></nav><form class="hbusca" action="/" role="search"><span>🔎</span><input name="q" type="search" placeholder="Buscar IAs, ferramentas ou categorias…" autocomplete="off" aria-label="Buscar"></form></div></header>
"""


def rodape():
    APOIO_LINK = '<a href="/apoie/" style="color:#c4b5fd;font-weight:800">💜 Apoie o site</a> · ' if globals().get("APOIO_ATIVO") else ""
    cats = " · ".join(f'<a href="/categoria/{c[0]}/">{e(c[1])}</a>' for c in CATS)
    return f"""<footer><div class="wrap"><div class="logo">IA Grátis <span class="grad">BR</span></div>
{SITE['descricao']}<br>{cats}<br>
{APOIO_LINK}<a href="/novidades/">Novidades</a> · <a href="/sobre/">Sobre</a> · <a href="/contato/">Contato</a> · <a href="/privacidade/">Política de privacidade</a> · <a href="/termos/">Termos de uso</a><br>
<span style="font-size:12px">Não somos ligados às empresas citadas. Os planos grátis mudam com frequência — confira sempre no site oficial. Atualizado toda semana — última atualização em {data_br(ULT['data'])}.</span>
</div></footer>
<div class="modal" id="mInst"><div class="mc"><h3>📲 Instalar o IA Grátis BR</h3><ol id="mPassos"></ol><button class="btn" type="button" id="mFecha">Entendi</button></div></div>
<script>
(function(){{
var ULT='{ULT['data']}',d=document,h=d.documentElement,ev=null;
var app=matchMedia('(display-mode: standalone)').matches||navigator.standalone;if(app)h.classList.add('app');
try{{if(localStorage.getItem('iagb_nov')!==ULT){{if(location.pathname.indexOf('/novidades/')===0)localStorage.setItem('iagb_nov',ULT);else d.getElementById('nv').classList.add('tem')}}}}catch(x){{}}
if('serviceWorker' in navigator)addEventListener('load',function(){{navigator.serviceWorker.register('/sw.js').catch(function(){{}})}});
addEventListener('beforeinstallprompt',function(e){{e.preventDefault();ev=e}});
addEventListener('appinstalled',function(){{h.classList.add('app')}});
var m=d.getElementById('mInst');d.getElementById('mFecha').onclick=function(){{m.classList.remove('on')}};m.onclick=function(e){{if(e.target===m)m.classList.remove('on')}};
var ios=/iphone|ipad|ipod/i.test(navigator.userAgent);
d.querySelectorAll('[data-inst]').forEach(function(b){{b.onclick=function(){{
if(ev){{ev.prompt();ev.userChoice.then(function(){{ev=null}});return}}
d.getElementById('mPassos').innerHTML=ios?'<li>Toque no botão <b>Compartilhar</b> (o quadrado com a setinha pra cima).</li><li>Escolha <b>Adicionar à Tela de Início</b>.</li><li>Toque em <b>Adicionar</b>. Pronto!</li>':'<li>Toque nos <b>três pontinhos ⋮</b> do navegador.</li><li>Escolha <b>Instalar app</b> ou <b>Adicionar à tela inicial</b>.</li><li>Confirme. O ícone aparece junto com seus aplicativos!</li>';
m.classList.add('on')}}}});
}})();
</script></body></html>"""


def card(ia):
    c = CAT[ia["cat"]]
    letra = ia["nome"][0].upper()
    return f"""<a class="card" href="/ia/{ia['slug']}/" data-cat="{ia['cat']}" data-busca="{e((ia['nome']+' '+ia['resumo']+' '+c[1]+' '+ia['sobre']).lower())}"><div class="ic" style="background:{ia['cor']}">{letra}</div><div class="inf"><b>{e(ia['nome'])}</b><p>{e(ia['resumo'])}</p><div class="tags">{'<span class="t n">🆕 Novidade</span>' if ia['slug'] in NOVOS else ''}{uso_tag(ia)}<span class="t c">{c[2]} {e(c[1])}</span></div></div><div class="go">›</div></a>"""


def escreve(caminho, conteudo):
    p = os.path.join(OUT, caminho.strip("/"))
    if caminho.endswith("/"):
        os.makedirs(p, exist_ok=True); p = os.path.join(p, "index.html")
    else:
        os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w", encoding="utf-8") as f:
        f.write(conteudo)


AD = '<div class="ad" data-ad="{}"></div>'
EMO = {"novo":"🆕","melhorou":"⬆️","mudou":"⚠️","saiu":"❌","site":"✨"}
def novidade(it):
    tipo, tit, slug, txt = it
    lk = f'<a class="lk" href="/ia/{slug}/">Ver tutorial →</a>' if slug else ""
    return f'<div class="ni"><div class="em">{EMO[tipo]}</div><div><b>{e(tit)}</b><p>{e(txt)}</p>{lk}</div></div>'

# ---------------- "O que você quer fazer?" ----------------
ACOES = [("imagem","🎨","Criar imagem"),("video","🎬","Fazer vídeo"),("musica","🎵","Fazer música"),("foto","🧽","Editar foto"),
         ("voz","🎙️","Voz e narração"),("chat","💬","Tirar dúvidas"),("codigo","🌐","Criar site ou app"),("design","🖼️","Posts e slides"),
         ("estudos","📚","Estudar"),("trabalho","💼","Trabalho")]
# as 3 primeiras de cada opção (se a IA sair do site, entra a próxima da categoria automaticamente)
ESCOLHA_TOP = {"imagem": ["gemini", "microsoft-designer", "seaart"], "video": ["kling", "google-flow", "pixverse"], "codigo": ["lovable", "cursor", "github-copilot"]}
def item_escolha(ia):
    return f'<div class="ri"><div class="ic" style="background:{ia["cor"]}">{ia["nome"][0].upper()}</div><div class="inf"><b>{e(ia["nome"])}</b><p>{e(ia["resumo"])}</p><div class="tags">{uso_tag(ia)}</div><a class="tut" href="/ia/{ia["slug"]}/">Como usar (passo a passo) →</a></div><a class="abrir" href="{ia["url"]}" target="_blank" rel="noopener nofollow" data-abrir="{ia["slug"]}">Abrir ↗</a></div>'
INSTBOX = '<div class="instbox"><img class="ico" src="/icone-192.png" alt=""><div><b>📲 Instale o app e não perca as atualizações</b><p>Toda semana tem novidade: IAs novas e grátis pra você. O app fica na tela inicial do celular e abre rapidinho.</p><button class="inst" type="button" data-inst>Instalar o app grátis</button></div></div>'
def bloco_escolha():
    bts, res = "", ""
    for cat, emo, txt in ACOES:
        itens = sorted([i for i in IAS if i["cat"] == cat], key=lambda x: (['alto','medio','baixo'].index(x['uso']), -x.get('pop', 0)))
        if not itens: continue
        por_slug = {i["slug"]: i for i in IAS}
        top = [por_slug[x] for x in ESCOLHA_TOP.get(cat, []) if x in por_slug]
        top = (top + [i for i in itens if i not in top])[:3]
        bts += f'<button class="op" type="button" data-op="{cat}"><span>{emo}</span>{e(txt)}</button>'
        res += f'<div class="res" id="r-{cat}"><h3>{emo} As melhores IAs grátis para {e(txt.lower())}:</h3>{"".join(item_escolha(i) for i in top)}<a class="vertodas" href="/categoria/{cat}/">Ver todas as {len(itens)} →</a></div>'
    return f'<section class="escolha" id="escolha"><h2>👉 O que você quer fazer?</h2><p class="sub2">Toque numa opção e veja as IAs grátis que fazem isso.</p><div class="opcoes">{bts}</div>{res}</section>'

# ---------------- início ----------------
destaque = next(i for i in IAS if i.get("destaque"))
pops = [i for i in IAS if i.get("pop")]
chips = '<button class="cat on" data-f="todas">🔥 Todas</button>' + "".join(f'<button class="cat" data-f="{c[0]}">{c[2]} {e(c[1])}</button>' for c in CATS)
grade = "".join(f'<a class="mini" href="/categoria/{c[0]}/"><div class="e">{c[2]}</div><b>{e(c[1])}</b><small>{sum(1 for i in IAS if i["cat"]==c[0])} IAs</small></a>' for c in CATS)
ld = {"@context": "https://schema.org", "@type": "WebSite", "name": SITE["nome"], "url": DOM + "/", "inLanguage": "pt-BR"}
index = head("IA Grátis BR — as melhores inteligências artificiais grátis em português", SITE["descricao"], "/",
             f'<script type="application/ld+json">{json.dumps(ld, ensure_ascii=False)}</script>') + f"""
<main class="wrap home">
<section class="hero">
<img class="robo" src="/icone-512.png" alt="" width="150" height="150">
<span class="pill">✨ Atualizado toda segunda às 10h · {data_br(ULT['data'])}</span>
<h1>Encontre a <span class="grad">IA grátis</span> perfeita pra você</h1>
<p class="sub">{len(IAS)} inteligências artificiais gratuitas, organizadas por categoria, com tutorial passo a passo em português.</p>
<label class="busca">🔎<input id="q" type="search" placeholder="O que você quer fazer? Ex: tirar fundo da foto" autocomplete="off"></label>
<div class="legenda"><span>🟢 Dá pra usar bastante</span><span>🟡 Grátis, mas limitado</span></div>
<div class="stats"><div><b>{len(IAS)}</b>IAs grátis</div><div><b>{len(CATS)}</b>categorias</div><div><b>100%</b>em português</div><div class="pc"><b>Toda segunda</b>novidades às 10h da manhã</div></div>
<a class="hcta" href="#todas">Ver todas as IAs →</a>
</section>
<div class="pcstats"><div><span>🤖</span><b>{len(IAS)} IAs grátis</b>com tutorial em português</div><div><span>📂</span><b>{len(CATS)} categorias</b>do chat ao vídeo</div><div><span>⚡</span><b>100% grátis</b>sem pagar nada</div><div><span>❤️</span><b>Toda segunda</b>novidades às 10h da manhã</div></div>
<div class="blk b-esc">{bloco_escolha()}
{INSTBOX}</div>
<div class="blk b-ferr"><div class="sec"><h2>🧰 Ferramentas grátis</h2></div>
<div class="ferr"><a href="/ingles/"><div class="e">🇺🇸</div><b>Inglês todo dia</b><p>5 frases por dia com áudio e quiz.</p></a><a href="/digitacao/"><div class="e">⌨️</div><b>Curso de digitação</b><p>Lições e teste de velocidade.</p></a><a href="/tradutor/"><div class="e">🌎</div><b>Tradutor rápido</b><p>Português, inglês, espanhol e mais.</p></a><a href="/prompts/"><div class="e">✨</div><b>Gerador de prompts</b><p>Monte o pedido perfeito para qualquer IA.</p></a><a href="/calculadoras/"><div class="e">🧮</div><b>Calculadoras</b><p>Porcentagem, regra de três e média.</p></a><a href="/guias/"><div class="e">📖</div><b>Guias passo a passo</b><p>Currículo, estudos, imagens e mais.</p></a></div>
<p style="margin-top:8px"><a href="/ferramentas/" style="color:#a78bfa;font-weight:800">Ver todas as ferramentas →</a></p></div>
<div class="blk b-nov"><div class="sec"><h2>🆕 Novidades da semana</h2><a href="/novidades/">Ver tudo →</a></div>
<div class="nov">{''.join(novidade(it) for it in ULT['itens'][:3])}</div></div>
<div class="blk b-dest"><div class="sec"><h2>⭐ IA da semana</h2></div>
<a class="destaque" href="/ia/{destaque['slug']}/"><div class="tag">ESCOLHA DA SEMANA</div><h3>{e(destaque['nome'])}: {e(destaque['resumo'].rstrip('.'))}</h3><p>{e(destaque['sobre'][:150].rsplit(' ',1)[0])}…</p><span class="bt">Ver tutorial →</span><div class="big">{CAT[destaque["cat"]][2]}</div></a></div>
<div class="blk b-pop"><div class="sec"><h2>🔥 Mais populares</h2><a href="#todas">Ver todas →</a></div>
<div class="lista">{''.join(card(i) for i in pops[:10])}</div>
{AD.format('home-1')}</div>
<div class="blk b-cat"><div class="sec" id="categorias"><h2>Explore por categoria</h2></div>
<div class="grade">{grade}</div></div>
<div class="blk b-todas"><div class="sec" id="todas"><h2>Todas as IAs grátis</h2></div>
<div class="cats" id="filtros">{chips}</div>
<div class="lista" id="lista" style="margin-top:10px">{''.join(card(i) for i in sorted(IAS, key=lambda x: ['alto','medio','baixo'].index(x['uso'])))}</div>
<p class="vazio" id="vazio">Nenhuma IA encontrada. Tente outra palavra 😉</p>
{AD.format('home-2')}</div>
</main>
<script>
(function(){{
var q=document.getElementById('q'),cards=[].slice.call(document.querySelectorAll('#lista .card')),f='todas',vazio=document.getElementById('vazio');
var sem=function(s){{return s.normalize('NFD').replace(/[\\u0300-\\u036f]/g,'').toLowerCase()}};
function filtra(){{var t=sem(q.value.trim()),n=0;cards.forEach(function(c){{var ok=(f==='todas'||c.dataset.cat===f)&&(!t||t.split(/\\s+/).every(function(p){{return sem(c.dataset.busca).indexOf(p)>-1}}));c.style.display=ok?'':'none';if(ok)n++}});vazio.style.display=n?'none':'block'}}
q.addEventListener('input',function(){{if(q.value&&location.hash!=='#todas'){{document.getElementById('todas').scrollIntoView({{behavior:'smooth'}})}}filtra()}});
(function(){{var hq=document.querySelector('.hbusca input'),hf=document.querySelector('.hbusca');if(hf)hf.onsubmit=function(ev){{ev.preventDefault()}};if(hq)hq.addEventListener('input',function(){{q.value=hq.value;q.dispatchEvent(new Event('input'))}});var u=new URLSearchParams(location.search).get('q');if(u){{q.value=u;if(hq)hq.value=u;filtra();setTimeout(function(){{document.getElementById('todas').scrollIntoView()}},50)}}}})();
document.querySelectorAll('#filtros .cat').forEach(function(b){{b.onclick=function(){{document.querySelectorAll('#filtros .cat').forEach(function(x){{x.classList.remove('on')}});b.classList.add('on');f=b.dataset.f;filtra()}}}});
document.querySelectorAll('#escolha .op').forEach(function(b){{b.onclick=function(){{var on=b.classList.contains('on');document.querySelectorAll('#escolha .op').forEach(function(x){{x.classList.remove('on')}});document.querySelectorAll('#escolha .res').forEach(function(x){{x.classList.remove('on')}});if(on)return;b.classList.add('on');var r=document.getElementById('r-'+b.dataset.op);r.classList.add('on');r.scrollIntoView({{behavior:'smooth',block:'nearest'}});try{{gtag('event','escolha_opcao',{{opcao:b.dataset.op}})}}catch(x){{}}}}}});
document.querySelectorAll('#escolha [data-abrir]').forEach(function(a){{a.addEventListener('click',function(){{try{{gtag('event','abrir_ia',{{ia:a.dataset.abrir,origem:'escolha'}})}}catch(x){{}}}})}});
}})();
</script>
""" + rodape()
escreve("/", index)

# ---------------- categorias ----------------
for slug, nome, emo, intro in CATS:
    itens = sorted([i for i in IAS if i["cat"] == slug], key=lambda x: ['alto','medio','baixo'].index(x['uso']))
    pg = head(f"{nome}: {len(itens)} IAs grátis — IA Grátis BR", intro, f"/categoria/{slug}/") + f"""
<main class="wrap">
<div class="migalha"><a href="/">Início</a> › {e(nome)}</div>
<h1>{emo} {e(nome)}</h1>
<p class="sub">{e(intro)}</p>
<div class="sec"><h2>{len(itens)} IAs grátis</h2></div>
<div class="lista">{''.join(card(i) for i in itens)}</div>
{AD.format('cat')}
<div class="sec"><h2>Outras categorias</h2></div>
<div class="grade">{''.join(f'<a class="mini" href="/categoria/{c[0]}/"><div class="e">{c[2]}</div><b>{e(c[1])}</b></a>' for c in CATS if c[0]!=slug)}</div>
</main>""" + rodape()
    escreve(f"/categoria/{slug}/", pg)

# ---------------- páginas das IAs ----------------
try:
    exec(open(os.path.join(os.path.dirname(__file__),'conteudo_extra.py'),encoding='utf-8').read())
except FileNotFoundError:
    EXTRA = {}
_POR_SLUG = {i["slug"]: i for i in IAS}
def bloco_extra(ia):
    x = EXTRA.get(ia["slug"])
    if not x: return "", ""
    nome = e(ia["nome"])
    h = ""
    if x.get("para"):
        h += f'<div class="box"><h2>👥 Para quem o {nome} é melhor</h2><ul>' + "".join(f"<li>{e(p)}</li>" for p in x["para"]) + "</ul></div>"
    if x.get("faq"):
        h += f'<div class="box"><h2>❓ Perguntas frequentes sobre o {nome}</h2>' + "".join(f'<h3 style="font-size:16px;margin:14px 0 4px">{e(q)}</h3><p>{e(a)}</p>' for q, a in x["faq"]) + "</div>"
    comp = [(_POR_SLUG[s], t) for s, t in x.get("comp", []) if s in _POR_SLUG]
    if comp:
        h += f'<div class="box"><h2>⚖️ {nome} ou outra IA?</h2><ul>' + "".join(f'<li><a href="/ia/{o["slug"]}/" style="color:#a78bfa;font-weight:700">{e(o["nome"])}</a>: {e(t)}.</li>' for o, t in comp) + "</ul></div>"
    ld = ""
    if x.get("faq"):
        ld = '<script type="application/ld+json">' + json.dumps({"@context": "https://schema.org", "@type": "FAQPage", "mainEntity": [{"@type": "Question", "name": q, "acceptedAnswer": {"@type": "Answer", "text": a}} for q, a in x["faq"]]}, ensure_ascii=False) + "</script>"
    return h, ld

for ia in IAS:
    _extra_html, _extra_ld = bloco_extra(ia)
    c = CAT[ia["cat"]]
    relacionadas = [i for i in IAS if i["cat"] == ia["cat"] and i["slug"] != ia["slug"]][:4]
    if len(relacionadas) < 2:
        relacionadas += [i for i in pops if i["slug"] != ia["slug"] and i not in relacionadas][:3]
    desc = f"{ia['nome']} é grátis? Veja o que dá para fazer de graça, o passo a passo em português e dicas. {ia['resumo']}"
    ld = {"@context": "https://schema.org", "@type": "SoftwareApplication", "name": ia["nome"], "url": ia["url"],
          "applicationCategory": c[1], "operatingSystem": "Web, Android", "offers": {"@type": "Offer", "price": "0", "priceCurrency": "BRL"}}
    passos = "".join(f"<li>{e(p)}</li>" for p in ia["passos"])
    pg = head(f"{ia['nome']} grátis: como usar, o que é grátis e dicas — IA Grátis BR", desc, f"/ia/{ia['slug']}/",
              f'<script type="application/ld+json">{json.dumps(ld, ensure_ascii=False)}</script>' + _extra_ld) + f"""
<main class="wrap">
<div class="migalha"><a href="/">Início</a> › <a href="/categoria/{c[0]}/">{e(c[1])}</a> › {e(ia['nome'])}</div>
<div class="ficha"><div class="ic" style="background:{ia['cor']}">{ia['nome'][0].upper()}</div><div><h1>{e(ia['nome'])}</h1><div class="tags">{uso_tag(ia)}<span class="t c">{c[2]} {e(c[1])}</span></div></div></div>
<p class="sub">{e(ia['resumo'])}</p>
<div class="acao"><a class="btn" href="{PARCEIROS.get(ia['slug'], ia['url'])}" target="_blank" rel="{'sponsored noopener' if ia['slug'] in PARCEIROS else 'noopener nofollow'}">Acessar {e(ia['nome'])} ↗</a><a class="btn sec2" href="/categoria/{c[0]}/">Ver parecidas</a></div>
<div class="box"><h2>O que é o {e(ia['nome'])}?</h2><p>{e(ia['sobre'])}</p></div>
<div class="box"><h2>💸 O que é grátis?</h2><p style="margin-bottom:8px"><b>{USO_TXT[ia['uso']][0]} {USO_TXT[ia['uso']][1]}.</b></p><p>{e(ia['gratis'])}</p></div>
{AD.format('ia-1')}
<div class="box"><h2>📲 Como usar, passo a passo</h2><ol>{passos}</ol></div>
<div class="box dica"><h2>💡 Dica</h2><p>{e(ia['dica'])}</p></div>
{_extra_html}
{'<p class="aviso">🤝 <b>Link de parceiro:</b> se você assinar um plano pago pelo botão acima, o IA Grátis BR recebe uma pequena comissão, sem nenhum custo extra pra você. O plano grátis continua grátis.</p>' if ia['slug'] in PARCEIROS else ''}
{INSTBOX}
<p class="aviso">As condições do plano grátis podem mudar a qualquer momento. Confira sempre no site oficial: <a href="{ia['url']}" target="_blank" rel="noopener nofollow" style="color:#a78bfa">{e(ia['url'].replace('https://',''))}</a></p>
{AD.format('ia-2')}
<div class="sec"><h2>Você também pode gostar</h2></div>
<div class="lista">{''.join(card(i) for i in relacionadas)}</div>
</main>""" + rodape()
    escreve(f"/ia/{ia['slug']}/", pg)

# ---------------- institucionais ----------------
def pagina(caminho, titulo, desc, corpo):
    escreve(caminho, head(f"{titulo} — IA Grátis BR", desc, caminho) + f'<main class="wrap texto"><div class="migalha"><a href="/">Início</a> › {e(titulo)}</div>{corpo}</main>' + rodape())

semanas = "".join(f'<div class="semana">{e(n["titulo"])}<small>Publicado em {data_br(n["data"])}</small></div><div class="nov">' + "".join(novidade(it) for it in n["itens"]) + "</div>" for n in NOVIDADES)
escreve("/novidades/", head("Novidades das IAs grátis — IA Grátis BR", "Toda semana: IAs grátis novas, o que mudou nos planos gratuitos e o que deixou de ser grátis.", "/novidades/") + f"""<main class="wrap">
<div class="migalha"><a href="/">Início</a> › Novidades</div>
<h1>🆕 Novidades da semana</h1>
<p class="sub">Toda semana conferimos as IAs grátis: o que chegou, o que melhorou e o que deixou de ser grátis.</p>
<div class="legenda"><span>🆕 Nova no site</span><span>⬆️ Melhorou</span><span>⚠️ Mudou</span><span>❌ Saiu da lista</span></div>
<div class="instbox"><img class="ico" src="/icone-192.png" alt=""><div><b>Não perca a próxima</b><p>Instale o app e volte toda semana pra ver as novidades.</p><button class="inst" type="button" data-inst>📲 Instalar agora</button></div></div>
{semanas}
{AD.format('nov')}
</main>""" + rodape())

pagina("/sobre/", "Sobre", "Conheça o IA Grátis BR, o guia brasileiro de inteligências artificiais gratuitas.", f"""
<h1>Sobre o IA Grátis BR</h1>
<p>O <b>IA Grátis BR</b> nasceu para responder uma pergunta simples: <b>qual IA eu posso usar de graça para fazer isso?</b></p>
<p>Todo dia surgem novas inteligências artificiais, mas muitas são pagas, em inglês ou difíceis de entender. Aqui você encontra as melhores IAs com versão gratuita, organizadas por categoria, explicadas em português simples e com passo a passo pensado para quem usa o celular.</p>
<h2>Como escolhemos as IAs</h2>
<ul><li>Precisa ter uma versão gratuita de verdade (plano grátis, créditos que renovam ou uso livre).</li><li>Precisa funcionar no Brasil e, de preferência, entender português.</li><li>Precisa ser útil no dia a dia: estudos, trabalho, redes sociais ou diversão.</li></ul>
<h2>Independência</h2>
<p>Não somos ligados às empresas citadas. O site é mantido com anúncios, o que permite que todo o conteúdo continue gratuito para você. Os planos grátis mudam com frequência; por isso sempre indicamos o site oficial de cada ferramenta.</p>
<p>Encontrou alguma informação desatualizada ou quer sugerir uma IA? <a href="/contato/" style="color:#a78bfa">Fale com a gente</a>.</p>""")

CONTATO_ATIVO = True
pagina("/contato/", "Contato", "Fale com o IA Grátis BR: sugestões de IAs, correções e parcerias.", """
<h1>Contato</h1>
<p>Quer sugerir uma IA grátis, avisar sobre uma informação desatualizada ou falar sobre parcerias? Mande um e-mail para a gente. Respondemos assim que possível.</p>
<div class="box" style="text-align:center;padding:22px"><div style="font-size:34px">📧</div><p style="font-size:18px;font-weight:800;margin:8px 0" id="em">contatoiagratisbr <span>arroba</span> gmail.com</p><p><a class="btn" id="eml" href="#">Enviar e-mail</a></p></div>
<p style="font-size:13.5px;color:#8a8aa3">Não pedimos senhas nem dados pessoais por e-mail. Desconfie de qualquer mensagem em nosso nome que peça isso.</p>
<script>(function(){var u='contatoiagratisbr',d='gmail.com',m=u+'@'+d;document.getElementById('em').textContent=m;var a=document.getElementById('eml');a.href='mailto:'+m+'?subject='+encodeURIComponent('Contato pelo site IA Grátis BR')})();</script>""")

pagina("/privacidade/", "Política de privacidade", "Política de privacidade do IA Grátis BR, cookies e anúncios.", f"""
<h1>Política de privacidade</h1>
<p>Última atualização: {SITE['atualizado']}.</p>
<p>Esta política explica como o <b>IA Grátis BR</b> ({DOM.replace('https://','')}) trata as informações de quem visita o site, de acordo com a Lei Geral de Proteção de Dados (LGPD).</p>
<h2>Informações que coletamos</h2>
<p>Não pedimos cadastro. Se você nos mandar um e-mail, usamos seu endereço e sua mensagem apenas para responder. Nossos servidores podem registrar dados técnicos básicos (como endereço IP e tipo de navegador) para segurança e estatísticas.</p>
<h2>Cookies e anúncios</h2>
<p>Usamos o Google AdSense para exibir anúncios. O Google e seus parceiros usam cookies para mostrar anúncios com base nas suas visitas a este e a outros sites. O uso do cookie de publicidade permite ao Google e aos parceiros veicular anúncios com base nas suas visitas a este site e/ou a outros sites na Internet.</p>
<p>Você pode desativar a publicidade personalizada nas <a href="https://adssettings.google.com" target="_blank" rel="noopener" style="color:#a78bfa">Configurações de anúncios do Google</a>. Saiba mais sobre como o Google usa dados em <a href="https://policies.google.com/technologies/partner-sites" target="_blank" rel="noopener" style="color:#a78bfa">policies.google.com/technologies/partner-sites</a>.</p>
<h2>Estatísticas de visitas</h2>
<p>Usamos o Google Analytics para entender, de forma agregada, quantas pessoas visitam o site e quais páginas são mais acessadas. Ele usa cookies e não recebe seu nome nem seu e-mail. Saiba mais em <a href="https://policies.google.com/technologies/partner-sites" target="_blank" rel="noopener" style="color:#a78bfa">policies.google.com</a>.</p>
<h2>Links para outros sites</h2>
<p>Indicamos sites de terceiros (as IAs). Ao acessá-los, valem as políticas de privacidade de cada um.</p>
<h2>Seus direitos</h2>
<p>Você pode pedir acesso, correção ou exclusão dos dados que nos enviou por e-mail a qualquer momento pela página de <a href="/contato/" style="color:#a78bfa">contato</a>. Para os dados usados pelo Google em anúncios e estatísticas, você pode gerenciar suas escolhas nas configurações de anúncios e na conta Google.</p>""")

pagina("/termos/", "Termos de uso", "Termos de uso do IA Grátis BR.", """
<h1>Termos de uso</h1>
<p>O IA Grátis BR é um guia informativo. As descrições, planos e preços das ferramentas citadas podem mudar sem aviso; confira sempre no site oficial antes de usar ou assinar.</p>
<p>Não somos responsáveis pelo conteúdo, pelos serviços ou pelo uso de dados das ferramentas de terceiros indicadas. As marcas citadas pertencem aos seus donos e são usadas apenas para identificação.</p>
<p>O conteúdo deste site (textos e organização) não pode ser copiado sem autorização.</p>""")

escreve("/404.html", head("Página não encontrada — IA Grátis BR", "Página não encontrada.", "/404") + '<main class="wrap texto"><h1>Ops! Página não encontrada 😅</h1><p>Mas tem muita IA grátis esperando por você.</p><p><a class="btn" href="/">Ver todas as IAs</a></p></main>' + rodape())

exec(open(os.path.join(os.path.dirname(__file__),'extras.py'),encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(__file__),'calculadoras.py'),encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(__file__),'ferramentas.py'),encoding='utf-8').read())
# ---------------- arquivos extras ----------------
with open(os.path.join(OUT, "estilo.css"), "w") as f: f.write(CSS + EXTRA_CSS)
with open(os.path.join(OUT, "icone.svg"), "w") as f: f.write(ICONE_SVG)
for a in os.listdir(ASSETS): shutil.copy(os.path.join(ASSETS, a), OUT)
man = {"name": "IA Grátis BR", "short_name": "IA Grátis", "description": SITE["descricao"], "lang": "pt-BR", "start_url": "/?app=1", "scope": "/", "display": "standalone",
       "background_color": "#0b0b14", "theme_color": "#0b0b14", "icons": [{"src": "/icone-192.png?v=3", "sizes": "192x192", "type": "image/png"}, {"src": "/icone-512.png?v=3", "sizes": "512x512", "type": "image/png"}, {"src": "/icone-mask-512.png?v=3", "sizes": "512x512", "type": "image/png", "purpose": "maskable"}],
       "shortcuts": [{"name": "Inglês todo dia", "url": "/ingles/"}, {"name": "Curso de digitação", "url": "/digitacao/"}, {"name": "Gerador de prompts", "url": "/prompts/"}, {"name": "Novidades da semana", "url": "/novidades/"}]}
with open(os.path.join(OUT, "manifest.webmanifest"), "w") as f: json.dump(man, f, ensure_ascii=False)
with open(os.path.join(OUT, "sw.js"), "w") as f: f.write("""// IA Grátis BR: abre rápido e funciona sem internet nas páginas já visitadas
var C='iagb-""" + ULT["data"] + """';
self.addEventListener('install',function(e){self.skipWaiting();e.waitUntil(caches.open(C).then(function(c){return c.addAll(['/','/novidades/','/prompts/','/ferramentas/','/ingles/','/digitacao/','/tradutor/','/estilo.css','/icone-192.png'])}))});
self.addEventListener('activate',function(e){e.waitUntil(caches.keys().then(function(k){return Promise.all(k.filter(function(n){return n!==C}).map(function(n){return caches.delete(n)}))}).then(function(){return self.clients.claim()}))});
self.addEventListener('fetch',function(e){var r=e.request;if(r.method!=='GET'||new URL(r.url).origin!==location.origin)return;
e.respondWith(fetch(r).then(function(res){if(res.ok){var cp=res.clone();caches.open(C).then(function(c){c.put(r,cp)})}return res}).catch(function(){return caches.match(r).then(function(m){return m||caches.match('/')})}))});
""")
urls = ["/", "/novidades/", "/sobre/", "/contato/", "/privacidade/", "/termos/"] + [f"/categoria/{c[0]}/" for c in CATS] + [f"/ia/{i['slug']}/" for i in IAS] + EXTRA_URLS
with open(os.path.join(OUT, "sitemap.xml"), "w") as f:
    f.write('<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n' + "".join(f"<url><loc>{DOM}{u}</loc></url>\n" for u in urls) + "</urlset>\n")
with open(os.path.join(OUT, "ads.txt"), "w") as f:
    f.write("google.com, pub-4284149598671594, DIRECT, f08c47fec0942fa0\n")
with open(os.path.join(OUT, "robots.txt"), "w") as f:
    f.write(f"User-agent: *\nAllow: /\nSitemap: {DOM}/sitemap.xml\n")
print(len(IAS), "IAs,", len(urls), "páginas")
