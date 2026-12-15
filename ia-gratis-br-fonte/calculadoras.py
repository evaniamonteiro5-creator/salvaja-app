# -*- coding: utf-8 -*-
# Calculadoras para estudantes. Roda dentro do gerar.py (depois do extras.py e antes do ferramentas.py).
EXTRA_CSS += r"""
.calc .row{display:flex;gap:10px;align-items:flex-end;flex-wrap:wrap}.calc .row .fld{flex:1;min-width:120px}
.calc input,.calc select{width:100%;font:inherit;font-size:17px;padding:12px;border-radius:12px;border:1px solid #2a2a44;background:#0e0e1a;color:#fff}
.calc .eq{font-size:20px;font-weight:800;color:#a78bfa;padding-bottom:12px}
.cres{margin-top:12px;padding:16px;border-radius:14px;background:#0b1f26;border:1px solid #1f4b58}.cres b.big{display:block;font-size:30px;color:#67e8f9;margin:2px 0 6px}.cres p{font-size:14px;color:#cfe9f0;margin:0}
.notas{display:grid;grid-template-columns:1fr 1fr;gap:8px}.notas div{display:flex;gap:6px}.notas input{min-width:0}
"""

CALC_UTIL = r"""
function num(v){v=String(v).trim().replace(/\s/g,'');if(v.indexOf(',')>-1)v=v.replace(/\./g,'').replace(',','.');var n=parseFloat(v);return isNaN(n)?null:n}
function fmt(n,c){if(c===undefined)c=2;var r=Math.round(n*Math.pow(10,c))/Math.pow(10,c);return r.toLocaleString('pt-BR',{maximumFractionDigits:c})}
function mostra(id,big,txt){var r=document.getElementById(id);r.style.display='block';r.innerHTML='<b class="big"></b><p></p>';r.querySelector('b').textContent=big;r.querySelector('p').textContent=txt;try{gtag('event','calcular',{calc:id})}catch(x){}}
function erro(id,txt){var r=document.getElementById(id);r.style.display='block';r.innerHTML='<p style="color:#fca5a5"></p>';r.querySelector('p').textContent=txt}
"""

def pagina_calc(caminho, titulo_seo, desc, h1, sub, tool_html, js, texto_html):
    escreve(caminho, head(titulo_seo, desc, caminho) + f"""<main class="wrap">
<div class="migalha"><a href="/">Início</a> › <a href="/calculadoras/">Calculadoras</a> › {e(h1.split(' ',1)[1])}</div>
<h1>{h1}</h1>
<p class="sub">{sub}</p>
<div class="tool calc">{tool_html}</div>
{AD.format('calc')}
<div class="texto">{texto_html}
<p style="margin-top:14px">🧮 Veja também: <a href="/calculadoras/porcentagem/" style="color:#a78bfa">porcentagem</a> · <a href="/calculadoras/regra-de-tres/" style="color:#a78bfa">regra de três</a> · <a href="/calculadoras/media/" style="color:#a78bfa">média de notas</a> · <a href="/calculadoras/dias-entre-datas/" style="color:#a78bfa">dias entre datas</a></p></div>
</main>
<script>{CALC_UTIL}{js}</script>""" + rodape())

# ---------- Porcentagem ----------
pagina_calc("/calculadoras/porcentagem/",
 "Calculadora de porcentagem online grátis — IA Grátis BR",
 "Calcule porcentagem fácil: quanto é X% de um valor, quantos % um número representa, aumento, desconto e variação percentual, com a conta explicada.",
 "➗ Calculadora de porcentagem", "Escolha o tipo de conta, digite os números e veja o resultado com a explicação.",
 """<label class="fld"><span>Qual conta você quer fazer?</span><select id="tp">
<option value="a">Quanto é X% de um valor?</option><option value="b">Um número é quantos % de outro?</option>
<option value="c">Valor com desconto de X%</option><option value="d">Valor com aumento de X%</option><option value="e">Variação: de um valor para outro subiu/caiu quantos %?</option></select></label>
<div class="row"><label class="fld"><span id="l1">Porcentagem (%)</span><input id="v1" inputmode="decimal" placeholder="Ex: 15"></label><label class="fld"><span id="l2">Valor</span><input id="v2" inputmode="decimal" placeholder="Ex: 200"></label></div>
<div class="acoes"><button type="button" class="pri" id="go">Calcular</button></div><div class="cres" id="res" style="display:none"></div>""",
 r"""
(function(){var d=document,tp=d.getElementById('tp'),L={a:['Porcentagem (%)','Valor'],b:['Número','Total'],c:['Desconto (%)','Preço original'],d:['Aumento (%)','Valor original'],e:['Valor antigo','Valor novo']};
function rot(){d.getElementById('l1').textContent=L[tp.value][0];d.getElementById('l2').textContent=L[tp.value][1]}tp.onchange=rot;rot();
d.getElementById('go').onclick=function(){var a=num(d.getElementById('v1').value),b=num(d.getElementById('v2').value);if(a===null||b===null)return erro('res','Preencha os dois campos com números.');var t=tp.value,r;
if(t==='a'){r=a*b/100;mostra('res',fmt(r),a+'% de '+fmt(b)+' = '+fmt(r)+'. Conta: '+fmt(b)+' × '+a+' ÷ 100.')}
if(t==='b'){if(b===0)return erro('res','O total não pode ser zero.');r=a/b*100;mostra('res',fmt(r)+'%',fmt(a)+' representa '+fmt(r)+'% de '+fmt(b)+'. Conta: '+fmt(a)+' ÷ '+fmt(b)+' × 100.')}
if(t==='c'){r=b*(1-a/100);mostra('res',fmt(r),'Com '+a+'% de desconto, '+fmt(b)+' fica '+fmt(r)+'. Você economiza '+fmt(b-r)+'.')}
if(t==='d'){r=b*(1+a/100);mostra('res',fmt(r),'Com '+a+'% de aumento, '+fmt(b)+' passa para '+fmt(r)+'. O aumento é de '+fmt(r-b)+'.')}
if(t==='e'){if(a===0)return erro('res','O valor antigo não pode ser zero.');r=(b-a)/a*100;mostra('res',(r>0?'+':'')+fmt(r)+'%',(r>=0?'Subiu ':'Caiu ')+fmt(Math.abs(r))+'% (de '+fmt(a)+' para '+fmt(b)+'). Conta: (novo − antigo) ÷ antigo × 100.')}}})();
""",
 """<h2>Como calcular porcentagem</h2>
<p><b>Porcentagem</b> quer dizer "por cem". Por isso, 15% é o mesmo que 15 de cada 100, ou 0,15.</p>
<ul><li><b>X% de um valor:</b> multiplique o valor pela porcentagem e divida por 100. Ex.: 15% de 200 = 200 × 15 ÷ 100 = <b>30</b>.</li>
<li><b>Quantos % um número é de outro:</b> divida a parte pelo total e multiplique por 100. Ex.: 30 de 200 = 30 ÷ 200 × 100 = <b>15%</b>.</li>
<li><b>Desconto:</b> valor × (1 − desconto ÷ 100). Ex.: R$ 80 com 25% off = 80 × 0,75 = <b>R$ 60</b>.</li>
<li><b>Aumento:</b> valor × (1 + aumento ÷ 100). Ex.: 50 com 10% de aumento = 50 × 1,1 = <b>55</b>.</li>
<li><b>Variação:</b> (novo − antigo) ÷ antigo × 100. Ex.: de 80 para 100 = 20 ÷ 80 × 100 = <b>25% de aumento</b>.</li></ul>
<div class="dica">💡 Atalho de cabeça: 10% é só andar a vírgula uma casa (10% de 350 = 35). Para 5%, pegue a metade dos 10%. Para 20%, dobre os 10%.</div>""")

# ---------- Regra de três ----------
pagina_calc("/calculadoras/regra-de-tres/",
 "Calculadora de regra de três simples (direta e inversa) — IA Grátis BR",
 "Resolva regra de três simples direta e inversa online, com a conta passo a passo e exemplos explicados para estudar.",
 "🔢 Regra de três", "Preencha os três valores conhecidos e descubra o X, com a conta explicada.",
 """<label class="fld"><span>Tipo</span><select id="tp"><option value="d">Direta (aumenta um, aumenta o outro)</option><option value="i">Inversa (aumenta um, diminui o outro)</option></select></label>
<div class="row"><label class="fld"><span>A</span><input id="a" inputmode="decimal" placeholder="Ex: 2"></label><div class="eq">→</div><label class="fld"><span>B</span><input id="b" inputmode="decimal" placeholder="Ex: 10"></label></div>
<div class="row"><label class="fld"><span>C</span><input id="c" inputmode="decimal" placeholder="Ex: 5"></label><div class="eq">→</div><label class="fld"><span>X</span><input value="?" disabled></label></div>
<div class="acoes"><button type="button" class="pri" id="go">Calcular X</button></div><div class="cres" id="res" style="display:none"></div>""",
 r"""
(function(){var d=document;d.getElementById('go').onclick=function(){var a=num(d.getElementById('a').value),b=num(d.getElementById('b').value),c=num(d.getElementById('c').value),inv=d.getElementById('tp').value==='i',x;
if(a===null||b===null||c===null)return erro('res','Preencha A, B e C com números.');
if(!inv){if(a===0)return erro('res','A não pode ser zero.');x=b*c/a;mostra('res','X = '+fmt(x,4),'Direta: '+fmt(a)+' está para '+fmt(b)+' assim como '+fmt(c)+' está para X. Multiplica cruzado: X = '+fmt(b)+' × '+fmt(c)+' ÷ '+fmt(a)+' = '+fmt(x,4)+'.')}
else{if(c===0)return erro('res','C não pode ser zero.');x=a*b/c;mostra('res','X = '+fmt(x,4),'Inversa: multiplica em linha. X = '+fmt(a)+' × '+fmt(b)+' ÷ '+fmt(c)+' = '+fmt(x,4)+'.')}}})();
""",
 """<h2>Como fazer regra de três</h2>
<p>A regra de três serve para descobrir um valor quando você conhece outros três que estão na mesma proporção.</p>
<h3 style="font-size:16px;margin:12px 0 4px">Regra de três direta</h3>
<p>As grandezas andam juntas: se uma aumenta, a outra também aumenta. <b>Exemplo:</b> 2 kg de arroz custam R$ 10. Quanto custam 5 kg? Multiplica cruzado: 2 × X = 10 × 5, então X = 50 ÷ 2 = <b>R$ 25</b>.</p>
<h3 style="font-size:16px;margin:12px 0 4px">Regra de três inversa</h3>
<p>Se uma aumenta, a outra diminui. <b>Exemplo:</b> 4 pedreiros fazem um muro em 6 dias. Em quantos dias 8 pedreiros fazem o mesmo muro? Multiplica em linha: 4 × 6 = 8 × X, então X = 24 ÷ 8 = <b>3 dias</b>.</p>
<div class="dica">💡 Dica para a prova: antes de calcular, pergunte "se eu dobrar um, o outro dobra ou cai pela metade?". Se dobra, é direta; se cai, é inversa.</div>""")

# ---------- Média de notas ----------
pagina_calc("/calculadoras/media/",
 "Calculadora de média escolar: simples, ponderada e nota que falta — IA Grátis BR",
 "Calcule sua média escolar simples ou ponderada e descubra quanto precisa tirar na próxima prova para passar de ano.",
 "📊 Calculadora de média", "Digite suas notas (e os pesos, se tiver) e veja sua média e quanto falta para passar.",
 """<div class="notas" id="notas"></div>
<div class="acoes" style="margin-top:6px"><button type="button" id="mais">➕ Mais uma nota</button></div>
<div class="row"><label class="fld"><span>Média para passar</span><input id="alvo" inputmode="decimal" value="6"></label><label class="fld"><span>Peso da próxima prova (se ainda falta uma)</span><input id="pp" inputmode="decimal" placeholder="Ex: 1 — deixe vazio se não falta"></label></div>
<div class="acoes"><button type="button" class="pri" id="go">Calcular média</button></div><div class="cres" id="res" style="display:none"></div>""",
 r"""
(function(){var d=document,box=d.getElementById('notas'),n=0;function add(){if(n>=10)return;n++;var w=d.createElement('div');w.innerHTML='<input class="nt" inputmode="decimal" placeholder="Nota '+n+'"><input class="pe" inputmode="decimal" placeholder="Peso" style="max-width:80px">';box.appendChild(w)}
for(var i=0;i<4;i++)add();d.getElementById('mais').onclick=add;
d.getElementById('go').onclick=function(){var nts=[].map.call(d.querySelectorAll('.nt'),function(x){return num(x.value)}),pes=[].map.call(d.querySelectorAll('.pe'),function(x){return num(x.value)});
var s=0,sp=0,c=0;nts.forEach(function(v,i){if(v===null)return;var p=pes[i]===null?1:pes[i];s+=v*p;sp+=p;c++});if(!c||!sp)return erro('res','Digite pelo menos uma nota.');
var m=s/sp,alvo=num(d.getElementById('alvo').value),pp=num(d.getElementById('pp').value),txt=(pes.some(function(p){return p!==null})?'Média ponderada':'Média simples')+' de '+c+' nota'+(c>1?'s':'')+'.';
if(alvo!==null){if(pp!==null&&pp>0){var falta=(alvo*(sp+pp)-s)/pp;txt+=falta<=0?' Você já passou, mesmo tirando zero na próxima! 🎉':' Para fechar com média '+fmt(alvo)+', você precisa tirar '+fmt(falta)+' na próxima prova'+(falta>10?' (acima de 10: vai precisar de recuperação 💪).':'.')}else txt+=m>=alvo?' ✅ Acima da média '+fmt(alvo)+'. Passou!':' ❌ Abaixo da média '+fmt(alvo)+'. Faltam '+fmt(alvo-m)+' pontos na média.'}
mostra('res',fmt(m),txt)}})();
""",
 """<h2>Como calcular a média escolar</h2>
<ul><li><b>Média simples:</b> some todas as notas e divida pela quantidade. Ex.: (7 + 5 + 8 + 6) ÷ 4 = <b>6,5</b>.</li>
<li><b>Média ponderada:</b> multiplique cada nota pelo peso, some tudo e divida pela soma dos pesos. Ex.: prova 8 (peso 2) e trabalho 6 (peso 1): (8×2 + 6×1) ÷ 3 = <b>7,33</b>.</li>
<li><b>Quanto preciso tirar:</b> informe a média para passar e o peso da prova que falta. A calculadora faz a conta inversa para você.</li></ul>
<div class="dica">💡 Cada escola tem sua regra (média 5, 6 ou 7, bimestres com pesos diferentes). Confira no regimento ou pergunte à coordenação.</div>""")

# ---------- Dias entre datas ----------
pagina_calc("/calculadoras/dias-entre-datas/",
 "Calcular dias entre datas: quantos dias faltam — IA Grátis BR",
 "Descubra quantos dias faltam para uma data ou quantos dias se passaram entre duas datas, em dias, semanas e meses.",
 "📅 Dias entre datas", "Quantos dias faltam para uma data, ou quantos dias passaram entre duas datas.",
 """<div class="row"><label class="fld"><span>Data inicial</span><input type="date" id="d1"></label><label class="fld"><span>Data final</span><input type="date" id="d2"></label></div>
<div class="acoes"><button type="button" class="pri" id="go">Calcular</button><button type="button" id="natal">🎄 Até o Natal</button><button type="button" id="ano">🎆 Até o Ano Novo</button></div><div class="cres" id="res" style="display:none"></div>""",
 r"""
(function(){var d=document,a=d.getElementById('d1'),b=d.getElementById('d2');function iso(x){return x.getFullYear()+'-'+('0'+(x.getMonth()+1)).slice(-2)+'-'+('0'+x.getDate()).slice(-2)}
var h=new Date();a.value=iso(h);
function calc(){if(!a.value||!b.value)return erro('res','Escolha as duas datas.');var x=new Date(a.value+'T12:00:00'),y=new Date(b.value+'T12:00:00'),dias=Math.round((y-x)/864e5),ab=Math.abs(dias);
mostra('res',fmt(ab,0)+' dia'+(ab===1?'':'s'),(dias<0?'A data final é antes da inicial. ':'')+'São '+fmt(Math.floor(ab/7),0)+' semana(s) e '+(ab%7)+' dia(s), ou cerca de '+fmt(ab/30.44,1)+' meses. Contando a partir do dia seguinte à data inicial.')}
d.getElementById('go').onclick=calc;
d.getElementById('natal').onclick=function(){var y=h.getFullYear(),n=new Date(y,11,25);if(h>n)n=new Date(y+1,11,25);a.value=iso(h);b.value=iso(n);calc()};
d.getElementById('ano').onclick=function(){a.value=iso(h);b.value=(h.getFullYear()+1)+'-01-01';calc()};})();
""",
 """<h2>Para que serve</h2>
<ul><li>Saber <b>quantos dias faltam</b> para uma prova, o ENEM, uma viagem ou o aniversário.</li>
<li>Contar <b>prazos</b> de entrega de trabalho, de pagamento ou de devolução de compra.</li>
<li>Descobrir <b>há quantos dias</b> algo aconteceu.</li></ul>
<p>A conta não inclui o dia inicial. De 1º para 2 de janeiro, por exemplo, conta 1 dia. Se o seu prazo conta o primeiro dia também, some 1 ao resultado.</p>
<div class="dica">💡 Prazos legais e bancários podem contar só dias úteis. Nesses casos, confira a regra do próprio prazo.</div>""")

# ---------- Página das calculadoras ----------
CALCS = [("/calculadoras/porcentagem/","➗","Porcentagem","X% de um valor, desconto, aumento e variação."),
 ("/calculadoras/regra-de-tres/","🔢","Regra de três","Direta e inversa, com a conta explicada."),
 ("/calculadoras/media/","📊","Média de notas","Simples, ponderada e quanto falta para passar."),
 ("/calculadoras/dias-entre-datas/","📅","Dias entre datas","Quantos dias faltam ou já passaram.")]
escreve("/calculadoras/", head("Calculadoras online grátis para estudantes — IA Grátis BR",
 "Calculadoras grátis: porcentagem, regra de três, média escolar e dias entre datas, com as contas explicadas.", "/calculadoras/") + f"""<main class="wrap">
<div class="migalha"><a href="/">Início</a> › <a href="/ferramentas/">Ferramentas</a> › Calculadoras</div>
<h1>🧮 Calculadoras grátis</h1>
<p class="sub">As contas que mais aparecem na escola e no dia a dia, sempre com a explicação do cálculo.</p>
<div class="ferr">{''.join(f'<a href="{u}"><div class="e">{em}</div><b>{e(t)}</b><p>{e(dd)}</p></a>' for u,em,t,dd in CALCS)}</div>
{AD.format('calcs')}
</main>""" + rodape())
EXTRA_URLS += ["/calculadoras/"] + [c[0] for c in CALCS]
