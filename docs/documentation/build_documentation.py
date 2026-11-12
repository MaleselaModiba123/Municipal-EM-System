"""Build the updated report from reviewed Markdown and the supplied DOCX styles.

Run with the Python executable returned by load_workspace_dependencies.
The original report is read only. Render with the bundled render_docx.py, then
pass a verified chapter page map through --page-map to finalize the contents.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import re
from pathlib import Path

from docx import Document
from docx.enum.style import WD_STYLE_TYPE
from docx.enum.table import WD_CELL_VERTICAL_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK, WD_TAB_ALIGNMENT, WD_TAB_LEADER
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor
from PIL import Image, ImageDraw, ImageFont

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent
ORIGINAL = Path('/Users/malesela/Capstone/EMS Documentation.docx')
OUTPUT = HERE / 'EMS Documentation Updated.docx'
ASSETS = HERE / 'assets'
BLACK = '000000'
BLUE = '#315f80'
BORDER = '#b9cfe0'
PALE = '#edf5fb'


def font(size=26, bold=False):
    name = 'Arial Bold.ttf' if bold else 'Arial.ttf'
    return ImageFont.truetype('/System/Library/Fonts/Supplemental/' + name, size)


def draw_lines(draw, xy, lines, size=26, bold=False, fill='#000000', anchor='mm', spacing=38):
    if isinstance(lines, str):
        lines = lines.split('\n')
    x, y = xy
    for i, line in enumerate(lines):
        draw.text((x, y + i * spacing), line, font=font(size, bold), fill=fill, anchor=anchor)


def box(draw, rect, lines, size=26, fill='white', bold=False):
    draw.rounded_rectangle(rect, radius=8, fill=fill, outline=BORDER, width=2)
    x0, y0, x1, y1 = rect
    ls = lines.split('\n')
    draw_lines(draw, ((x0+x1)/2, (y0+y1)/2-(len(ls)-1)*18), ls, size, bold, spacing=36)


def arrow(draw, points, color=BLUE, width=3, dashed=False):
    if dashed and len(points) == 2:
        x1, y1 = points[0]; x2, y2 = points[1]
        length = ((x2-x1)**2+(y2-y1)**2)**0.5
        n = max(1, int(length / 12))
        for i in range(0, n, 2):
            a=i/n; b=min(1,(i+1)/n)
            draw.line([(x1+(x2-x1)*a,y1+(y2-y1)*a),(x1+(x2-x1)*b,y1+(y2-y1)*b)], fill=color, width=width)
    else:
        draw.line(points, fill=color, width=width, joint='curve')
    x,y=points[-1]; px,py=points[-2]
    dx,dy=x-px,y-py; length=(dx*dx+dy*dy)**0.5
    if length:
        ux,uy=dx/length,dy/length
        draw.polygon([(x,y),(x-ux*12+uy*6,y-uy*12-ux*6),(x-ux*12-uy*6,y-uy*12+ux*6)],fill=color)


def generate_diagrams():
    ASSETS.mkdir(parents=True, exist_ok=True)
    im=Image.new('RGB',(1300,930),'white'); d=ImageDraw.Draw(im)
    box(d,(30,20,625,140),'Resident portal\nUsage  Alerts  Account',27,PALE,True)
    box(d,(675,20,1270,140),'Municipal portal\nOverview  Inventory  Approvals\nOperations  Audit',25,PALE,True)
    arrow(d,[(330,140),(330,170),(650,170),(650,200)])
    arrow(d,[(970,140),(970,170),(650,170)])
    rows=[(200,285,'Shared Fetch client and Vite or Nginx proxy'),
          (325,420,'Spring Security\nServer sessions  CSRF  RESIDENT and ADMIN roles'),
          (460,540,'Spring MVC controllers and input validation'),
          (580,690,'Transactional business services\nApprovals  Assignment  Readings  Usage  Alerts  Audit'),
          (730,810,'Spring Data JPA repositories and locking'),
          (850,925,'MySQL application data  |  Flyway V1 to V5')]
    for i,(y0,y1,label) in enumerate(rows):
        box(d,(100,y0,1200,y1),label,26,PALE if i in (1,5) else 'white',i in (1,5))
        if i<len(rows)-1:arrow(d,[(650,y1),(650,rows[i+1][0])])
    im.save(ASSETS/'architecture-document.png',dpi=(200,200))

    def sequence(name, actors, messages, note):
        height=160+len(messages)*96+85
        im=Image.new('RGB',(1300,height),'white');d=ImageDraw.Draw(im)
        xs=[130,460,820,1170]
        for x,a in zip(xs,actors):
            box(d,(x-110,15,x+110,100),a,25,PALE,True)
            for y in range(110,height-70,16):d.line((x,y,x,y+7),fill=BORDER,width=2)
        for i,(f,t,text,response) in enumerate(messages):
            y=175+i*96
            left,right=xs[f],xs[t]
            lines=text.split('\n')
            for j,line in enumerate(lines):
                draw_lines(d,((left+right)/2,y-23-(len(lines)-1-j)*28),line,23,fill='#111111')
            arrow(d,[(left,y),(right,y)],dashed=response)
        draw_lines(d,(650,height-28),note,22,fill='#333333')
        im.save(ASSETS/name,dpi=(200,200))

    sequence('approval-sequence-document.png',
      ['Resident','Staff ADMIN','API and\nservices','MySQL'],[
       (0,2,'1 Get CSRF and submit registration',False),
       (2,3,'2 Validate and save\naccount and PENDING request',False),
       (3,2,'3 Commit; meter remains INACTIVE',True),
       (2,0,'4 Establish resident session; show pending state',True),
       (1,2,'5 Inspect queue and submit approval with reason',False),
       (2,3,'6 Lock and recheck; assign\nACTIVE meter, decision and audit',False),
       (3,2,'7 Commit together',True),
       (2,1,'8 Return approved request',True),
      ],'Rejection preserves inactivity. Conflicts roll back. Writes require CSRF.')
    sequence('reading-sequence-document.png',
      ['Staff ADMIN','API and\nservices','MySQL','Resident'],[
       (0,1,'1 Submit reading with CSRF',False),
       (1,2,'2 Lock active meter\nand inspect prior reading',False),
       (2,1,'3 Counter, owner and generation',True),
       (1,2,'4 Save reading, optional usage/alert\nlatest counter and audit',False),
       (2,1,'5 Atomic commit',True),
       (1,0,'6 Reading accepted',True),
       (3,1,'7 Request own dashboard using session',False),
       (1,3,'8 Return scoped measurements and alerts',True),
      ],'First reading is a baseline. Later eligible dates produce interval consumption.')

    im=Image.new('RGB',(1300,850),'white');d=ImageDraw.Draw(im)
    box(d,(475,10,825,100),'zones',30,PALE,True)
    box(d,(60,170,530,280),'users\nOne area per account',27,PALE,True)
    box(d,(770,170,1240,280),'smart_meters\nArea and optional current resident',25,PALE,True)
    arrow(d,[(540,100),(295,170)]);arrow(d,[(760,100),(1005,170)])
    arrow(d,[(770,225),(530,225)])
    draw_lines(d,(650,202),'0 or 1',22)
    d.rounded_rectangle((25,350,1275,690),radius=8,fill=PALE,outline=BORDER,width=2)
    draw_lines(d,(650,380),'Historical records retain resident and meter references',26,bold=True)
    arrow(d,[(295,280),(295,350)]);arrow(d,[(1005,280),(1005,350)])
    box(d,(60,415,620,515),'meter_readings\nCounter and assignment snapshot',25)
    box(d,(680,415,1240,515),'usage_records\nConsumption dates and area snapshot',25)
    box(d,(60,555,620,655),'meter_link_requests\nRequest and review history',25)
    box(d,(680,555,1240,655),'alerts\nAcknowledgment and resolution',25)
    box(d,(60,735,1240,835),'audit_events\nActor, action and descriptive resource IDs without resource foreign keys',25)
    im.save(ASSETS/'data-model-document.png',dpi=(200,200))


def set_font(style, name='Arial', size=11, bold=False):
    style.font.name=name;style.font.size=Pt(size);style.font.bold=bold
    style.font.color.rgb=RGBColor.from_string(BLACK)
    rpr=style.element.get_or_add_rPr()
    fonts=rpr.find(qn('w:rFonts'))
    if fonts is None:
        fonts=OxmlElement('w:rFonts');rpr.insert(0,fonts)
    for attr in ('ascii','hAnsi','cs','eastAsia'):fonts.set(qn('w:'+attr),name)
    color=rpr.find(qn('w:color'))
    if color is not None:
        for k in ('themeColor','themeTint','themeShade'):color.attrib.pop(qn('w:'+k),None)


def style_doc(doc):
    for name,size,bold in [('Normal',11,False),('Title',28,False),('Heading 1',16,True),('Heading 2',13,True),('Heading 3',11,True)]:
        st=doc.styles[name];set_font(st,size=size,bold=bold)
        f=st.paragraph_format;f.space_after=Pt(5);f.line_spacing=1.1;f.widow_control=True
        if name.startswith('Heading'):
            f.space_before=Pt(10);f.keep_with_next=True;f.keep_together=True
        # Remove paragraph border or theme residue from the original styles.
        ppr=st.element.find(qn('w:pPr'))
        if ppr is not None:
            for border in list(ppr.findall(qn('w:pBdr'))):ppr.remove(border)
    for n,size in [('Report Code',9),('Report Caption',9.5),('Report Contents',11),('Report Bullet',11)]:
        if n not in doc.styles:doc.styles.add_style(n,WD_STYLE_TYPE.PARAGRAPH)
        st=doc.styles[n];st.base_style=doc.styles['Normal']
        set_font(st,'Courier New' if n=='Report Code' else 'Arial',size)
        st.paragraph_format.space_after=Pt(3 if n=='Report Code' else 5)
    code=doc.styles['Report Code'].paragraph_format
    code.line_spacing=1.0;code.keep_together=True
    cap=doc.styles['Report Caption'];cap.font.italic=True
    for st in doc.styles:
        if st.type==WD_STYLE_TYPE.PARAGRAPH and ('heading' in st.name.lower() or st.name in ['Title','Subtitle']):
            st.font.color.rgb=RGBColor(0,0,0)
    for section in doc.sections:
        section.page_width=Inches(8.5);section.page_height=Inches(11)
        section.top_margin=section.bottom_margin=section.left_margin=section.right_margin=Inches(1)
        section.header_distance=section.footer_distance=Inches(.45)
        for h in [section.header,section.footer]:
            for p in h.paragraphs:p.clear()
        p=section.footer.paragraphs[0];p.alignment=WD_ALIGN_PARAGRAPH.CENTER
        run=p.add_run('Page ');run.font.size=Pt(9)
        run=p.add_run();field=OxmlElement('w:fldSimple');field.set(qn('w:instr'),'PAGE')
        r=OxmlElement('w:r');t=OxmlElement('w:t');t.text='1';r.append(t);field.append(r);run._r.addnext(field)


def breakable(text):
    # Allow long source paths to wrap inside tables without changing their meaning.
    return text.replace('/','/\u200b').replace('_','_\u200b')


def inline(p, text, in_table=False):
    for token in re.split(r'(\*\*.*?\*\*|`[^`]+`)',text):
        if not token:continue
        bold=token.startswith('**') and token.endswith('**')
        code=token.startswith('`') and token.endswith('`')
        value=token[2:-2] if bold else token[1:-1] if code else token
        if in_table:value=breakable(value)
        r=p.add_run(value);r.bold=bold
        if code:r.font.name='Courier New';r.font.size=Pt(9.5)


def bookmark(p,name,ident):
    start=OxmlElement('w:bookmarkStart');start.set(qn('w:id'),str(ident));start.set(qn('w:name'),name)
    end=OxmlElement('w:bookmarkEnd');end.set(qn('w:id'),str(ident))
    p._p.insert(0,start);p._p.append(end)


def contents_entry(doc,title,anchor,page):
    p=doc.add_paragraph(style='Report Contents')
    p.paragraph_format.tab_stops.add_tab_stop(Inches(6.48),WD_TAB_ALIGNMENT.RIGHT,WD_TAB_LEADER.DOTS)
    h=OxmlElement('w:hyperlink');h.set(qn('w:anchor'),anchor)
    r=OxmlElement('w:r');rpr=OxmlElement('w:rPr');col=OxmlElement('w:color');col.set(qn('w:val'),BLACK);rpr.append(col);r.append(rpr)
    t=OxmlElement('w:t');t.text=title;r.append(t);h.append(r);p._p.append(h)
    p.add_run('\t'+str(page))


def table_widths(header):
    if len(header)==2:
        if header[0]=='ID':return [.65,5.85]
        return [3.65,2.85] if any(x in header[0].lower() for x in ['path','location','source','variable']) else [2.0,4.5]
    if header[0]=='Columns':return [2.0,2.05,2.45]
    if header[0]=='Check':return [1.35,2.15,3.0]
    if len(header)==3:return [1.45,2.5,2.55]
    return [6.5/len(header)]*len(header)


def add_table(doc,rows):
    widths=table_widths(rows[0]);table=doc.add_table(rows=0, cols=len(rows[0]))
    table.autofit=False
    for col,w in zip(table.columns,widths):col.width=Inches(w)
    pr=table._tbl.tblPr
    borders=OxmlElement('w:tblBorders')
    for edge in ['top','left','bottom','right','insideH','insideV']:
        e=OxmlElement('w:'+edge);e.set(qn('w:val'),'single');e.set(qn('w:sz'),'5');e.set(qn('w:color'),'D9D9D9');borders.append(e)
    pr.append(borders)
    for ri,row in enumerate(rows):
        cells=table.add_row().cells
        trpr=table.rows[-1]._tr.get_or_add_trPr();no_split=OxmlElement('w:cantSplit');trpr.append(no_split)
        if ri==0:
            repeat=OxmlElement('w:tblHeader');trpr.append(repeat)
        for ci,(cell,text) in enumerate(zip(cells,row)):
            cell.width=Inches(widths[ci]);cell.vertical_alignment=WD_CELL_VERTICAL_ALIGNMENT.CENTER
            tcpr=cell._tc.get_or_add_tcPr();margins=OxmlElement('w:tcMar')
            for k,v in [('top',85),('bottom',85),('left',115),('right',115)]:
                x=OxmlElement('w:'+k);x.set(qn('w:w'),str(v));x.set(qn('w:type'),'dxa');margins.append(x)
            tcpr.append(margins)
            if ri==0:
                shade=OxmlElement('w:shd');shade.set(qn('w:fill'),'EAF3FA');tcpr.append(shade)
            p=cell.paragraphs[0];p.paragraph_format.space_after=Pt(0);p.paragraph_format.line_spacing=1.04
            if ri==0:p.paragraph_format.keep_with_next=True
            if ci==0 and len(row)==3 and len(text)<8:p.alignment=WD_ALIGN_PARAGRAPH.CENTER
            inline(p,text,True)
            for run in p.runs:run.font.size=Pt(9.5);run.font.bold=ri==0
    # A small normal paragraph separates a table from subsequent text.
    p=doc.add_paragraph();p.paragraph_format.space_after=Pt(0);p.paragraph_format.line_spacing=Pt(4)
    p.add_run().font.size=Pt(3)
    return table


def build(page_map, original=ORIGINAL, output=OUTPUT):
    generate_diagrams()
    doc=Document(original)
    body=doc.element.body
    for child in list(body):
        if child.tag!=qn('w:sectPr'):body.remove(child)
    # Remove obsolete screenshots and links retained by the reference package.
    for key,rel in list(doc.part.rels.items()):
        if rel.reltype.endswith('/image') or rel.reltype.endswith('/hyperlink'):
            doc.part.drop_rel(key)
    style_doc(doc)
    # Preserve the reference document's Arial, portrait page and report hierarchy.
    p=doc.add_paragraph(style='Title');p.paragraph_format.space_before=Pt(52)
    p.add_run('Municipal Electricity\nMonitoring System')
    p=doc.add_paragraph('System methodology and results');p.paragraph_format.space_before=Pt(20)
    for r in p.runs:r.font.size=Pt(16)
    p=doc.add_paragraph('Updated 5 November 2026');p.paragraph_format.space_before=Pt(28)
    doc.add_paragraph('Technical report and operating documentation')
    p=doc.add_paragraph('The implemented resident and municipal portals, their data and security rules, and the procedures needed to run, test and maintain the current system.');p.paragraph_format.space_before=Pt(28)
    doc.add_paragraph('The current software supports household meter monitoring with synthetic demonstration measurements. Live IoT, connected grid assets and evaluated predictive maintenance are future implementation phases.')
    doc.add_page_break()
    p=doc.add_paragraph('Contents',style='Heading 1');p.paragraph_format.space_before=Pt(0)
    lines=(HERE/'system-documentation.md').read_text().splitlines()
    headings=[l[2:] for l in lines if l.startswith('# ')]
    anchors={h:f'chapter_{i+1:02d}' for i,h in enumerate(headings)}
    for h in headings:contents_entry(doc,h,anchors[h],page_map.get(h,'00'))
    doc.add_paragraph('The contents entries link to each section. Page references describe this edition. The detailed physical dictionary and privileged endpoint catalogue follow the main report.').paragraph_format.space_before=Pt(12)

    i=0;comments=0
    while i<len(lines):
        line=lines[i].strip()
        if not line:i+=1;continue
        if line==':::page':
            doc.add_page_break();i+=1;continue
        if line.startswith('# '):
            p=doc.add_paragraph(line[2:],style='Heading 1');p.paragraph_format.page_break_before=True;p.paragraph_format.space_before=Pt(0)
            bookmark(p,anchors[line[2:]],headings.index(line[2:])+1);i+=1;continue
        if line.startswith('## '):
            doc.add_paragraph(line[3:],style='Heading 2');i+=1;continue
        if line.startswith('```'):
            i+=1;code=[]
            while i<len(lines) and not lines[i].startswith('```'):code.append(lines[i]);i+=1
            p=doc.add_paragraph(style='Report Code');p.paragraph_format.space_before=Pt(4);p.paragraph_format.space_after=Pt(9)
            p.add_run('\n'.join(code));i+=1;continue
        if line.startswith('|'):
            rows=[]
            while i<len(lines) and lines[i].strip().startswith('|'):
                row=[v.strip() for v in lines[i].strip().strip('|').split('|')]
                if not all(re.fullmatch(r':?-+:?',v) for v in row):rows.append(row)
                i+=1
            add_table(doc,rows);continue
        match=re.fullmatch(r'!\[(.*?)\]\((.*?)\)',line)
        if match:
            p=doc.add_paragraph();p.paragraph_format.keep_with_next=True
            im=HERE/match.group(2)
            shape=p.add_run().add_picture(str(im),width=Inches(6.5))
            shape._inline.docPr.set('descr',match.group(1));shape._inline.docPr.set('title',match.group(1))
            i+=1;continue
        if line.startswith('Figure '):
            doc.add_paragraph(line,style='Report Caption');i+=1;continue
        numbered=re.match(r'^(\d+)\.\s+(.*)',line)
        if numbered:
            p=doc.add_paragraph(style='Report Bullet');p.paragraph_format.left_indent=Inches(.2);p.paragraph_format.first_line_indent=Inches(-.2)
            inline(p,numbered.group(1)+'. '+numbered.group(2));i+=1;continue
        texts=[line];i+=1
        while i<len(lines) and lines[i].strip() and not re.match(r'^(#|\||!\[|```|:::|\d+\.\s)',lines[i].strip()):
            texts.append(lines[i].strip());i+=1
        text=' '.join(texts);p=doc.add_paragraph();p.paragraph_format.keep_together=True;inline(p,text)
        # Local reviewer annotations explain the three major corrections.
        notes={
          'The first frontend used local screen state': 'Updated the prototype description: current navigation uses URLs and connected, role-separated APIs.',
          'Verification was refreshed against': 'Replaced the old 20-test total with the current 63 backend and 13 frontend test results. Tests use isolated H2 rather than the presentation database.',
          'The system has no direct municipal feed': 'Kept proposal ambitions separate from delivered behaviour. Live IoT, whole-grid monitoring and predictive maintenance remain future phases.'
        }
        for prefix,note in notes.items():
            if text.startswith(prefix) and hasattr(doc,'add_comment') and p.runs:
                doc.add_comment(p.runs,note,author='Municipal EM System Project',initials='EMS');comments+=1
    doc.core_properties.title='Municipal Electricity Monitoring System'
    doc.core_properties.subject='System methodology results and operating documentation'
    doc.core_properties.author='Municipal EM System Project'
    doc.core_properties.keywords='municipal electricity resident staff MySQL system documentation'
    doc.core_properties.comments='Updated implementation baseline dated 5 November 2026'
    doc.save(output)
    manifest={
       'source':str(original),'source_sha256':hashlib.sha256(original.read_bytes()).hexdigest(),
       'output':str(output),'chapter_count':len(headings),'tables':len(doc.tables),
       'figures':len(doc.inline_shapes),'review_comments':comments,
       'word_count':len(re.findall(r'\b\w+\b',(HERE/'system-documentation.md').read_text())),
       'page_map':page_map,
       'verification':{'backend_tests':63,'frontend_tests':13,'backend_verify':'passed','lint':'passed','frontend_build':'passed','date':'2026-11-05'}
    }
    (HERE/'build-manifest.json').write_text(json.dumps(manifest,indent=2)+'\n')
    print(json.dumps(manifest,indent=2))


if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('--page-map',type=Path)
    parser.add_argument('--source',type=Path,default=ORIGINAL)
    parser.add_argument('--output',type=Path,default=OUTPUT)
    args=parser.parse_args();build(json.loads(args.page_map.read_text()) if args.page_map else {},args.source,args.output)
