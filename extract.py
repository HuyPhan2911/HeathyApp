import zipfile, xml.etree.ElementTree as ET
try:
    with zipfile.ZipFile('tl/IronFit_Prompts_10_18.docx', 'r') as d:
        t = ET.fromstring(d.read('word/document.xml'))
        texts = [n.text for n in t.findall('.//w:t', {'w': 'http://schemas.openxmlformats.org/wordprocessingml/2006/main'}) if n.text]
        with open('tl/prompts_10_18.txt', 'w', encoding='utf-8') as f:
            f.write('\n'.join(texts))
except Exception as e:
    with open('tl/prompts_10_18.txt', 'w', encoding='utf-8') as f:
        f.write(str(e))
