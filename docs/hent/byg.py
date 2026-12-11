r"""Builds the install page for the tablet: one HTML file with a QR code to the newest app file.

    python -I docs\hent\byg.py

Reads qr.svg (made by InstallQrExportTest with ZXing) and writes Hent-Bar-POS.html next to this script. Open it on a pc and scan the code with the tablet.
"""
import os

HERE = os.path.dirname(os.path.abspath(__file__))
URL = "https://github.com/FantaWTF/bar-pos-app/releases/latest/download/Bar-POS.apk"
SHORT = "github.com/FantaWTF/bar-pos-app/releases"

PAGE = """<!DOCTYPE html>
<html lang="da">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Sæt Bar POS på tabletten</title>
<style>
  *{box-sizing:border-box}
  body{margin:0;min-height:100vh;background:linear-gradient(180deg,#161E35,#0A0E19);color:#F3F5FB;
    font-family:"Segoe UI",system-ui,sans-serif;display:flex;align-items:center;justify-content:center;padding:32px}
  main{display:flex;gap:56px;align-items:flex-start;max-width:1180px;width:100%}
  .qrcol{flex:none;width:420px;text-align:center}
  .qr{background:#fff;border-radius:28px;padding:22px}
  .qr svg{display:block;width:100%;height:auto}
  .url{margin-top:14px;font-size:14px;color:#A3ACC6;word-break:break-all}
  .url b{color:#F3F5FB;font-weight:600}
  h1{font-size:34px;line-height:1.2;margin:0 0 6px}
  .lead{color:#A3ACC6;font-size:17px;margin:0 0 24px}
  ol{list-style:none;margin:0;padding:0;display:flex;flex-direction:column;gap:14px}
  li{display:flex;gap:16px;align-items:flex-start;font-size:17px;line-height:1.45}
  li .n{flex:none;width:34px;height:34px;border-radius:50%;background:linear-gradient(135deg,#FF2A72,#C60751 55%,#8E0539);
    display:flex;align-items:center;justify-content:center;font-weight:700;font-size:16px;margin-top:-3px}
  .q{color:#FFC857;font-weight:600}
  .box{margin-top:22px;border:1px solid #3A4668;background:#172036;border-radius:18px;padding:16px 20px;font-size:15px;line-height:1.5;color:#C9D0E4}
  .box b{color:#F3F5FB}
  .small{font-size:13px;color:#A3ACC6;margin-top:18px}
  @media (max-width:900px){main{flex-direction:column;align-items:center}.qrcol{width:min(420px,100%)}}
  @media print{body{background:#fff;color:#000}.box{background:#fff;color:#000}.lead,.url,.small{color:#333}}
</style>
</head>
<body>
<main>
  <div class="qrcol">
    <div class="qr">__QR__</div>
    <div class="url">Eller skriv i Chrome på tabletten:<br><b>__SHORT__</b><br>og tryk på <b>Bar-POS.apk</b> under den nyeste udgave.</div>
  </div>
  <div>
    <h1>Sæt Bar POS på tabletten</h1>
    <p class="lead">Til Samsung Galaxy Tab A9+. Det tager et par minutter.</p>
    <ol>
      <li><span class="n">1</span><span>Åbn <b>Kamera</b> på tabletten, peg på QR-koden, og tryk på linket, der kommer frem.</span></li>
      <li><span class="n">2</span><span>Filen <b>Bar-POS.apk</b> hentes. Tryk <b>Åbn</b>, når den er hentet, eller find den under <b>Mine filer › Downloads</b>.</span></li>
      <li><span class="n">3</span><span>Siger tabletten, at den ikke må installere ukendte apps fra denne kilde: tryk <b>Indstillinger</b>, slå <b>Tillad fra denne kilde</b> til, og gå tilbage.</span></li>
      <li><span class="n">4</span><span>Tryk <b>Installer</b>. Viser Google Play Protect en advarsel: tryk <b>Flere detaljer</b> og så <b>Installer alligevel</b>. Appen er ikke fra Play Butik, derfor advarslen.</span></li>
      <li><span class="n">5</span><span>Åbn <b>Bar POS</b>. Opsætningsguiden starter: barens navn, klub, logo, MobilePay-nummer og en ny admin-PIN.</span></li>
    </ol>
    <div class="box"><b>Bliver installationen blokeret?</b> Samsungs <b>Automatisk blokering</b> kan stoppe apps, der ikke kommer fra Play Butik eller Galaxy Store. Slå den fra under <b>Indstillinger › Sikkerhed og privatliv › Automatisk blokering</b>, installer appen, og slå den til igen bagefter.</div>
    <div class="box"><b>Opdateringer:</b> Den samme QR-kode henter altid den nyeste udgave. Installer den oven på den gamle; medlemmer, salg og indstillinger bliver liggende.</div>
    <p class="small">Knapperne kan hedde lidt andet, alt efter tablettens softwareversion.</p>
  </div>
</main>
</body>
</html>
"""


def main():
    qr = open(os.path.join(HERE, "qr.svg"), encoding="utf-8").read()
    if URL.rsplit("/", 1)[-1] not in open(os.path.join(HERE, "..", "..", "app", "src", "test", "java", "com", "barpos",
                                                       "InstallQrExportTest.kt"), encoding="utf-8").read():
        raise SystemExit("QR-koden peger ikke på samme fil som siden. Kør InstallQrExportTest igen.")
    html = PAGE.replace("__QR__", qr).replace("__SHORT__", SHORT)
    out = os.path.join(HERE, "Hent-Bar-POS.html")
    open(out, "w", encoding="utf-8").write(html)
    print("skrevet:", out, f"({os.path.getsize(out) // 1024} KB)")


if __name__ == "__main__":
    main()
