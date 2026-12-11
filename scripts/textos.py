import sys, xml.etree.ElementTree as ET
try:
    t = [n.get('text') or n.get('content-desc') for n in ET.parse(sys.argv[1]).iter('node')]
    print(' | '.join(x.strip() for x in t if x and x.strip())[:900])
except Exception as e:
    print('sem leitura', e)
