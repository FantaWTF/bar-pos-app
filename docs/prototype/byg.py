r"""Builds the clickable web preview of the FKNF Bar app as ONE self-contained HTML file.

    python -I docs\prototype\byg.py

Reads app.html (the preview's code), qr.js (its QR encoder, checked against ZXing in MobilePayLinkTest), icons.js (made by IconExportTest from the app's own
Material icons), the Poppins fonts and the app icon from the Android project, and writes
Bar-POS-forhaandsvisning.html next to this script. Nothing is downloaded.
"""
import base64
import json
import os
import sys
import xml.etree.ElementTree as ET

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "..", "app", "src", "main", "res")
A = "{http://schemas.android.com/apk/res/android}"


def color(v):
    """#AARRGGBB or #RRGGBB -> (css colour, opacity)."""
    v = v.lstrip("#")
    if len(v) == 8:
        return "#" + v[2:], round(int(v[:2], 16) / 255, 3)
    return "#" + v, 1


def vector_to_svg(path):
    root = ET.parse(path).getroot()
    parts, defs = [], []
    for n, p in enumerate(root.iter("path")):
        attrs = [f'd="{p.get(A + "pathData")}"']
        fill = p.get(A + "fillColor")
        grad = p.find("{http://schemas.android.com/aapt}attr/gradient")
        if grad is not None:
            gid = f"chuteg{n}"
            defs.append(
                f'<linearGradient id="{gid}" gradientUnits="userSpaceOnUse" '
                f'x1="{grad.get(A + "startX")}" y1="{grad.get(A + "startY")}" '
                f'x2="{grad.get(A + "endX")}" y2="{grad.get(A + "endY")}">'
                f'<stop offset="0" stop-color="{grad.get(A + "startColor")}"/>'
                f'<stop offset="1" stop-color="{grad.get(A + "endColor")}"/></linearGradient>')
            attrs.append(f'fill="url(#{gid})"')
        elif fill:
            c, o = color(fill)
            attrs.append(f'fill="{c}"')
            if o != 1:
                attrs.append(f'fill-opacity="{o}"')
        else:
            attrs.append('fill="none"')
        stroke = p.get(A + "strokeColor")
        if stroke:
            c, o = color(stroke)
            attrs.append(f'stroke="{c}" stroke-opacity="{o}" stroke-width="{p.get(A + "strokeWidth", "1")}" stroke-linecap="round"')
        parts.append("<path " + " ".join(attrs) + "/>")
    return "<defs>" + "".join(defs) + "</defs>" + "".join(parts)


def font_faces():
    weights = {"regular": 400, "medium": 500, "semibold": 600, "bold": 700, "extrabold": 800}
    css = []
    for name, w in weights.items():
        data = open(os.path.join(RES, "font", f"poppins_{name}.ttf"), "rb").read()
        b64 = base64.b64encode(data).decode("ascii")
        css.append(f"@font-face{{font-family:Poppins;font-weight:{w};font-style:normal;"
                   f"src:url(data:font/ttf;base64,{b64}) format('truetype');}}")
    return "\n".join(css)


def main():
    html = open(os.path.join(HERE, "app.html"), encoding="utf-8").read()
    icons = open(os.path.join(HERE, "icons.js"), encoding="utf-8").read()
    chute = vector_to_svg(os.path.join(RES, "drawable", "ic_launcher_foreground.xml"))
    html = html.replace("/*FONTS*/", font_faces())
    qr = open(os.path.join(HERE, "qr.js"), encoding="utf-8").read()
    html = html.replace("/*ICONS*/", icons + "\n" + qr + "\nwindow.CHUTE_SVG = " + json.dumps(chute) + ";")
    out = os.path.join(HERE, "Bar-POS-forhaandsvisning.html")
    open(out, "w", encoding="utf-8").write(html)
    print("skrevet:", out, f"({os.path.getsize(out) // 1024} KB)")


if __name__ == "__main__":
    sys.exit(main())
