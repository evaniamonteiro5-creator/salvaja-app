# -*- coding: utf-8 -*-
# Ferramentas e guias do IA Grátis BR. Roda dentro do gerar.py (usa head, rodape, escreve, e, AD, IAS).

EXTRA_CSS = r"""
.top .logo,nav.menu a,nav.menu button{white-space:nowrap}@media(max-width:640px){nav.menu{gap:10px;font-size:13px}nav.menu .inst{padding:8px 10px;font-size:13px}}@media(max-width:430px){nav.menu .tx{display:none}}@media(max-width:370px){.top .logo{font-size:17px}}
.tool{margin-top:16px;padding:16px;border-radius:18px;background:#121221;border:1px solid #23233a}
.tabs{display:flex;flex-wrap:wrap;gap:8px;margin:14px 0 4px}.tabs button{font:inherit;font-size:14px;padding:9px 13px;border-radius:999px;border:1px solid #2a2a44;background:#16162a;color:#d6d6ea;cursor:pointer}.tabs button.on{background:linear-gradient(90deg,#0891b2,#7c3aed);border-color:transparent;color:#fff;font-weight:800}
.fld{display:block;margin:12px 0}.fld span{display:block;font-size:13.5px;color:#b9b9cf;margin-bottom:5px;font-weight:700}
.fld input,.fld select,.fld textarea{width:100%;font:inherit;font-size:15.5px;padding:11px 12px;border-radius:12px;border:1px solid #2a2a44;background:#0e0e1a;color:#fff}
.saida{white-space:pre-wrap;font-size:15px;line-height:1.55;background:#0b1f26;border:1px solid #1f4b58;border-radius:14px;padding:14px;margin-top:6px;min-height:80px;color:#e6f6fb}
.acoes{display:flex;flex-wrap:wrap;gap:8px;margin-top:10px}.acoes a,.acoes button{font:inherit;font-size:14px;font-weight:800;padding:11px 14px;border-radius:12px;border:0;cursor:pointer;background:#1d1d33;color:#fff}.acoes .pri{background:linear-gradient(90deg,#0891b2,#7c3aed)}
.erro{color:#fb7185;font-size:13.5px;margin-top:6px;display:none}
.pronto{padding:14px;border-radius:14px;background:#121221;border:1px solid #23233a;margin:10px 0}.pronto b{display:block;margin-bottom:6px}.pronto p{font-size:14.5px;color:#cfcfe3;white-space:pre-wrap}.pronto button{margin-top:8px;font:inherit;font-size:13.5px;font-weight:800;padding:8px 12px;border-radius:10px;border:0;background:#1d1d33;color:#fff;cursor:pointer}
.ferr{display:grid;grid-template-columns:1fr 1fr;gap:10px;margin-top:12px}.ferr a{display:block;padding:14px;border-radius:16px;background:#121221;border:1px solid #23233a}.ferr .e{font-size:26px}.ferr b{display:block;margin-top:4px}.ferr p{font-size:13px;color:#b9b9cf;margin-top:2px}
.texto .dica{padding:12px 14px;border-radius:14px;background:#0b1f26;border:1px solid #1f4b58;margin:14px 0}
.texto .cp{white-space:pre-wrap;background:#121221;border:1px solid #23233a;border-radius:12px;padding:12px;font-size:14.5px;margin:8px 0}
"""

def ia_link(slug):
    i = next((x for x in IAS if x["slug"] == slug), None)
    return f'<a href="/ia/{slug}/" style="color:#a78bfa">{e(i["nome"])}</a>' if i else slug

# ---------------- Gerador de prompts ----------------
PRONTOS = [
    ("📚 Estudos", "Explicar matéria difícil", "Explique [assunto] como se eu tivesse 14 anos, com um exemplo do dia a dia e 3 perguntas no final para eu testar se entendi."),
    ("📚 Estudos", "Resumo para prova", "Faça um resumo de [assunto] em tópicos curtos, destacando o que mais cai em prova. No final, liste 5 palavras-chave para eu decorar."),
    ("📚 Estudos", "Simulado com gabarito", "Crie 10 questões de múltipla escolha sobre [assunto], nível [ENEM / concurso / escola], com gabarito comentado no final."),
    ("📚 Estudos", "Corrigir redação", "Corrija a redação abaixo como um corretor do ENEM. Dê nota de 0 a 1000 por competência, aponte os erros e mostre como melhorar cada parágrafo:\n[cole sua redação]"),
    ("💼 Trabalho", "Currículo do zero", "Monte um currículo para a vaga de [cargo] em [cidade]. Minhas experiências: [conte o que você já fez]. Use linguagem profissional, destaque resultados e deixe em no máximo 1 página."),
    ("💼 Trabalho", "Mensagem para recrutador", "Escreva uma mensagem curta e educada para enviar no WhatsApp a um recrutador, me candidatando para a vaga de [cargo]. Quero parecer confiante, sem exagerar."),
    ("💼 Trabalho", "Treinar entrevista", "Faça o papel de entrevistador para a vaga de [cargo]. Me faça uma pergunta por vez, espere minha resposta e depois me dê uma nota e uma dica para melhorar."),
    ("📱 Redes sociais", "Legenda para Instagram", "Escreva 3 opções de legenda curta e [engraçada / inspiradora] para um post sobre [assunto], com emojis e 5 hashtags em português."),
    ("📱 Redes sociais", "Roteiro de vídeo curto", "Crie um roteiro de vídeo de 30 segundos para TikTok/Reels sobre [assunto]: gancho forte nos 3 primeiros segundos, 3 dicas rápidas e uma chamada para seguir no final."),
    ("📱 Redes sociais", "30 ideias de posts", "Me dê 30 ideias de posts para um perfil sobre [tema], divididas em: dicas, curiosidades, bastidores e posts para gerar comentários."),
    ("🛒 Vendas", "Anúncio para vender", "Escreva um anúncio para vender [produto] no WhatsApp e na OLX. Destaque os benefícios, o preço [valor] e termine com uma chamada para chamar no privado."),
    ("🛒 Vendas", "Responder cliente chato", "Me ajude a responder com educação e firmeza este cliente: [cole a mensagem]. Quero resolver o problema sem perder a venda."),
    ("✍️ Textos", "Mensagem de aniversário", "Escreva uma mensagem de aniversário [emocionante / engraçada] para [pessoa e relação com você], citando [uma lembrança ou característica dela]."),
    ("✍️ Textos", "E-mail formal", "Escreva um e-mail formal para [destinatário] pedindo [o que você precisa]. Seja educado, direto e com no máximo 6 linhas."),
    ("🎨 Imagem", "Foto realista", "Foto realista de [cena], luz natural de fim de tarde, cores vivas, alta qualidade, enquadramento vertical."),
    ("🎨 Imagem", "Desenho fofo", "Ilustração 3D fofa de [personagem ou objeto], cores pastel, fundo simples, estilo de animação infantil, alta definição."),
    ("🏠 Dia a dia", "Cardápio da semana", "Monte um cardápio barato de almoço e jantar para 7 dias, para [número] pessoas, usando ingredientes fáceis de achar no Brasil, com lista de compras no final."),
    ("🏠 Dia a dia", "Organizar as contas", "Me ajude a organizar meu dinheiro: ganho [valor] por mês e gasto com [liste os gastos]. Mostre onde posso economizar e um plano simples para guardar dinheiro."),
]

PROMPT_JS = r"""
(function(){
var d=document,T={
imagem:{n:'🎨 Imagem',f:[
 ['o','O que você quer na imagem?','text','Ex: uma mulher sorrindo com fones de ouvido, num quarto gamer'],
 ['uso','Para onde é a imagem?','sel',['Livre (eu escolho o formato)','Foto de perfil (Instagram, WhatsApp, TikTok)','Post do Instagram / Facebook','Story, Reels, TikTok ou Shorts','Capa (thumbnail) do YouTube','Capa do Facebook / banner','Papel de parede do celular','Papel de parede do computador','Logotipo','Figurinha (sticker)']],
 ['fm','Formato (tamanho)','sel',['Automático (pelo uso)','1:1 quadrado','4:5 vertical (post)','9:16 vertical (tela cheia)','16:9 horizontal (YouTube / PC)','3:2 horizontal (foto)','21:9 cinema (bem largo)']],
 ['e','Estilo','sel',['Foto ultrarrealista','Retrato profissional de estúdio','3D estilo animação (tipo filme infantil)','3D realista (render de alta qualidade)','2D desenho animado (cartoon)','Anime / mangá','Ilustração digital colorida','Caricatura divertida','Aquarela','Pintura a óleo','Desenho a lápis','Pixel art (estilo videogame antigo)','Cyberpunk neon futurista','Fantasia épica','Minimalista (flat, poucas cores)','Vetorial (para logotipo)']],
 ['c','Enquadramento / câmera','sel',['Automático','Close no rosto','Meio corpo','Corpo inteiro','Plano aberto (paisagem)','Vista de cima','De baixo para cima (heroico)','Macro (bem de perto, detalhes)']],
 ['l','Iluminação','sel',['Luz natural suave','Hora dourada (pôr do sol)','Estúdio profissional','Neon colorido','Cinematográfica e dramática','Noite com luar','Contraluz (silhueta brilhante)']],
 ['cor','Cores','sel',['Cores vivas e alegres','Tons pastel','Tons quentes (laranja, vermelho, dourado)','Tons frios (azul, verde, roxo)','Roxo e azul neon','Preto e branco','Cores naturais']],
 ['hum','Clima da imagem','sel',['Alegre','Divertido','Aconchegante','Épico','Misterioso','Romântico','Elegante','Assustador']],
 ['tx','Texto escrito na imagem (opcional)','text','Ex: PROMOÇÃO DE NATAL — deixe vazio se não quiser texto'],
 ['x','Mais detalhes (opcional)','area','Ex: roupa azul, cabelo cacheado, gato no colo, fundo com plantas'],
 ['ev','O que evitar (opcional)','text','Ex: pessoas no fundo, cores escuras'],
 ['idi','Idioma do prompt','sel',['Português','Inglês (melhor para Midjourney, Leonardo e SeaArt)']]],
 g:function(v){
  var U={'Foto de perfil (Instagram, WhatsApp, TikTok)':['1:1','assunto centralizado ocupando o meio da imagem, fundo simples e limpo, funciona bem recortado em círculo','subject centered in the middle, simple clean background, works well cropped as a circle'],
   'Post do Instagram / Facebook':['4:5','composição chamativa que prende a atenção no feed','eye-catching composition that stops the scroll'],
   'Story, Reels, TikTok ou Shorts':['9:16','assunto principal no centro, sem nada importante nas bordas de cima e de baixo (onde ficam os botões do app)','main subject in the center, nothing important near the top and bottom edges'],
   'Capa (thumbnail) do YouTube':['16:9','alto contraste, cores fortes, expressão marcante, deixe um lado com espaço livre para colocar o título','high contrast, bold colors, strong expression, leave empty space on one side for a title'],
   'Capa do Facebook / banner':['16:9','composição larga com o assunto principal no centro e espaço nas laterais','wide composition, main subject centered, breathing room on the sides'],
   'Papel de parede do celular':['9:16','visual bonito e limpo, sem poluição na área dos ícones','beautiful clean look, uncluttered where the app icons go'],
   'Papel de parede do computador':['16:9','paisagem ampla e detalhada, bonita em tela grande','wide detailed scene that looks great on a big screen'],
   'Logotipo':['1:1','logotipo simples, memorável e legível em tamanho pequeno, poucas cores, fundo branco liso, sem efeitos complicados','simple memorable logo, readable at small size, few colors, plain white background, no complex effects'],
   'Figurinha (sticker)':['1:1','estilo figurinha com contorno branco grosso, fundo liso, expressão exagerada e divertida','sticker style with thick white outline, plain background, exaggerated fun expression']};
  var u=U[v.uso]||null, en=v.idi.indexOf('Inglês')===0;
  var ar=v.fm.indexOf('Automático')===0?(u?u[0]:'1:1'):v.fm.split(' ')[0];
  var EST={'Foto ultrarrealista':'ultra-realistic photograph','Retrato profissional de estúdio':'professional studio portrait photo','3D estilo animação (tipo filme infantil)':'3D animated movie style, cute stylized characters','3D realista (render de alta qualidade)':'high-end photorealistic 3D render','2D desenho animado (cartoon)':'2D cartoon illustration','Anime / mangá':'anime style illustration','Ilustração digital colorida':'colorful digital illustration','Caricatura divertida':'fun caricature','Aquarela':'watercolor painting','Pintura a óleo':'oil painting','Desenho a lápis':'pencil sketch','Pixel art (estilo videogame antigo)':'pixel art, retro video game style','Cyberpunk neon futurista':'futuristic cyberpunk neon style','Fantasia épica':'epic fantasy art','Minimalista (flat, poucas cores)':'minimalist flat design','Vetorial (para logotipo)':'clean vector graphic'};
  if(!en){
   var p='Crie uma imagem no estilo '+v.e.toLowerCase()+' de: '+v.o+'.\n\n';
   p+='🎯 Uso e formato: '+(u?v.uso.replace(/ \(.*?\)/,'').toLowerCase()+', ':'')+'proporção '+ar+'.'+(u?' '+u[1].charAt(0).toUpperCase()+u[1].slice(1)+'.':'')+'\n';
   if(v.c.indexOf('Automático')!==0)p+='📸 Enquadramento: '+v.c.toLowerCase()+'.\n';
   p+='💡 Iluminação: '+v.l.toLowerCase()+'.\n🎨 Cores: '+v.cor.toLowerCase()+'. Clima '+v.hum.toLowerCase()+'.\n';
   p+='🧩 Composição: ponto de foco claro, equilíbrio visual, profundidade e fundo que combina com o tema.\n';
   if(v.x)p+='➕ Detalhes: '+v.x+'.\n';
   p+=v.tx?'🔤 Texto na imagem: escreva exatamente "'+v.tx+'", com letras grandes, nítidas e fáceis de ler, sem erros de ortografia.\n':'🔤 Sem nenhum texto, letra, logotipo ou marca d\'água na imagem.\n';
   p+='✨ Qualidade: altíssima resolução, nitidez, texturas ricas, acabamento profissional.\n';
   p+='🚫 Evite: rostos e mãos deformados, dedos a mais, partes borradas, distorções'+(v.ev?', '+v.ev:'')+'.';
   if(ar!=='1:1')p+='\n\n(No Midjourney, acrescente no final: --ar '+ar+')';
   return p}
  var L={'Luz natural suave':'soft natural light','Hora dourada (pôr do sol)':'golden hour sunset light','Estúdio profissional':'professional studio lighting','Neon colorido':'colorful neon lighting','Cinematográfica e dramática':'dramatic cinematic lighting','Noite com luar':'moonlit night','Contraluz (silhueta brilhante)':'backlit, glowing rim light'};
  var C={'Close no rosto':'close-up of the face','Meio corpo':'medium shot, waist up','Corpo inteiro':'full body shot','Plano aberto (paisagem)':'wide shot','Vista de cima':'top-down view','De baixo para cima (heroico)':'low angle heroic shot','Macro (bem de perto, detalhes)':'macro shot, extreme detail'};
  var K={'Cores vivas e alegres':'vibrant cheerful colors','Tons pastel':'soft pastel palette','Tons quentes (laranja, vermelho, dourado)':'warm tones','Tons frios (azul, verde, roxo)':'cool tones','Roxo e azul neon':'purple and blue neon palette','Preto e branco':'black and white','Cores naturais':'natural colors'};
  var H={'Alegre':'joyful','Divertido':'playful','Aconchegante':'cozy','Épico':'epic','Misterioso':'mysterious','Romântico':'romantic','Elegante':'elegant','Assustador':'eerie'};
  var q=EST[v.e]+' of: '+v.o+' (description in Portuguese).\n';
  if(u)q+='Purpose: '+u[2]+'.\n';
  if(C[v.c])q+='Framing: '+C[v.c]+'.\n';
  q+='Lighting: '+L[v.l]+'. Colors: '+K[v.cor]+'. Mood: '+H[v.hum]+'.\nClear focal point, balanced composition, depth, background that fits the theme.\n';
  if(v.x)q+='Details: '+v.x+'.\n';
  q+=v.tx?'Text in the image: exactly "'+v.tx+'", big, sharp and easy to read, correct spelling.\n':'No text, letters, logos or watermark.\n';
  q+='Ultra high resolution, sharp focus, rich textures, professional finish.\nAvoid: deformed faces or hands, extra fingers, blur, distortion'+(v.ev?', '+v.ev:'')+'.\n--ar '+ar;
  return q}},

redes:{n:'📱 Redes sociais',f:[['t','O que você precisa?','sel',['3 opções de legenda para Instagram','roteiro de vídeo curto de 30 segundos','bio para o perfil','10 ideias de posts','resposta para um comentário']],['a','Assunto','text','Ex: minha loja de bolos caseiros'],['p','Público','text','Ex: mães de Fortaleza'],['tm','Tom','sel',['engraçado','profissional','inspirador','informal e próximo','vendedor']]],
 g:function(v){return 'Atue como especialista em redes sociais no Brasil. Crie '+v.t+' sobre: '+v.a+'. '+(v.p?'Público: '+v.p+'. ':'')+'Tom '+v.tm+', linguagem simples, com emojis na medida certa. '+(v.t.indexOf('roteiro')>-1?'Comece com um gancho forte nos 3 primeiros segundos e termine com uma chamada para seguir o perfil.':'Inclua 5 hashtags em português quando fizer sentido.')}},
estudos:{n:'📚 Estudos',f:[['m','Matéria ou assunto','text','Ex: revolução francesa, frações, fotossíntese'],['nv','Nível','sel',['ensino fundamental','ensino médio / ENEM','faculdade','concurso público']],['q','O que você quer?','sel',['explicação simples com exemplo','resumo em tópicos para prova','10 questões com gabarito comentado','plano de estudos de 7 dias','mapa mental em texto','corrigir minha redação']],['tx','Seu texto (só se for corrigir redação)','area','Cole aqui sua redação']],
 g:function(v){if(v.q.indexOf('redação')>-1)return 'Corrija a redação abaixo como um corretor de '+v.nv+'. Dê uma nota, aponte os erros de português e de argumentação e reescreva os trechos fracos.\nTema: '+v.m+'\n\n'+(v.tx||'[cole sua redação aqui]');return 'Você é um professor paciente de '+v.nv+'. Sobre o assunto "'+v.m+'", faça: '+v.q+'. Use português simples, frases curtas e exemplos do dia a dia no Brasil. No final, pergunte se ficou alguma dúvida.'}},
trabalho:{n:'💼 Trabalho',f:[['t','O que você precisa?','sel',['um currículo completo','uma carta de apresentação','uma mensagem curta para o recrutador no WhatsApp','um treino de entrevista (uma pergunta por vez)','uma resposta para pedido de aumento']],['c','Cargo ou vaga','text','Ex: auxiliar administrativo'],['ex','Suas experiências e cursos','area','Ex: 2 anos como atendente, curso de informática, sei Excel']],
 g:function(v){return 'Atue como especialista em RH no Brasil. Prepare '+v.t+' para a vaga de '+v.c+'. Minhas experiências: '+(v.ex||'[conte suas experiências]')+'. Use linguagem profissional e simples, destaque resultados e pontos fortes, sem inventar informações que eu não dei.'}},
textos:{n:'✍️ Textos',f:[['t','Tipo de texto','sel',['mensagem de aniversário','pedido de desculpas','e-mail formal','texto para vender um produto','reclamação formal para empresa','mensagem de bom dia criativa']],['pa','Para quem?','text','Ex: minha mãe, meu chefe, cliente'],['de','Detalhes importantes','area','Ex: ela faz 60 anos e adora plantas'],['tm','Tom','sel',['carinhoso','engraçado','formal','direto ao ponto']],['tam','Tamanho','sel',['curto (até 5 linhas)','médio','longo']]],
 g:function(v){return 'Escreva '+v.t+' para '+(v.pa||'[pessoa]')+'. Detalhes: '+(v.de||'[detalhes]')+'. Tom '+v.tm+', tamanho '+v.tam+', em português do Brasil natural, sem parecer escrito por robô. Dê 2 opções diferentes.'}},
video:{n:'🎬 Vídeo',f:[
 ['a','Tema ou cena','text','Ex: um gato astronauta flutuando dentro de uma nave'],
 ['t','O que você precisa?','sel',['Cena para gerar vídeo com IA (Kling, Dreamina, Flow, PixVerse)','Roteiro completo para YouTube','Roteiro de vídeo curto (Reels, TikTok, Shorts)','10 ideias de vídeos virais sobre o tema']],
 ['e','Estilo visual','sel',['Realista cinematográfico','Animação 3D fofa','Anime','Desenho 2D','Documentário','Vlog gravado no celular','Stop motion','Retrô anos 80']],
 ['fm','Formato','sel',['9:16 vertical (Reels, TikTok, Shorts)','16:9 horizontal (YouTube)','1:1 quadrado']],
 ['du','Duração','sel',['5 segundos','10 segundos','15 segundos','30 segundos','1 minuto','5 a 8 minutos']],
 ['cam','Movimento da câmera','sel',['Aproximação lenta (zoom in)','Afastando devagar (zoom out)','Câmera acompanhando o personagem','Girando em volta (órbita)','Voo de drone por cima','Câmera na mão (mais real)','Câmera parada']],
 ['l','Luz e clima','sel',['Luz natural do dia','Pôr do sol dourado','Noite com neon','Dramático e escuro','Alegre e colorido']],
 ['rt','Ritmo','sel',['Calmo','Animado','Muito rápido (cortes rápidos)']],
 ['tm','Tom da narração (para roteiros)','sel',['Animado e empolgante','Engraçado e debochado','Misterioso, com suspense','Calmo e explicativo']],
 ['x','Mais detalhes (opcional)','area','Ex: o gato usa capacete laranja e a Terra aparece pela janela']],
 g:function(v){
  if(v.t.indexOf('Cena')===0){
   var p='Vídeo '+v.e.toLowerCase()+', formato '+v.fm.split(' ')[0]+', duração de '+v.du+'.\n\n';
   p+='🎬 Cena: '+v.a+(v.x?'. '+v.x:'')+'.\n';
   p+='🎥 Câmera: '+v.cam.toLowerCase()+', movimento suave e contínuo, sem cortes bruscos.\n';
   p+='💡 Luz e clima: '+v.l.toLowerCase()+'. Ritmo '+v.rt.toLowerCase()+'.\n';
   p+='🧍 Movimento: ações naturais e realistas, física coerente, personagem com aparência igual do começo ao fim.\n';
   p+='✨ Qualidade: alta definição, imagem nítida, cores ricas, sem tremer.\n';
   p+='🚫 Evite: rostos ou mãos deformados, objetos que somem ou mudam de forma, textos e legendas na tela, marca d\'água.';
   return p}
  if(v.t.indexOf('ideias')>-1)return 'Atue como estrategista de conteúdo viral no Brasil. Me dê 10 ideias de vídeos sobre "'+v.a+'" no formato '+v.fm.split(' (')[0]+', com '+v.du+'. Para cada ideia: um título chamativo, o gancho dos 3 primeiros segundos, o que aparece na tela e por que tende a viralizar. Tom '+v.tm.toLowerCase()+'.'+(v.x?' Detalhes: '+v.x+'.':'');
  var p2='Atue como roteirista profissional de '+(v.t.indexOf('curto')>-1?'vídeos curtos virais (Reels, TikTok e Shorts)':'YouTube')+' no Brasil.\n\n';
  p2+='📌 Tema: '+v.a+(v.x?'. '+v.x:'')+'.\n⏱️ Duração: '+v.du+'. Formato '+v.fm.split(' (')[0]+'. Estilo visual: '+v.e.toLowerCase()+'.\n🎙️ Tom da narração: '+v.tm.toLowerCase()+'. Ritmo '+v.rt.toLowerCase()+'.\n\n';
  p2+='Monte o roteiro assim:\n1. GANCHO (primeiros 3 segundos): uma frase forte que faça a pessoa parar de rolar.\n2. DESENVOLVIMENTO: dividido em cenas numeradas, cada uma com o tempo, o que aparece na tela e o texto falado.\n3. VIRADA ou curiosidade surpreendente no meio, para segurar a atenção.\n4. FINAL com chamada para ação (seguir, comentar ou inscrever).\n\n';
  p2+='Depois do roteiro, sugira: 3 títulos chamativos, a legenda do post e 5 hashtags em português. Linguagem simples e natural do Brasil, frases curtas, sem parecer robô.';
  return p2}}

};
var tabs=d.getElementById('tabs'),form=d.getElementById('campos'),out=d.getElementById('saida'),er=d.getElementById('erro'),cur='imagem';
function el(t,a){var x=d.createElement(t);for(var k in a)x[k]=a[k];return x}
function monta(){form.innerHTML='';T[cur].f.forEach(function(f){var l=el('label',{className:'fld'});l.appendChild(el('span',{textContent:f[1]}));var i;
 if(f[2]==='sel'){i=el('select',{});f[3].forEach(function(o){i.appendChild(el('option',{value:o,textContent:o}))})}else if(f[2]==='area'){i=el('textarea',{rows:3,placeholder:f[3]})}else{i=el('input',{placeholder:f[3]})}
 i.id='f_'+f[0];i.oninput=function(){er.style.display='none'};l.appendChild(i);form.appendChild(l)});out.textContent='Preencha e toque em ✨ Gerar prompt';}
Object.keys(T).forEach(function(k){var b=el('button',{type:'button',textContent:T[k].n});if(k===cur)b.className='on';b.onclick=function(){[].forEach.call(tabs.children,function(x){x.className=''});b.className='on';cur=k;monta()};tabs.appendChild(b)});
d.getElementById('gera').onclick=function(){var v={},f0=T[cur].f[0];T[cur].f.forEach(function(f){v[f[0]]=d.getElementById('f_'+f[0]).value.trim()});
 var p1=T[cur].f.filter(function(f){return f[2]==='text'})[0];if(p1&&!v[p1[0]]){er.style.display='block';d.getElementById('f_'+p1[0]).focus();return}
 out.textContent=T[cur].g(v);try{gtag('event','gerar_prompt',{tipo:cur})}catch(x){}};
function copia(t,b){(navigator.clipboard?navigator.clipboard.writeText(t):Promise.reject()).then(function(){var o=b.textContent;b.textContent='✅ Copiado!';setTimeout(function(){b.textContent=o},1600)}).catch(function(){prompt('Copie o texto:',t)})}
d.getElementById('copia').onclick=function(){copia(out.textContent,this)};
d.getElementById('gpt').onclick=function(e){e.preventDefault();open('https://chatgpt.com/?q='+encodeURIComponent(out.textContent),'_blank')};
d.querySelectorAll('[data-cp]').forEach(function(b){b.onclick=function(){copia(b.parentNode.querySelector('p').textContent,b)}});
monta();
})();
"""

prontos_html = "".join(f'<div class="pronto"><b>{e(g)} · {e(t)}</b><p>{e(p)}</p><button type="button" data-cp>📋 Copiar</button></div>' for g, t, p in PRONTOS)
escreve("/prompts/", head("Gerador de prompts grátis em português — IA Grátis BR",
    "Monte o pedido perfeito para o ChatGPT, Gemini e outras IAs: imagens, estudos, currículo, legendas e vídeos. Grátis e em português.", "/prompts/") + f"""<main class="wrap">
<div class="migalha"><a href="/">Início</a> › Gerador de prompts</div>
<h1>✨ Gerador de prompts</h1>
<p class="sub">O segredo para a IA fazer exatamente o que você quer é pedir do jeito certo. Escolha o que você precisa, preencha e copie o pedido pronto para colar no ChatGPT, Gemini, Copilot ou qualquer IA.</p>
<div class="tool"><div class="tabs" id="tabs"></div><div id="campos"></div>
<p class="erro" id="erro">Preencha o primeiro campo antes de gerar 😉</p>
<button class="btn" type="button" id="gera" style="border:0;cursor:pointer;width:100%;justify-content:center;margin-top:6px;font-family:inherit">✨ Gerar prompt</button>
<div class="fld" style="margin-top:16px"><span>Seu prompt pronto</span><div class="saida" id="saida"></div></div>
<div class="acoes"><button type="button" class="pri" id="copia">📋 Copiar</button><a href="#" id="gpt">Abrir no ChatGPT</a><a href="https://gemini.google.com" target="_blank" rel="noopener">Abrir o Gemini</a></div>
</div>
{AD.format('prompts-1')}
<div class="sec"><h2>📌 Prompts prontos para copiar</h2></div>
<p class="sub">Troque o que está entre [colchetes] pelas suas informações.</p>
{prontos_html}
<div class="texto"><h2>O que é um prompt?</h2><p>Prompt é o pedido que você escreve para a inteligência artificial. Quanto mais claro ele for, melhor a resposta: diga <b>o que</b> você quer, <b>para quem</b> é, o <b>tom</b> e o <b>tamanho</b>. Se a resposta não ficar boa, peça ajustes na mesma conversa, como “deixe mais curto” ou “mais formal”.</p>
<p>Não sabe qual IA usar? Veja os <a href="/categoria/chat/" style="color:#a78bfa">assistentes de IA grátis</a> e as <a href="/categoria/imagem/" style="color:#a78bfa">IAs para criar imagens</a>.</p></div>
{AD.format('prompts-2')}
</main><script>{PROMPT_JS}</script>""" + rodape())

# ---------------- Guias ----------------
GUIAS = [
 ("curriculo-com-ia", "Como fazer currículo com IA grátis (passo a passo)", "Aprenda a criar um currículo profissional de graça usando ChatGPT, Gemini e Canva, direto pelo celular.", "💼", f"""
<p>Fazer um currículo bonito e bem escrito pode levar horas. Com uma inteligência artificial grátis, dá para ter uma versão profissional em <b>menos de 15 minutos</b>, mesmo usando só o celular.</p>
<h2>1. Junte suas informações</h2>
<p>Antes de abrir a IA, anote em um bloco de notas: seu nome, cidade, telefone, e-mail, as empresas onde trabalhou (com o tempo em cada uma), o que você fazia lá, cursos e o que você sabe fazer bem. A IA organiza, mas <b>quem dá as informações é você</b>.</p>
<h2>2. Peça o texto para a IA</h2>
<p>Abra o {ia_link('chatgpt')} ou o {ia_link('gemini')} e cole um pedido como este:</p>
<div class="cp">Monte um currículo para a vaga de [cargo] em [cidade]. Minhas informações: [cole suas anotações]. Use linguagem profissional e simples, destaque resultados e deixe em no máximo 1 página. Não invente nada que eu não disse.</div>
<p>Leia com calma e peça ajustes: “resuma o objetivo em 2 linhas”, “destaque meu atendimento ao cliente”.</p>
<h2>3. Deixe bonito no Canva</h2>
<p>No {ia_link('canva')}, pesquise “currículo”, escolha um modelo simples e cole os textos em cada parte. Baixe em <b>PDF</b> e pronto.</p>
<div class="dica">💡 <b>Dica de ouro:</b> adapte o currículo para cada vaga. Cole o anúncio da vaga na IA e peça: “ajuste meu currículo para esta vaga, sem inventar experiências”.</div>
<h2>4. Treine a entrevista</h2>
<p>Peça para a IA fazer o papel do entrevistador, uma pergunta por vez. Você responde e ela te dá dicas. Use o <a href="/prompts/" style="color:#a78bfa">gerador de prompts</a> na aba Trabalho para montar esse pedido.</p>
<h2>Cuidados</h2>
<ul><li>Revise tudo: a IA pode errar datas e nomes.</li><li>Nunca coloque CPF, RG ou endereço completo no currículo; cidade e bairro bastam.</li><li>Seja verdadeiro: o recrutador percebe exageros na entrevista.</li></ul>"""),
 ("trabalho-escolar-com-ia", "IA para trabalho de escola: como usar do jeito certo", "Use IA grátis para entender a matéria, organizar e revisar trabalhos escolares sem copiar e sem tirar zero.", "📚", f"""
<p>A IA pode ser a melhor amiga do estudante, desde que seja usada para <b>aprender</b>, e não para copiar. Professores já sabem identificar texto feito por robô, e copiar pode dar zero.</p>
<h2>Use a IA como professora particular</h2>
<p>Peça explicações simples: “explique a revolução industrial como se eu tivesse 12 anos, com um exemplo do dia a dia”. Depois, faça perguntas sobre o que não entendeu. Funciona muito bem no {ia_link('chatgpt')}, no {ia_link('gemini')} e no {ia_link('copilot')}.</p>
<h2>Organize o trabalho</h2>
<div class="cp">Vou fazer um trabalho sobre [tema] para o [ano escolar]. Me ajude a montar um roteiro com introdução, 3 tópicos de desenvolvimento e conclusão. Só o roteiro, quero escrever com minhas palavras.</div>
<h2>Pesquise com fontes</h2>
<p>O {ia_link('perplexity')} mostra de onde tirou cada informação, ótimo para colocar nas referências. Para estudar um PDF ou apostila, o {ia_link('notebooklm')} responde perguntas sobre o material que você enviar.</p>
<h2>Revise seu texto</h2>
<p>Depois de escrever, use o {ia_link('languagetool')} para corrigir erros de português, ou peça para a IA: “aponte os erros, mas não reescreva meu texto”.</p>
<div class="dica">💡 <b>Matemática:</b> o {ia_link('photomath')} mostra o passo a passo das contas pela câmera do celular. Use para entender o caminho, não só a resposta.</div>
<h2>O que não fazer</h2>
<ul><li>Não entregue o texto da IA sem mudar: escreva com suas palavras.</li><li>Confira datas e nomes em outra fonte: a IA às vezes inventa.</li><li>Siga as regras da sua escola sobre uso de IA.</li></ul>"""),
 ("criar-imagem-com-ia-gratis", "Como criar imagens com IA grátis pelo celular", "Passo a passo para criar imagens com inteligência artificial grátis em português: as melhores IAs e como escrever o pedido.", "🎨", f"""
<p>Criar uma imagem com IA é só descrever o que você imagina. O resultado depende muito de <b>como você escreve o pedido</b>.</p>
<h2>As melhores IAs grátis para imagens</h2>
<ul><li>{ia_link('microsoft-designer')}: entende português e é bem fácil de usar.</li><li>{ia_link('meta-ai')}: cria imagens direto no WhatsApp e no Instagram.</li><li>{ia_link('chatgpt')} e {ia_link('gemini')}: criam imagens na própria conversa.</li><li>{ia_link('leonardo-ai')} e {ia_link('seaart')}: mais estilos e controle, com créditos grátis.</li></ul>
<h2>A receita do pedido perfeito</h2>
<p>Use esta ordem: <b>o que aparece</b> + <b>estilo</b> + <b>luz</b> + <b>formato</b>.</p>
<div class="cp">Foto realista de um cachorro caramelo de óculos escuros na praia de Iracema, luz de pôr do sol, cores vivas, formato vertical.</div>
<p>Quer ajuda? O <a href="/prompts/" style="color:#a78bfa">gerador de prompts</a> monta o pedido para você na aba Imagem.</p>
<h2>Estilos que fazem sucesso</h2>
<ul><li><b>Foto realista</b>: para posts e anúncios.</li><li><b>3D fofo</b>: personagens e figurinhas.</li><li><b>Aquarela</b> e <b>desenho</b>: convites e lembrancinhas.</li><li><b>Logotipo simples</b>: para pequenos negócios.</li></ul>
<div class="dica">💡 Se a imagem vier com erro (mão estranha, texto torto), peça de novo mudando um detalhe. Evite pedir textos escritos dentro da imagem: coloque o texto depois no {ia_link('canva')}.</div>
<h2>Posso usar as imagens?</h2>
<p>Para uso pessoal e redes sociais, em geral sim, mas cada IA tem suas regras. Não crie imagens de pessoas reais sem autorização nem de personagens famosos de empresas.</p>"""),
 ("legenda-para-instagram-com-ia", "Como fazer legendas e vídeos para Instagram e TikTok com IA", "Use IA grátis para criar legendas, roteiros de Reels e ideias de posts que engajam, em português.", "📱", f"""
<p>Ficar sem ideia do que postar é o maior problema de quem cria conteúdo. A IA resolve isso em segundos, de graça.</p>
<h2>Legendas que geram comentários</h2>
<div class="cp">Escreva 3 opções de legenda curta e engraçada para um vídeo sobre [assunto]. Termine com uma pergunta para o público comentar e coloque 5 hashtags em português.</div>
<h2>Roteiro de Reels e TikTok</h2>
<p>Os 3 primeiros segundos decidem se a pessoa assiste. Peça para a IA começar com um <b>gancho</b>: uma pergunta, um susto ou uma promessa (“pare de pagar por isso!”).</p>
<div class="cp">Crie um roteiro de vídeo de 30 segundos sobre [assunto]: gancho forte nos 3 primeiros segundos, 3 dicas rápidas e chamada para seguir no final. Separe o que aparece na tela e o que eu falo.</div>
<h2>Do roteiro ao vídeo</h2>
<ul><li>Narração com voz: {ia_link('elevenlabs')} ou {ia_link('ttsmaker')}.</li><li>Edição e legendas automáticas: {ia_link('capcut')}.</li><li>Cortes de vídeos longos: {ia_link('opusclip')}.</li><li>Cenas criadas por IA: {ia_link('kling')} e {ia_link('dreamina')}.</li></ul>
<div class="dica">💡 Peça “30 ideias de posts” uma vez por mês e programe sua semana. Constância vale mais do que um vídeo perfeito.</div>
<h2>Cuidado</h2>
<p>Quando usar voz ou imagem realista feita por IA, ative o rótulo de IA no Instagram e no TikTok. É obrigatório e não diminui o alcance.</p>"""),
 ("ia-para-concurso-e-enem", "Como estudar para o ENEM e concursos com IA grátis", "Monte plano de estudos, simulados com gabarito e correção de redação usando inteligência artificial grátis.", "🎯", f"""
<p>Cursinho é caro, mas uma IA grátis pode fazer o papel de professor, corretor e montador de simulados, 24 horas por dia.</p>
<h2>1. Plano de estudos sob medida</h2>
<div class="cp">Monte um plano de estudos de 30 dias para o [ENEM / concurso de cargo X], para quem tem [2] horas por dia. Separe por dias, matérias e revisões.</div>
<h2>2. Simulados com gabarito comentado</h2>
<p>Peça 10 questões por vez, no estilo da prova, e responda antes de ver o gabarito. Depois peça explicação só das que você errou.</p>
<h2>3. Correção de redação</h2>
<p>Cole sua redação no {ia_link('chatgpt')} ou no {ia_link('gemini')} e peça correção pelas 5 competências do ENEM, com nota estimada. Reescreva e mande de novo: é assim que se melhora.</p>
<h2>4. Estude o seu material</h2>
<p>No {ia_link('notebooklm')} você envia apostilas e PDFs, e ele cria resumos, perguntas e até um áudio estilo podcast para ouvir no ônibus.</p>
<div class="dica">💡 Use o <a href="/prompts/" style="color:#a78bfa">gerador de prompts</a> na aba Estudos para montar esses pedidos em segundos.</div>
<h2>Atenção</h2>
<ul><li>A IA pode errar: confira leis e datas no edital e em sites oficiais.</li><li>A nota da redação é uma estimativa, não a nota oficial.</li><li>Constância vence: 1 hora todo dia rende mais que 7 horas no domingo.</li></ul>"""),
]

for slug, tit, desc, emo, corpo in GUIAS:
    outros = "".join(f'<a class="mini" href="/guias/{g[0]}/"><div class="e">{g[3]}</div><b>{e(g[1].split(":")[0].split("(")[0])}</b></a>' for g in GUIAS if g[0] != slug)
    escreve(f"/guias/{slug}/", head(f"{tit} — IA Grátis BR", desc, f"/guias/{slug}/") + f"""<main class="wrap texto">
<div class="migalha"><a href="/">Início</a> › <a href="/guias/">Guias</a> › {e(tit.split(':')[0].split('(')[0])}</div>
<h1>{emo} {e(tit)}</h1>{corpo}
{AD.format('guia')}
<div class="instbox"><img class="ico" src="/icone-192.png" alt=""><div><b>Leve o IA Grátis BR no celular</b><p>Instale o app e tenha os guias e o gerador de prompts sempre à mão.</p><button class="inst" type="button" data-inst>📲 Instalar agora</button></div></div>
<h2>Outros guias</h2><div class="grade">{outros}</div>
</main>""" + rodape())

escreve("/guias/", head("Guias grátis de IA em português — IA Grátis BR", "Guias passo a passo para usar inteligência artificial grátis no estudo, no trabalho e nas redes sociais.", "/guias/") + f"""<main class="wrap">
<div class="migalha"><a href="/">Início</a> › Guias</div>
<h1>📖 Guias passo a passo</h1>
<p class="sub">Aprenda a usar a IA grátis para resolver coisas do dia a dia, explicado em português simples.</p>
<div class="ferr">{''.join(f'<a href="/guias/{g[0]}/"><div class="e">{g[3]}</div><b>{e(g[1])}</b><p>{e(g[2])}</p></a>' for g in GUIAS)}</div>
{AD.format('guias')}
</main>""" + rodape())

EXTRA_URLS = ["/prompts/", "/guias/"] + [f"/guias/{g[0]}/" for g in GUIAS]
