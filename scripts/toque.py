# Acha um elemento na tela (pelo texto ou descrição) e devolve "x y" do centro
import re, sys, xml.etree.ElementTree as ET
arq, alvo = sys.argv[1], sys.argv[2].lower()
for n in ET.parse(arq).iter('node'):
    t = (n.get('text') or '') + ' ' + (n.get('content-desc') or '')
    if alvo in t.lower():
        x1, y1, x2, y2 = map(int, re.findall(r'\d+', n.get('bounds')))
        print((x1 + x2) // 2, (y1 + y2) // 2); break
