from pathlib import Path
import re
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.enum.text import WD_ALIGN_PARAGRAPH
root=Path('/Users/malesela/Capstone/Municipal-EM-System/docs/presentation')
source=(root/'output/Seven-minute speaker script.md').read_text()
parts=re.split(r'^## (.+)$',source,flags=re.M)
doc=Document();section=doc.sections[0]
section.page_width=Inches(8.27);section.page_height=Inches(11.69)
section.top_margin=Inches(.75);section.bottom_margin=Inches(.75)
section.left_margin=Inches(.85);section.right_margin=Inches(.85)
normal=doc.styles['Normal'];normal.font.name='Calibri';normal.font.size=Pt(11.5)
normal.paragraph_format.line_spacing=1.12;normal.paragraph_format.space_after=Pt(8)
for style,size in [('Title',20),('Heading 1',13)]:
 s=doc.styles[style];s.font.name='Calibri';s.font.size=Pt(size);s.font.color.rgb=RGBColor.from_string('000000');s.font.bold=True
 s.paragraph_format.space_before=Pt(12 if style=='Heading 1' else 0);s.paragraph_format.space_after=Pt(5);s.paragraph_format.keep_with_next=True
intro=parts[0].split('\n\n',1)[1].strip()
doc.add_paragraph('Seven minute presentation script','Title')
p=doc.add_paragraph(intro);p.paragraph_format.space_after=Pt(12)
for i in range(1,len(parts),2):
 heading,body=parts[i].strip(),parts[i+1].strip()
 num=int(heading.split('.')[0])
 if num in (5,9):doc.add_page_break()
 label,timing=heading.split(' — ',1)
 p=doc.add_paragraph(label.replace('.', '',1),'Heading 1')
 p=doc.add_paragraph();p.paragraph_format.keep_with_next=True;p.paragraph_format.space_after=Pt(6)
 r=p.add_run(timing);r.font.size=Pt(10);r.font.color.rgb=RGBColor.from_string('235A8C');r.italic=True
 p=doc.add_paragraph(body);p.paragraph_format.keep_together=True
footer=section.footer.paragraphs[0];footer.alignment=WD_ALIGN_PARAGRAPH.RIGHT
r=footer.add_run();r.font.size=Pt(9);r.font.color.rgb=RGBColor.from_string('666666')
f=OxmlElement('w:fldSimple');f.set(qn('w:instr'),'PAGE');r._r.addnext(f)
doc.core_properties.title='Seven minute presentation script'
doc.core_properties.subject='Capstone presentation narration with slide timings'
doc.core_properties.author='Malesela Modiba'
out=root/'output/Seven-minute speaker script.docx';doc.save(out)
check=Document(out)
for i in range(1,len(parts),2):assert parts[i+1].strip() in [p.text for p in check.paragraphs]
assert sum('seconds)' in p.text for p in check.paragraphs)==11
print(out)
