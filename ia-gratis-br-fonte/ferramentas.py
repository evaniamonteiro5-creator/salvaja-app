# -*- coding: utf-8 -*-
# Inglês todo dia, curso de digitação, tradutor e página de ferramentas. Roda dentro do gerar.py depois do extras.py.
import json as _json

EXTRA_CSS += r"""
.box ul{padding-left:22px;margin:6px 0}.box ul li{margin:5px 0}
.streak{display:flex;gap:10px;flex-wrap:wrap;margin:12px 0}.streak div{flex:1;min-width:92px;padding:12px;border-radius:14px;background:#121221;border:1px solid #23233a;text-align:center}.streak b{display:block;font-size:22px}.streak span{font-size:12.5px;color:#b9b9cf}.streak b span{font-size:inherit;color:inherit}
.fr{padding:14px;border-radius:16px;background:#121221;border:1px solid #23233a;margin:10px 0}.fr .en{font-size:18px;font-weight:800}.fr .pt{color:#b9b9cf;font-size:14.5px;margin-top:4px}.fr .pt.esc{filter:blur(6px);cursor:pointer}.fr .fcat{font-size:11.5px;color:#67e8f9;font-weight:800;letter-spacing:.3px;text-transform:uppercase}
.fr .bts{display:flex;gap:8px;margin-top:10px;flex-wrap:wrap}.fr .bts button,.qz button{font:inherit;font-size:14px;font-weight:800;padding:9px 13px;border-radius:11px;border:0;background:#1d1d33;color:#fff;cursor:pointer}
.qz .qop{display:block;width:100%;text-align:left;margin:8px 0;padding:13px!important;font-size:15.5px!important}.qz .qop.ok{background:#065f46}.qz .qop.no{background:#7f1d1d}
.qz .pg{font-size:13px;color:#b9b9cf}.qz h3{font-size:19px;margin:6px 0 4px}
.alvo{font-family:ui-monospace,Menlo,Consolas,monospace;font-size:19px;line-height:1.7;padding:14px;border-radius:14px;background:#0e0e1a;border:1px solid #2a2a44;word-break:break-word;white-space:pre-wrap;user-select:none}
.alvo .k{color:#34d399}.alvo .x{color:#fff;background:#b91c1c;border-radius:3px}.alvo .c{border-bottom:3px solid #67e8f9}.alvo .r{color:#6b6b88}
.dedo{margin:0 0 10px;padding:10px 14px;border-radius:12px;background:#16162a;border:1px solid #2a2a44;font-size:15px}.dedo small{color:#a9a9c2}
.tecl{margin-top:14px;padding:10px;border-radius:14px;background:#0b0b16;border:1px solid #23233a;user-select:none}
.kr{display:flex;gap:4px;margin:4px 0;justify-content:center}
.ky{flex:1 1 0;min-width:0;max-width:52px;height:38px;display:grid;place-items:center;border-radius:8px;background:#1c1c30;border:1px solid #2c2c48;border-bottom:4px solid #444;font:700 14px ui-monospace,Menlo,Consolas,monospace;color:#e5e5f5;transition:transform .08s}
.ky.kw{max-width:70px;font-size:16px;color:#8a8aa3}.ky.ksp{max-width:340px;flex:6 1 0;font-family:inherit;font-size:12px;color:#8a8aa3}
.ky.kh{text-decoration:underline;text-underline-offset:4px;text-decoration-thickness:2px}
.ky.kon{background:#fff;color:#111;transform:translateY(-2px);box-shadow:0 0 0 3px #67e8f9}.ky.kerr{background:#dc2626;color:#fff;box-shadow:0 0 0 3px #fca5a5}
.maos{display:flex;justify-content:center;gap:6px;margin-top:12px}.maos i{width:26px}
.mf{width:30px;height:46px;border-radius:15px 15px 8px 8px;display:grid;place-items:center;font-weight:800;font-size:12px;color:#111;opacity:.35;transition:all .1s}.maos .mf:nth-child(5),.maos .mf:nth-child(7){height:34px;align-self:flex-end}.maos .mf:nth-child(1),.maos .mf:nth-child(11){height:36px;align-self:flex-end}
.mf.mon{opacity:1;transform:translateY(-6px);box-shadow:0 0 14px currentColor}
.legd{font-size:12.5px;color:#a9a9c2;margin-top:10px;line-height:1.9}.legd span{display:inline-block;width:12px;height:12px;border-radius:4px;margin:0 4px 0 8px;vertical-align:-1px}
@media(max-width:520px){.kr{gap:2px}.ky{height:30px;font-size:11px;border-radius:6px;border-bottom-width:3px}.ky.kw{font-size:12px}.mf{width:22px;height:36px}.maos i{width:14px}}
.dig{width:100%;font:inherit;font-family:ui-monospace,Menlo,Consolas,monospace;font-size:18px;padding:12px;border-radius:12px;border:1px solid #2a2a44;background:#0e0e1a;color:#fff;margin-top:10px;resize:none}
.lic{display:flex;gap:8px;flex-wrap:wrap;margin:12px 0}.lic button{font:inherit;font-size:13.5px;padding:8px 12px;border-radius:999px;border:1px solid #2a2a44;background:#16162a;color:#d6d6ea;cursor:pointer}.lic button.on{background:linear-gradient(90deg,#0891b2,#7c3aed);border-color:transparent;color:#fff;font-weight:800}.lic button.feito::after{content:" ✓";color:#34d399}
.dres{display:none;margin-top:12px;padding:14px;border-radius:14px;background:#0b1f26;border:1px solid #1f4b58}.dres.on{display:block}
.troca{display:flex;gap:8px;align-items:center}.troca select{flex:1;min-width:0;font:inherit;font-size:15px;padding:11px 10px;border-radius:12px;border:1px solid #2a2a44;background:#0e0e1a;color:#fff}.troca button{font:inherit;font-size:18px;padding:9px 12px;border-radius:12px;border:1px solid #2a2a44;background:#16162a;color:#fff;cursor:pointer}
"""

APOIO_ATIVO = False  # ligar depois que o AdSense aprovar
APOIO_BOX = '' if not APOIO_ATIVO else '<div class="apbox"><b>💜 Gostou? Apoie o IA Grátis BR</b><p>O site é 100% gratuito. Se ele te ajudou, você pode apoiar com qualquer valor pelo Pix.</p><a class="btn" href="/apoie/">💜 Apoiar com Pix</a></div>'

# ---------------- Inglês todo dia ----------------
FRASES = [
 ("Básico","Nice to meet you.","Prazer em conhecer você."),
 ("Básico","How are you doing?","Como você está?"),
 ("Básico","I'm fine, thanks. And you?","Estou bem, obrigado(a). E você?"),
 ("Básico","What's your name?","Qual é o seu nome?"),
 ("Básico","My name is Maria.","Meu nome é Maria."),
 ("Básico","Where are you from?","De onde você é?"),
 ("Básico","I'm from Brazil.","Eu sou do Brasil."),
 ("Básico","See you later!","Até mais tarde!"),
 ("Básico","Have a nice day!","Tenha um bom dia!"),
 ("Básico","Thank you so much.","Muito obrigado(a)."),
 ("Básico","You're welcome.","De nada."),
 ("Básico","Excuse me.","Com licença."),
 ("Básico","I'm sorry.","Desculpa."),
 ("Básico","No problem.","Sem problema."),
 ("Básico","Good morning!","Bom dia!"),
 ("Básico","Good night!","Boa noite! (ao se despedir)"),
 ("Conversa","I don't understand.","Eu não entendo."),
 ("Conversa","Can you speak more slowly?","Você pode falar mais devagar?"),
 ("Conversa","Could you repeat that, please?","Você poderia repetir, por favor?"),
 ("Conversa","What does this mean?","O que isso significa?"),
 ("Conversa","How do you say this in English?","Como se diz isso em inglês?"),
 ("Conversa","I'm learning English.","Estou aprendendo inglês."),
 ("Conversa","I agree with you.","Eu concordo com você."),
 ("Conversa","That makes sense.","Isso faz sentido."),
 ("Conversa","I have no idea.","Não faço ideia."),
 ("Conversa","Just a moment, please.","Só um momento, por favor."),
 ("Conversa","What do you do for a living?","Você trabalha com o quê?"),
 ("Conversa","I really like it.","Eu gosto muito disso."),
 ("Conversa","It's up to you.","Você que sabe."),
 ("Conversa","Never mind.","Deixa pra lá."),
 ("Conversa","What's going on?","O que está acontecendo?"),
 ("Conversa","I'm on my way.","Estou a caminho."),
 ("Conversa","Take care!","Se cuida!"),
 ("Conversa","How was your weekend?","Como foi seu fim de semana?"),
 ("Conversa","Long time no see!","Quanto tempo sem te ver!"),
 ("Conversa","I miss you.","Sinto sua falta."),
 ("Viagem","Where is the bathroom?","Onde fica o banheiro?"),
 ("Viagem","How much does it cost?","Quanto custa?"),
 ("Viagem","I'd like to check in.","Eu gostaria de fazer o check-in."),
 ("Viagem","I have a reservation.","Eu tenho uma reserva."),
 ("Viagem","Where is the bus stop?","Onde fica o ponto de ônibus?"),
 ("Viagem","Can you help me, please?","Você pode me ajudar, por favor?"),
 ("Viagem","I'm lost.","Estou perdido(a)."),
 ("Viagem","Is it far from here?","É longe daqui?"),
 ("Viagem","Turn left at the corner.","Vire à esquerda na esquina."),
 ("Viagem","Go straight ahead.","Siga em frente."),
 ("Viagem","What time does it open?","Que horas abre?"),
 ("Viagem","One ticket, please.","Uma passagem, por favor."),
 ("Viagem","Where can I buy a SIM card?","Onde posso comprar um chip de celular?"),
 ("Viagem","Is there Wi-Fi here?","Tem Wi-Fi aqui?"),
 ("Viagem","What's the Wi-Fi password?","Qual é a senha do Wi-Fi?"),
 ("Viagem","Can you take a picture of us?","Você pode tirar uma foto da gente?"),
 ("Restaurante","A table for two, please.","Uma mesa para dois, por favor."),
 ("Restaurante","Can I see the menu?","Posso ver o cardápio?"),
 ("Restaurante","I'd like a glass of water.","Eu gostaria de um copo de água."),
 ("Restaurante","What do you recommend?","O que você recomenda?"),
 ("Restaurante","I'm allergic to peanuts.","Tenho alergia a amendoim."),
 ("Restaurante","The check, please.","A conta, por favor."),
 ("Restaurante","Can I pay by card?","Posso pagar no cartão?"),
 ("Restaurante","It was delicious!","Estava delicioso!"),
 ("Restaurante","To go, please.","Para viagem, por favor."),
 ("Restaurante","I'm just looking, thanks.","Só estou olhando, obrigado(a)."),
 ("Compras","Do you have this in a smaller size?","Tem esse num tamanho menor?"),
 ("Compras","Can I try it on?","Posso experimentar?"),
 ("Compras","It's too expensive.","Está caro demais."),
 ("Compras","Do you have a discount?","Tem desconto?"),
 ("Compras","I'll take it.","Vou levar."),
 ("Compras","Where is the fitting room?","Onde fica o provador?"),
 ("Compras","Can I get a receipt?","Pode me dar o recibo?"),
 ("Compras","Do you deliver?","Vocês fazem entrega?"),
 ("Trabalho","I'm looking for a job.","Estou procurando emprego."),
 ("Trabalho","I have experience in sales.","Tenho experiência em vendas."),
 ("Trabalho","I'm a fast learner.","Eu aprendo rápido."),
 ("Trabalho","When can you start?","Quando você pode começar?"),
 ("Trabalho","I can start next week.","Posso começar semana que vem."),
 ("Trabalho","Let's schedule a meeting.","Vamos marcar uma reunião."),
 ("Trabalho","I'll send you an email.","Vou te mandar um e-mail."),
 ("Trabalho","I'm working from home today.","Estou trabalhando de casa hoje."),
 ("Trabalho","Could you send me the file?","Você poderia me mandar o arquivo?"),
 ("Trabalho","I'll get back to you soon.","Te dou um retorno em breve."),
 ("Trabalho","Thanks for your help.","Obrigado(a) pela ajuda."),
 ("Trabalho","I'm running late.","Estou atrasado(a)."),
 ("Internet","Follow me for more tips!","Me siga para mais dicas!"),
 ("Internet","Link in bio.","Link na bio."),
 ("Internet","Don't forget to subscribe.","Não esqueça de se inscrever."),
 ("Internet","Leave a comment below.","Deixe um comentário aqui embaixo."),
 ("Internet","This app is free.","Esse aplicativo é grátis."),
 ("Internet","My phone is out of battery.","Meu celular está sem bateria."),
 ("Internet","Can you send me the link?","Você pode me mandar o link?"),
 ("Internet","I forgot my password.","Esqueci minha senha."),
 ("Expressões","Break a leg!","Boa sorte! (antes de uma apresentação)"),
 ("Expressões","It's a piece of cake.","É moleza."),
 ("Expressões","I'm feeling under the weather.","Estou meio indisposto(a)."),
 ("Expressões","Better late than never.","Antes tarde do que nunca."),
 ("Expressões","Let's call it a day.","Vamos encerrar por hoje."),
 ("Expressões","It costs an arm and a leg.","Custa os olhos da cara."),
 ("Expressões","I'm all ears.","Sou todo ouvidos."),
 ("Expressões","No pain, no gain.","Sem esforço, sem resultado."),
 ("Expressões","Time flies!","O tempo voa!"),
 ("Expressões","Hang in there!","Aguenta firme!"),
]

ING_JS = r"""
(function(){
var F=__FR__,d=document,N=5,K='iagb_ing';
function hoje(){var t=new Date();return t.getFullYear()+'-'+(t.getMonth()+1)+'-'+t.getDate()}
function diaN(){var t=new Date();return Math.floor(Date.UTC(t.getFullYear(),t.getMonth(),t.getDate())/864e5)}
function ld(){try{return JSON.parse(localStorage.getItem(K))||{}}catch(x){return{}}}
function sv(o){try{localStorage.setItem(K,JSON.stringify(o))}catch(x){}}
var st=ld(),dn=diaN(),ini=(dn*N)%F.length,dia=[];for(var i=0;i<N;i++)dia.push(F[(ini+i)%F.length]);
function placar(){var s=ld(),seq=s.seq||0;if(s.ult!==undefined&&dn-s.ult>1)seq=0;
d.getElementById('sSeq').textContent=seq;d.getElementById('sTot').textContent=s.tot||0;d.getElementById('sRec').textContent=s.rec||0;
d.getElementById('feito').style.display=s.ult===dn?'block':'none'}
var vozes=[];function carrega(){if(window.speechSynthesis)vozes=speechSynthesis.getVoices()}carrega();if(window.speechSynthesis)speechSynthesis.onvoiceschanged=carrega;
function fala(t,lento){if(!window.speechSynthesis){alert('Seu navegador não tem leitura em voz alta.');return}speechSynthesis.cancel();var u=new SpeechSynthesisUtterance(t);u.lang='en-US';u.rate=lento?0.6:0.9;
var v=vozes.filter(function(x){return/^en[-_]US/i.test(x.lang)})[0]||vozes.filter(function(x){return/^en/i.test(x.lang)})[0];if(v)u.voice=v;speechSynthesis.speak(u)}
var L=d.getElementById('lista');
dia.forEach(function(f,i){var c=d.createElement('div');c.className='fr';
c.innerHTML='<div class="fcat">'+f[0]+'</div><div class="en"></div><div class="pt esc" title="Toque para ver a tradução"></div><div class="bts"><button type="button" data-a="1">🔊 Ouvir</button><button type="button" data-a="2">🐢 Devagar</button><button type="button" data-a="3">👀 Tradução</button></div>';
c.querySelector('.en').textContent=f[1];var p=c.querySelector('.pt');p.textContent=f[2];
c.querySelectorAll('button').forEach(function(b){b.onclick=function(){var a=b.getAttribute('data-a');if(a==='1')fala(f[1]);if(a==='2')fala(f[1],1);if(a==='3')p.classList.remove('esc')}});
p.onclick=function(){p.classList.remove('esc')};L.appendChild(c)});
var Q=d.getElementById('quiz'),qi=0,ac=0,ordem=[];
function emb(a){for(var i=a.length-1;i>0;i--){var j=Math.floor(Math.random()*(i+1)),t=a[i];a[i]=a[j];a[j]=t}return a}
function pergunta(){if(qi>=ordem.length)return fim();var f=ordem[qi],ops=[f[1]];
while(ops.length<3){var o=F[Math.floor(Math.random()*F.length)][1];if(ops.indexOf(o)<0)ops.push(o)}emb(ops);
Q.innerHTML='<div class="pg">Pergunta '+(qi+1)+' de '+ordem.length+'</div><h3></h3><p style="color:#b9b9cf;font-size:14px">Qual é a frase certa em inglês?</p>';
Q.querySelector('h3').textContent=f[2];
ops.forEach(function(o){var b=d.createElement('button');b.type='button';b.className='qop';b.textContent=o;b.onclick=function(){
if(Q.getAttribute('data-r'))return;Q.setAttribute('data-r','1');var ok=o===f[1];if(ok)ac++;b.classList.add(ok?'ok':'no');
if(!ok)Q.querySelectorAll('.qop').forEach(function(x){if(x.textContent===f[1])x.classList.add('ok')});fala(f[1]);
setTimeout(function(){Q.removeAttribute('data-r');qi++;pergunta()},ok?900:1900)};Q.appendChild(b)})}
function fim(){var s=ld(),seq=s.seq||0;if(s.ult!==dn){seq=(s.ult===dn-1)?seq+1:1;s.ult=dn;s.seq=seq;s.tot=(s.tot||0)+N;if(seq>(s.rec||0))s.rec=seq;sv(s)}
Q.innerHTML='<h3>'+(ac===ordem.length?'🏆 Perfeito!':ac>=3?'👏 Mandou bem!':'💪 Bora treinar mais!')+'</h3><p>Você acertou <b>'+ac+' de '+ordem.length+'</b>. Volte amanhã para 5 frases novas e manter sua sequência 🔥.</p><div class="acoes"><button type="button" class="pri" id="denovo">Fazer de novo</button></div>';
d.getElementById('denovo').onclick=comeca;placar();if(window.gtag)gtag('event','ingles_quiz',{acertos:ac})}
function comeca(){qi=0;ac=0;ordem=emb(dia.slice());Q.style.display='block';pergunta();Q.scrollIntoView({behavior:'smooth',block:'start'})}
d.getElementById('btQuiz').onclick=comeca;placar();
})();
"""

escreve("/ingles/", head("Inglês todo dia grátis: 5 frases por dia com áudio — IA Grátis BR",
  "Aprenda inglês grátis com 5 frases novas por dia, áudio com pronúncia, tradução e quiz rápido. Mantenha sua sequência de dias seguidos.", "/ingles/") + f"""<main class="wrap">
<div class="migalha"><a href="/">Início</a> › <a href="/ferramentas/">Ferramentas</a> › Inglês todo dia</div>
<h1>🇺🇸 Inglês todo dia</h1>
<p class="sub">5 frases úteis por dia, com áudio e quiz. Leva 3 minutos. Volte amanhã para frases novas!</p>
<div class="streak"><div><b>🔥 <span id="sSeq">0</span></b><span>dias seguidos</span></div><div><b id="sTot">0</b><span>frases estudadas</span></div><div><b>🏆 <span id="sRec">0</span></b><span>maior sequência</span></div></div>
<div id="feito" class="dica" style="display:none;padding:12px 14px;border-radius:14px;background:#0b1f26;border:1px solid #1f4b58">✅ Lição de hoje concluída! Pode revisar à vontade.</div>
<h2>📅 Frases de hoje</h2>
<p style="color:#b9b9cf;font-size:14px">Ouça, repita em voz alta e tente adivinhar a tradução antes de tocar em “Tradução”.</p>
<div id="lista"></div>
<div class="acoes"><button type="button" class="pri" id="btQuiz">🎯 Fazer o quiz de hoje</button></div>
<div id="quiz" class="tool qz" style="display:none"></div>
{AD.format('ingles')}
<div class="texto">
<h2>Como aprender inglês sozinho, grátis</h2>
<p>O segredo é a constância: 5 frases por dia viram mais de 150 por mês. Ouça a pronúncia, repita em voz alta e use a frase em alguma situação do seu dia.</p>
<ul><li>Para conversar e corrigir sua pronúncia, use o {ia_link('chatgpt')} ou o {ia_link('gemini')} no modo voz e peça: “Converse comigo em inglês básico e corrija meus erros”.</li><li>Para traduzir textos, use o nosso <a href="/tradutor/" style="color:#a78bfa">tradutor rápido</a>.</li><li>Crie lembretes: estude sempre no mesmo horário, como no ônibus ou antes de dormir.</li></ul>
<div class="dica">💡 Instale o app do IA Grátis BR e deixe o Inglês todo dia na tela inicial. Fica mais fácil não perder a sequência 🔥.</div>
</div>
<div class="instbox"><img class="ico" src="/icone-192.png" alt=""><div><b>Não perca sua sequência</b><p>Instale o app e abra direto no Inglês todo dia.</p><button class="inst" type="button" data-inst>📲 Instalar agora</button></div></div>
{APOIO_BOX}
</main>
<script>{ING_JS.replace('__FR__', _json.dumps(FRASES, ensure_ascii=False))}</script>""" + rodape())

# ---------------- Curso de digitação ----------------
LICOES = [
 ("1. Fileira do meio", "Coloque os indicadores no F e no J (eles têm um risquinho). Os outros dedos ficam ao lado, sem olhar para o teclado.",
  "asdf jklç asdf jklç fff jjj ddd kkk sss lll aaa ççç fada sala lasca falas sal dada salsa jaja asa"),
 ("2. Fileira de cima", "Suba o dedo e volte sempre para a fileira do meio. O Q, W, E, R e T são da mão esquerda.",
  "que quer queria tipo terra roupa porta pouco outro teu seu peito tropa quieto prato pirulito"),
 ("3. Fileira de baixo", "O dedo desce e volta. O Z é do mindinho esquerdo e o M é do indicador direito.",
  "zinco vaca nem bem casa voz cama zebra banco vinho mexe cinco nuvem bom xixi mamão"),
 ("4. Palavras comuns", "Mantenha o ritmo constante, mesmo que devagar. Velocidade vem com o tempo.",
  "casa trabalho escola amigo dinheiro celular comida tempo cidade pessoa semana mundo verdade caminho"),
 ("5. Frases curtas", "Use o polegar para o espaço. Não pare para olhar o teclado.",
  "hoje vou estudar um pouco. o dia esta bonito. a vida e feita de pequenas vitorias. quem treina todo dia melhora."),
 ("6. Maiúsculas e pontuação", "Para letra maiúscula, segure o Shift com o mindinho da mão oposta.",
  "Bom dia, Maria! Tudo bem? Eu moro no Brasil. O site se chama IA Gratis BR. Vamos treinar mais, combinado?"),
 ("7. Números", "Os números ficam na fileira mais alta. Tente não olhar!",
  "1 2 3 4 5 6 7 8 9 0 10 25 50 100 2027 15 de maio 3 horas 7 dias 12 meses 365 dias"),
 ("8. Teste de velocidade", "Digite o mais rápido que conseguir, sem errar. Esse é o seu teste de WPM (palavras por minuto).",
  "A tecnologia muda o mundo todos os dias. Quem aprende a usar o computador e a internet tem mais chances de conseguir um bom emprego. Digitar rapido economiza tempo no trabalho e nos estudos."),
]

DIG_JS = r"""
(function(){
var L=__LI__,d=document,K='iagb_dig',at=0,t0=0,erros=0,ant='',fim=false,timer=null;
function ld(){try{return JSON.parse(localStorage.getItem(K))||{}}catch(x){return{}}}
function sv(o){try{localStorage.setItem(K,JSON.stringify(o))}catch(x){}}
var A=d.getElementById('alvo'),I=d.getElementById('dig'),R=d.getElementById('res'),bar=d.getElementById('lic');
function botoes(){var s=ld();bar.innerHTML='';L.forEach(function(l,i){var b=d.createElement('button');b.type='button';b.textContent=l[0].split('. ')[0]+'. '+l[0].split('. ')[1];
if(i===at)b.className='on';if(s[i])b.classList.add('feito');b.onclick=function(){abre(i)};bar.appendChild(b)})}
var KB=[["'1234567890-=","⌫"],["⇥","qwertyuiop´["],["⇪","asdfghjklç~]","↵"],["⇧","\\zxcvbnm,.;/","⇧"],["␣"]];
var FG={};("'1qaz\\".split('')).forEach(function(c){FG[c]=0});"2wsx".split('').forEach(function(c){FG[c]=1});"3edc".split('').forEach(function(c){FG[c]=2});"45rtfgvb".split('').forEach(function(c){FG[c]=3});
"67yuhjnm".split('').forEach(function(c){FG[c]=6});"8ik,".split('').forEach(function(c){FG[c]=7});"9ol.".split('').forEach(function(c){FG[c]=8});"0-=p´[ç~];/".split('').forEach(function(c){FG[c]=9});FG['␣']=4;
var DN=['Mindinho esquerdo','Anelar esquerdo','Médio esquerdo','Indicador esquerdo','Polegar','Polegar','Indicador direito','Médio direito','Anelar direito','Mindinho direito'];
var DC=['#a855f7','#3b82f6','#22c55e','#eab308','#94a3b8','#94a3b8','#eab308','#22c55e','#3b82f6','#a855f7'];
var SH={'!':'1','@':'2','#':'3','$':'4','%':'5','"':"'",'?':'/',':':';','_':'-','+':'=','<':',','>':'.','`':'´','^':'~'};
var TK=d.getElementById('tecl'),MA=d.getElementById('maos'),DD=d.getElementById('dedo'),KEL={};
KB.forEach(function(r){var row=d.createElement('div');row.className='kr';r.forEach(function(g){var arr=g.length>1&&g!=='⌫'&&g!=='⇥'&&g!=='⇪'&&g!=='↵'&&g!=='⇧'&&g!=='␣'?g.split(''):[g];
arr.forEach(function(c){var k=d.createElement('span');k.className='ky'+(c.length&&('⌫⇥⇪↵⇧'.indexOf(c)>-1)?' kw':'')+(c==='␣'?' ksp':'');k.textContent=c==='␣'?'espaço':c.toUpperCase();
var f=c==='⇧'?(r.indexOf(g)===0?0:9):(c==='⇥'||c==='⇪'?0:(c==='↵'||c==='⌫'?9:FG[c]));if(f!==undefined)k.style.borderBottomColor=DC[f];if(c==='f'||c==='j')k.classList.add('kh');
var id=c==='⇧'?(r.indexOf(g)===0?'shl':'shr'):c;KEL[id]=k;row.appendChild(k)})});TK.appendChild(row)});
DN.forEach(function(n,i){var s=d.createElement('span');s.className='mf';s.style.background=DC[i];s.title=n;s.textContent=['M','A','M','I','P','P','I','M','A','M'][i];MA.appendChild(s);if(i===4){var g=d.createElement('i');MA.appendChild(g)}});
function teclas(ch){if(ch===undefined)return null;if(ch===' ')return{k:['␣'],t:'espaço'};var low=ch.toLowerCase(),ks=[],nm=ch;
if(ch==='ç'||ch==='Ç'){ks=['ç']}else{var n=ch.normalize('NFD'),b=n[0],m=n.slice(1);if(m){var dk={'\u0303':'~','\u0301':'´','\u0300':'`','\u0302':'^'}[m];if(dk){var pre=SH[dk]?[SH[dk],'sh']:[dk];ks=ks.concat(pre)}low=b.toLowerCase();ch=b}
 if(SH[ch]){ks.push(SH[ch]);ks.push('sh')}else{ks.push(low);if(ch!==low&&/[a-z]/i.test(ch))ks.push('sh')}}
return{k:ks,t:nm}}
var ULT=[];function kb(ch){ULT.forEach(function(k){k.classList.remove('kon','kerr')});ULT=[];[].forEach.call(MA.children,function(x){x.classList&&x.classList.remove('mon')});
var t=teclas(ch);if(!t){DD.innerHTML='🎉 Terminou!';return}var fs=[],nomes=[];
t.k.forEach(function(c){var base=c==='sh'?null:c;if(c==='sh'){var outra=FG[t.k[0]]!==undefined&&FG[t.k[0]]>=5?'shl':'shr';c=outra}var el=KEL[c];if(el){el.classList.add('kon');ULT.push(el)}
 var f=c==='shl'?0:c==='shr'?9:FG[c];if(f!==undefined&&fs.indexOf(f)<0){fs.push(f);nomes.push(DN[f])}});
fs.forEach(function(f){var el=MA.children[f>=5?f+1:f];if(el)el.classList.add('mon')});
DD.innerHTML='👉 Próxima tecla: <b>'+(t.t===' '?'ESPAÇO':t.t.replace('<','&lt;'))+'</b> · use o <b style="color:'+DC[fs[0]]+'">'+nomes.join(' + ')+'</b>'+(t.k.length>1&&t.k.indexOf('sh')<0?' <small>(acento primeiro, depois a letra)</small>':'')}
function erroK(){ULT.forEach(function(k){k.classList.add('kerr')})}

function pinta(){var alvo=L[at][2],v=I.value,h='';for(var i=0;i<alvo.length;i++){var ch=alvo[i]==='<'?'&lt;':alvo[i];
if(i<v.length)h+='<span class="'+(v[i]===alvo[i]?'k':'x')+'">'+ch+'</span>';else if(i===v.length)h+='<span class="c">'+ch+'</span>';else h+='<span class="r">'+ch+'</span>'}
A.innerHTML=h;kb(alvo[v.length])}
function stats(){var v=I.value,alvo=L[at][2],ok=0;for(var i=0;i<v.length;i++)if(v[i]===alvo[i])ok++;
var min=t0?Math.max((Date.now()-t0)/60000,1/60):0,wpm=min?Math.round(ok/5/min):0,prec=v.length?Math.max(0,Math.round(100*(v.length-erros)/v.length)):100;
d.getElementById('wpm').textContent=wpm;d.getElementById('prec').textContent=prec+'%';return{wpm:wpm,prec:prec}}
function abre(i){at=i;I.value='';ant='';t0=0;erros=0;fim=false;clearInterval(timer);I.disabled=false;R.classList.remove('on');
d.getElementById('dica').textContent=L[i][1];d.getElementById('titLic').textContent=L[i][0];var s=ld();d.getElementById('rec').textContent=s[i]?s[i]+' wpm':'—';
pinta();stats();botoes()}
I.addEventListener('input',function(){if(fim)return;var v=I.value,alvo=L[at][2];if(!t0&&v.length){t0=Date.now();timer=setInterval(stats,500)}
var errou=false;if(v.length>ant.length){for(var j=ant.length;j<v.length;j++)if(v[j]!==alvo[j]){erros++;errou=true}}ant=v;pinta();if(errou){var ex=alvo[v.length-1];kb(ex);erroK();setTimeout(function(){kb(alvo[I.value.length])},450)}var s=stats();
if(v.length>=alvo.length){fim=true;clearInterval(timer);I.disabled=true;var st=ld(),novo=!st[at]||s.wpm>st[at];if(s.prec>=80&&novo){st[at]=s.wpm;sv(st);d.getElementById('rec').textContent=s.wpm+' wpm'}
R.innerHTML='<b style="font-size:18px">'+(s.prec>=95?'🏆 Excelente!':s.prec>=80?'👏 Muito bem!':'💪 Quase lá!')+'</b><p style="margin-top:6px">Velocidade: <b>'+s.wpm+' palavras por minuto</b> · Precisão: <b>'+s.prec+'%</b>'+(s.prec>=80&&novo?' · 🎉 Novo recorde!':'')+'</p>'+(s.prec<80?'<p style="font-size:14px;color:#b9b9cf">Para contar como concluída, a precisão precisa ser de pelo menos 80%. Vá mais devagar.</p>':'')+'<div class="acoes"><button type="button" id="rep">🔁 Repetir</button>'+(at<L.length-1?'<button type="button" class="pri" id="prox">Próxima lição →</button>':'')+'</div>';
R.classList.add('on');d.getElementById('rep').onclick=function(){abre(at);I.focus()};var p=d.getElementById('prox');if(p)p.onclick=function(){abre(at+1);I.focus()};
botoes();if(window.gtag)gtag('event','digitacao_fim',{licao:at+1,wpm:s.wpm})}});
I.addEventListener('paste',function(e){e.preventDefault()});
A.onclick=function(){I.focus()};
abre(0);
})();
"""

escreve("/digitacao/", head("Curso de digitação grátis online em português — IA Grátis BR",
  "Aprenda a digitar rápido com 8 lições grátis: posição dos dedos, fileiras do teclado, frases e teste de velocidade com recorde.", "/digitacao/") + f"""<main class="wrap">
<div class="migalha"><a href="/">Início</a> › <a href="/ferramentas/">Ferramentas</a> › Curso de digitação</div>
<h1>⌨️ Curso de digitação grátis</h1>
<p class="sub">8 lições do básico ao teste de velocidade. Funciona no computador e também treina a digitação no celular.</p>
<div class="lic" id="lic"></div>
<div class="tool">
<b id="titLic" style="font-size:17px"></b>
<p id="dica" style="color:#b9b9cf;font-size:14px;margin:4px 0 10px"></p>
<div class="streak"><div><b id="wpm">0</b><span>palavras/min</span></div><div><b id="prec">100%</b><span>precisão</span></div><div><b id="rec">—</b><span>seu recorde</span></div></div>
<div class="dedo" id="dedo"></div>
<div class="alvo" id="alvo"></div>
<textarea class="dig" id="dig" rows="3" placeholder="Comece a digitar aqui o texto acima…" autocomplete="off" autocorrect="off" autocapitalize="off" spellcheck="false"></textarea>
<div class="tecl" id="tecl" aria-hidden="true"></div>
<div class="maos" id="maos" aria-hidden="true"></div>
<p class="legd"><span style="background:#a855f7"></span>Mindinho <span style="background:#3b82f6"></span>Anelar <span style="background:#22c55e"></span>Médio <span style="background:#eab308"></span>Indicador <span style="background:#94a3b8"></span>Polegar · As teclas <b>F</b> e <b>J</b> têm um risquinho: é onde ficam os indicadores.</p>
<div class="dres" id="res"></div>
</div>
{AD.format('digitacao')}
<div class="texto">
<h2>Dicas para digitar mais rápido</h2>
<ul><li><b>Não olhe para o teclado.</b> No começo é mais lento, mas é o único jeito de ficar rápido de verdade.</li><li><b>Precisão antes da velocidade.</b> Errar e apagar gasta mais tempo do que ir devagar.</li><li><b>15 minutos por dia</b> valem mais do que 2 horas uma vez por semana.</li><li>Postura: costas apoiadas, pulsos retos e a tela na altura dos olhos.</li></ul>
<h2>Quanto é uma boa velocidade?</h2>
<p>Até 25 palavras por minuto é iniciante. De 35 a 45 já é bom para a maioria dos empregos de escritório. Acima de 60 é rápido. Muitas vagas de recepção, telemarketing e digitação pedem pelo menos 40.</p>
<div class="dica">💡 Coloque “digitação: X palavras por minuto” no seu currículo. Veja o <a href="/guias/curriculo-com-ia/" style="color:#a78bfa">guia de currículo com IA</a>.</div>
</div>
{APOIO_BOX}
</main>
<script>{DIG_JS.replace('__LI__', _json.dumps(LICOES, ensure_ascii=False))}</script>""" + rodape())

# ---------------- Tradutor rápido ----------------
TRAD_JS = r"""
(function(){
var d=document,T=d.getElementById('tx'),De=d.getElementById('de'),Pa=d.getElementById('pa'),E=d.getElementById('erro');
var NOMES={pt:'português',en:'inglês',es:'espanhol',fr:'francês',it:'italiano',de:'alemão',ja:'japonês',ko:'coreano'};
var VOZ={pt:'pt-BR',en:'en-US',es:'es-ES',fr:'fr-FR',it:'it-IT',de:'de-DE',ja:'ja-JP',ko:'ko-KR'};
function pega(){var t=T.value.trim();E.style.display=t?'none':'block';return t}
d.getElementById('inv').onclick=function(){var a=De.value;De.value=Pa.value;Pa.value=a};
d.getElementById('goo').onclick=function(){var t=pega();if(!t)return;window.open('https://translate.google.com/?sl='+De.value+'&tl='+Pa.value+'&text='+encodeURIComponent(t)+'&op=translate','_blank','noopener');if(window.gtag)gtag('event','traduzir',{via:'google',para:Pa.value})};
d.getElementById('gpt').onclick=function(){var t=pega();if(!t)return;var q='Traduza o texto abaixo do '+NOMES[De.value]+' para o '+NOMES[Pa.value]+' de forma natural, como um nativo falaria. Depois explique em português as palavras mais difíceis:\n\n'+t;
window.open('https://chatgpt.com/?q='+encodeURIComponent(q),'_blank','noopener');if(window.gtag)gtag('event','traduzir',{via:'chatgpt',para:Pa.value})};
d.getElementById('ouv').onclick=function(){var t=pega();if(!t)return;if(!window.speechSynthesis){alert('Seu navegador não tem leitura em voz alta.');return}speechSynthesis.cancel();var u=new SpeechSynthesisUtterance(t);u.lang=VOZ[De.value];u.rate=.9;speechSynthesis.speak(u)};
d.getElementById('lim').onclick=function(){T.value='';T.focus()};
T.addEventListener('input',function(){d.getElementById('cont').textContent=T.value.length+' caracteres';if(T.value.trim())E.style.display='none'});
})();
"""
_OPC = [("pt", "Português"), ("en", "Inglês"), ("es", "Espanhol"), ("fr", "Francês"), ("it", "Italiano"), ("de", "Alemão"), ("ja", "Japonês"), ("ko", "Coreano")]
def _sel(i, padrao):
    return f'<select id="{i}" aria-label="Idioma">' + "".join(f'<option value="{c}"{" selected" if c == padrao else ""}>{n}</option>' for c, n in _OPC) + "</select>"

escreve("/tradutor/", head("Tradutor rápido grátis: português, inglês, espanhol — IA Grátis BR",
  "Traduza textos grátis entre português, inglês, espanhol e mais 5 idiomas. Ouça a pronúncia e peça uma tradução natural feita por IA.", "/tradutor/") + f"""<main class="wrap">
<div class="migalha"><a href="/">Início</a> › <a href="/ferramentas/">Ferramentas</a> › Tradutor</div>
<h1>🌎 Tradutor rápido</h1>
<p class="sub">Escreva ou cole o texto, escolha os idiomas e traduza com um toque.</p>
<div class="tool">
<div class="troca">{_sel('de','pt')}<button type="button" id="inv" aria-label="Inverter idiomas">⇄</button>{_sel('pa','en')}</div>
<label class="fld"><span>Texto</span><textarea id="tx" rows="5" placeholder="Ex: Onde fica o ponto de ônibus?"></textarea></label>
<div style="font-size:12.5px;color:#8a8aa3" id="cont">0 caracteres</div>
<div class="erro" id="erro">Escreva um texto para traduzir.</div>
<div class="acoes"><button type="button" class="pri" id="goo">🌐 Traduzir no Google</button><button type="button" id="gpt">🤖 Tradução natural com IA</button><button type="button" id="ouv">🔊 Ouvir</button><button type="button" id="lim">Limpar</button></div>
</div>
{AD.format('tradutor')}
<div class="texto">
<h2>Qual opção usar?</h2>
<ul><li><b>Google Tradutor:</b> rápido, ótimo para palavras e frases curtas, e tem áudio no idioma de destino.</li><li><b>Tradução natural com IA:</b> o {ia_link('chatgpt')} traduz como um nativo falaria e ainda explica as palavras difíceis. Ideal para mensagens, legendas e e-mails.</li><li><b>Ouvir:</b> lê o texto original em voz alta, para você treinar a pronúncia.</li></ul>
<div class="dica">💡 Quer aprender e não só traduzir? Faça o <a href="/ingles/" style="color:#a78bfa">Inglês todo dia</a>: 5 frases por dia com áudio e quiz.</div>
<h2>Outras IAs para traduzir</h2>
<p>O {ia_link('deepl')} é conhecido pelas traduções naturais, e o {ia_link('gemini')} traduz até o texto de fotos e prints.</p>
</div>
</main>
<script>{TRAD_JS}</script>""" + rodape())

# ---------------- Hub de ferramentas ----------------
FERRAMENTAS = [
 ("/ingles/", "🇺🇸", "Inglês todo dia", "5 frases por dia com áudio, quiz e sequência 🔥."),
 ("/digitacao/", "⌨️", "Curso de digitação", "8 lições e teste de velocidade com recorde."),
 ("/tradutor/", "🌎", "Tradutor rápido", "Português, inglês, espanhol e mais 5 idiomas."),
 ("/prompts/", "✨", "Gerador de prompts", "Monte o pedido perfeito para qualquer IA."),
 ("/calculadoras/", "🧮", "Calculadoras", "Porcentagem, regra de três, média e dias entre datas."),
 ("/guias/", "📖", "Guias passo a passo", "Currículo, estudos, imagens e redes sociais."),
 ("/#todas", "🤖", f"{len(IAS)} IAs grátis", "Todas organizadas por categoria."),
]
FERR_HTML = "".join(f'<a href="{u}"><div class="e">{em}</div><b>{e(t)}</b><p>{e(dsc)}</p></a>' for u, em, t, dsc in FERRAMENTAS)

escreve("/ferramentas/", head("Ferramentas grátis: inglês, digitação, tradutor e prompts — IA Grátis BR",
  "Ferramentas grátis para usar todo dia: inglês com áudio, curso de digitação, tradutor rápido, gerador de prompts e guias de IA.", "/ferramentas/") + f"""<main class="wrap">
<div class="migalha"><a href="/">Início</a> › Ferramentas</div>
<h1>🧰 Ferramentas grátis</h1>
<p class="sub">Tudo de graça, sem cadastro, direto no navegador ou no app.</p>
<div class="ferr">{FERR_HTML}</div>
{AD.format('ferramentas')}
<div class="instbox"><img class="ico" src="/icone-192.png" alt=""><div><b>Tenha tudo na tela inicial</b><p>Instale o app grátis e abra as ferramentas com um toque.</p><button class="inst" type="button" data-inst>📲 Instalar agora</button></div></div>
{APOIO_BOX}
</main>""" + rodape())

EXTRA_URLS += ["/ferramentas/", "/ingles/", "/digitacao/", "/tradutor/"]

# ---------------- Apoie o site (Pix) ----------------
PIX_CHAVE = "0fe91abc-4d81-4b59-aa7d-7e7d068bfd4f"
PIX_COPIA = "00020126580014br.gov.bcb.pix01360fe91abc-4d81-4b59-aa7d-7e7d068bfd4f5204000053039865802BR5912IA GRATIS BR6009ITAITINGA62070503***63043D60"
EXTRA_CSS += r"""
.apoio{text-align:center}.apoio .qr{width:230px;max-width:80%;border-radius:16px;background:#fff;padding:10px;margin:14px auto;display:block}
.apoio .cod{font-family:ui-monospace,Menlo,Consolas,monospace;font-size:12.5px;word-break:break-all;background:#0e0e1a;border:1px solid #2a2a44;border-radius:12px;padding:10px;text-align:left;color:#d6d6ea}
.apoio .acoes{justify-content:center}.apbox{margin-top:22px;padding:16px;border-radius:18px;background:linear-gradient(135deg,#2a1036,#14142a);border:1px solid #4c1d95}.apbox b{font-size:16px}.apbox p{font-size:13.5px;color:#cfcfe3;margin:4px 0 10px}
"""

APOIE_JS = r"""
(function(){var d=document;function cp(t,b){var ok=function(){var o=b.textContent;b.textContent='✅ Copiado!';setTimeout(function(){b.textContent=o},1800)};
if(navigator.clipboard&&navigator.clipboard.writeText)navigator.clipboard.writeText(t).then(ok,function(){fb(t);ok()});else{fb(t);ok()}}
function fb(t){var a=d.createElement('textarea');a.value=t;d.body.appendChild(a);a.select();try{d.execCommand('copy')}catch(x){}a.remove()}
d.getElementById('cpCod').onclick=function(){cp(d.getElementById('cod').textContent,this);if(window.gtag)gtag('event','apoio_pix',{tipo:'copia_e_cola'})};
d.getElementById('cpCh').onclick=function(){cp(d.getElementById('ch').textContent,this);if(window.gtag)gtag('event','apoio_pix',{tipo:'chave'})};})();
"""

if APOIO_ATIVO: escreve("/apoie/", head("Apoie o IA Grátis BR com Pix", "O IA Grátis BR é gratuito. Se o site te ajudou, apoie com qualquer valor pelo Pix.", "/apoie/") + f"""<main class="wrap">
<div class="migalha"><a href="/">Início</a> › Apoie o site</div>
<div class="tool apoio">
<h1 style="font-size:26px">💜 Apoie o IA Grátis BR</h1>
<p class="sub" style="margin:8px auto 0">O site e todas as ferramentas são 100% gratuitos. Se ele te ajudou, apoie com <b>qualquer valor</b> pelo Pix. Cada real ajuda a manter o site no ar e com novidades toda semana.</p>
<img class="qr" src="/pix-qr.svg" alt="QR Code Pix para apoiar o IA Grátis BR" width="230" height="230">
<p style="font-size:14px;color:#b9b9cf">No computador: abra o app do banco, escolha <b>Pix → Ler QR Code</b> e aponte para a tela.</p>
<h2 style="font-size:17px;margin-top:16px">No celular: Pix copia e cola</h2>
<div class="cod" id="cod">{PIX_COPIA}</div>
<div class="acoes"><button type="button" class="pri" id="cpCod">📋 Copiar código Pix</button></div>
<p style="font-size:14px;color:#b9b9cf;margin-top:10px">Depois abra o app do banco, escolha <b>Pix copia e cola</b>, cole o código e digite o valor que quiser.</p>
<h2 style="font-size:17px;margin-top:16px">Ou use a chave aleatória</h2>
<div class="cod" id="ch" style="text-align:center">{PIX_CHAVE}</div>
<div class="acoes"><button type="button" id="cpCh">📋 Copiar chave</button></div>
</div>
<div class="texto"><p style="font-size:13.5px;color:#8a8aa3;margin-top:14px">O apoio é voluntário e não dá acesso a nada extra: o site continua igual e grátis para todo mundo. Obrigado de coração! 💜</p></div>
</main>
<script>{APOIE_JS}</script>""" + rodape())

EXTRA_URLS += ["/apoie/"] if APOIO_ATIVO else []

# ---------------- visual de computador (só telas largas; celular não muda) ----------------
EXTRA_CSS += r"""
.lado,.hero .robo,.stats .pc,.hcta,.pcstats,.hbusca{display:none}
@media(min-width:1100px){
body{padding-left:250px}
.lado{display:flex;flex-direction:column;position:fixed;left:0;top:0;bottom:0;width:250px;padding:18px 16px;background:#0d0d19;border-right:1px solid #1d1d30;z-index:20;overflow-y:auto}
.llogo{display:flex;gap:10px;align-items:center;margin:2px 6px 22px}.llogo img{border-radius:12px}.llogo b{display:block;font-size:18px;color:#fff;letter-spacing:-.3px}.llogo i{font-style:normal;background:linear-gradient(90deg,#22d3ee,#a78bfa);-webkit-background-clip:text;color:transparent}.llogo small{display:block;font-size:11px;color:#8a8aa3}
.lado nav{display:flex;flex-direction:column;gap:4px}.lado nav a{display:block;padding:11px 14px;border-radius:12px;color:#c9c9dc;font-weight:600;font-size:15px}.lado nav a:hover{background:#17172a;color:#fff}.lado nav a.on{background:linear-gradient(90deg,#6d28d9,#7c3aed);color:#fff}
.lbox{margin-top:auto;padding:16px;border-radius:16px;background:#141426;border:1px solid #26264a;text-align:center}.lbox b{display:block;margin:4px 0}.lbox p{font-size:13px;color:#a9a9c2;margin-bottom:10px}.lbox .inst{width:100%}
.top .logo,.top nav.menu a{display:none}.top .wrap{justify-content:flex-start;gap:18px}.top nav.menu{order:2;margin-left:auto}
.hbusca{display:flex;align-items:center;gap:10px;flex:1;max-width:900px;height:42px;padding:0 16px;border-radius:999px;background:#141426;border:1px solid #26264a;color:#8a8aa3}.hbusca input{flex:1;background:none;border:0;outline:0;color:#fff;font:inherit;font-size:14.5px}
.wrap{max-width:none;padding:0 32px}
main.home{display:flex;flex-direction:column}
.hero{order:1;display:grid;grid-template-columns:130px 1fr auto;column-gap:24px;align-items:center;margin-top:20px;padding:22px 30px;border-radius:22px;background:linear-gradient(100deg,#312e81,#5b21b6 45%,#7c3aed);border:1px solid #6d28d9;overflow:hidden}
.hero>*{grid-column:2}.hero .robo{display:block;grid-column:1;grid-row:1/span 3;width:120px;height:120px;border-radius:28px;box-shadow:0 14px 34px rgba(0,0,0,.35)}
.hero .pill{justify-self:start}.hero h1{font-size:34px;margin:8px 0 4px}.hero .sub{color:#e0d7ff;margin:0}
.hero .busca,.hero .legenda,.hero .stats{display:none}
.hcta{display:inline-block;grid-column:3;grid-row:1/span 3;padding:13px 22px;border-radius:999px;background:linear-gradient(90deg,#8b5cf6,#a855f7);color:#fff;font-weight:800;white-space:nowrap;box-shadow:0 8px 24px rgba(124,58,237,.45)}
.pcstats{order:2;display:grid;grid-template-columns:repeat(4,1fr);gap:16px;margin-top:18px}
.pcstats div{display:grid;grid-template-columns:auto 1fr;column-gap:14px;align-items:center;padding:16px 20px;border-radius:18px;background:#121221;border:1px solid #23233a;color:#a9a9c2;font-size:13px}.pcstats span{grid-row:1/span 2;font-size:30px}.pcstats b{display:block;color:#fff;font-size:19px}
.b-pop{order:3}.b-ferr{order:4}.b-cat{order:5}.b-esc{order:6}.b-todas{order:7}.b-nov{order:8}.b-dest{order:9}
.sec{display:flex;justify-content:space-between;align-items:center}.sec a{color:#a78bfa;font-weight:700;font-size:14px}
.b-pop .lista{grid-template-columns:repeat(5,1fr)}
.b-pop .card{padding:12px}.b-pop .card .tags,.b-pop .card .go{display:none}.b-pop .card p{display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;font-size:12.5px}
.grade{grid-template-columns:repeat(5,1fr)!important}
.mini{display:grid;grid-template-columns:auto 1fr auto;column-gap:12px;align-items:center;padding:12px 14px}.mini .e{grid-row:1/span 2;font-size:24px;width:44px;height:44px;display:grid;place-items:center;border-radius:12px;background:#1c1c33}.mini b{margin:0}.mini::after{content:"›";grid-column:3;grid-row:1/span 2;color:#8a8aa3;font-size:22px}
.b-todas .lista{grid-template-columns:repeat(3,1fr)}.b-todas .t.c{display:none}
.ferr{grid-template-columns:repeat(3,1fr)!important}
.nov{display:grid;grid-template-columns:repeat(3,1fr);gap:12px}.nov .ni{margin:0}
.lista{grid-template-columns:repeat(3,1fr)}
}
@media(min-width:1500px){.b-todas .lista{grid-template-columns:repeat(4,1fr)}.lista{grid-template-columns:repeat(4,1fr)}.b-pop .lista{grid-template-columns:repeat(5,1fr)}}
"""
