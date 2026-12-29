"""Render actual subprocess stdout into readable guide panels (no simulated results)."""
import subprocess, sys, textwrap
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
root=Path(__file__).resolve().parent.parent
font=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf",20)
bold=ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSansMono-Bold.ttf",22)
def panel(filename,args):
    out=subprocess.run([sys.executable,"bugsentinel.py",*args],cwd=root,capture_output=True,text=True,check=True)
    cmd="python3 bugsentinel.py "+" ".join('"'+x+'"' if " " in x else x for x in args)
    lines=[]
    for value in ["$ "+cmd,"",*out.stdout.splitlines()]:
        lines.extend(textwrap.wrap(value, width=102, replace_whitespace=False, drop_whitespace=False) or [""])
    width=1330; height=110+len(lines)*27
    im=Image.new("RGB",(width,height),"#0A1120"); d=ImageDraw.Draw(im)
    d.rectangle((0,0,width,60),fill="#152640")
    for i,c in enumerate(("#ff6475","#ffcb66","#37e59d")): d.ellipse((23+i*24,22,36+i*24,35),fill=c)
    d.text((120,17),"BUGSENTINEL  /  CH1N CY63R  /  ACTUAL CLI OUTPUT",font=bold,fill="#8EF4D1")
    for i,line in enumerate(lines): d.text((26,75+i*27),line,font=font,fill="#72F5BA" if line.startswith(("$ ","## ")) else "#E5EDF9")
    im.save(root/"guide"/filename,optimize=True)
panel("help.png",["help"])
panel("review.png",["review","--case","Synthetic lab","--config","examples/config.json","--dependency-report","examples/dependency-audit.json"])
