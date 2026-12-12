import os, sys, subprocess, pathlib, zipfile, shutil, json, re, xml.etree.ElementTree as ET
from PIL import Image, ImageDraw, ImageFont
ROOT=pathlib.Path(__file__).resolve().parent
SDK=pathlib.Path(os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT") or "/usr/local/lib/android/sdk")
def ver(p): return tuple(map(int,re.findall(r"\d+",p.name)))
platforms=sorted((p for p in (SDK/"platforms").glob("android-*") if (p/"android.jar").exists() and re.fullmatch(r"android-\d+",p.name) and ver(p)>=(34,)),key=ver)
if not platforms: raise RuntimeError("Android SDK platform 34+ missing")
jar=platforms[-1]/"android.jar"
tools=sorted((p for p in (SDK/"build-tools").iterdir() if (p/"aapt2").is_file() and (p/"d8").is_file() and (p/"apksigner").is_file()),key=ver)[-1]
print("Using", jar, tools, flush=True)
out=ROOT/"dist"; out.mkdir(exist_ok=True)
work=ROOT/"work"; work.mkdir(exist_ok=True)
def run(*args): subprocess.run([str(a) for a in args],check=True)
classes=work/"classes"; classes.mkdir(exist_ok=True)
run("javac","--release","8","-classpath",jar,"-d",classes,ROOT/"LauncherActivity.java")
dex=work/"dex"; dex.mkdir(exist_ok=True)
run(tools/"d8","--lib",jar,"--min-api","23","--output",dex,*classes.rglob("*.class"))
key=work/"launcher.jks"
if not key.exists():
    run("keytool","-genkeypair","-keystore",key,"-storepass","android","-keypass","android","-alias","anderoid","-keyalg","RSA","-keysize","2048","-validity","10000","-dname","CN=Anderoid Kodi Launchers")
logo=Image.open(ROOT.parent/"app/src/main/res/drawable-nodpi/anderoid_banner.png").convert("RGBA")
def font(size):
    for p in ("/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf","/usr/share/fonts/truetype/liberation2/LiberationSerif-Bold.ttf"):
        if pathlib.Path(p).exists(): return ImageFont.truetype(p,size)
    return ImageFont.load_default(size=size)
def art(route,res):
    from PIL import ImageOps
    dest=res/"drawable-nodpi"; dest.mkdir(parents=True,exist_ok=True)
    banner=Image.new("RGB",(640,360),"#10090c")
    d=ImageDraw.Draw(banner)
    d.rectangle((7,7,632,352),outline="#9F2637",width=4)
    img=ImageOps.contain(logo,(285,160)); banner.paste(img,((640-img.width)//2,16),img)
    d.line((50,181,590,181),fill="#9F2637",width=2)
    size=39
    while d.textlength(route["label"],font=font(size))>560: size-=1
    d.text((320,244),route["label"],font=font(size),fill="#EAD5BB",anchor="mm")
    d.text((320,307),"ANDEROID  /  CINEMA",font=font(19),fill="#D84B4F",anchor="mm")
    banner.save(dest/"banner.png")
    icon=Image.new("RGB",(192,192),"#10090c"); d=ImageDraw.Draw(icon)
    d.rounded_rectangle((6,6,185,185),radius=14,outline="#9F2637",width=5)
    d.text((96,90),route["mark"],font=font(44),fill="#EAD5BB",anchor="mm")
    d.text((96,152),"CINEMA",font=font(18),fill="#D84B4F",anchor="mm")
    icon.save(dest/"icon.png")
A="{http://schemas.android.com/apk/res/android}"
ET.register_namespace("android",A[1:-1])
for route in json.loads((ROOT/"routes.json").read_text()):
    pkg="org.anderoid.cinema.shortcuts."+route["id"]
    folder=work/route["id"]; folder.mkdir(exist_ok=True)
    res=folder/"res"; art(route,res)
    manifest=ET.Element("manifest",{"package":pkg,A+"versionCode":"1",A+"versionName":"1.0"})
    ET.SubElement(manifest,"uses-sdk",{A+"minSdkVersion":"23",A+"targetSdkVersion":"34"})
    ET.SubElement(manifest,"uses-permission",{A+"name":"android.permission.INTERNET"})
    ET.SubElement(manifest,"uses-feature",{A+"name":"android.hardware.touchscreen",A+"required":"false"})
    ET.SubElement(manifest,"uses-feature",{A+"name":"android.software.leanback",A+"required":"false"})
    ET.SubElement(ET.SubElement(manifest,"queries"),"package",{A+"name":"org.xbmc.kodi"})
    app=ET.SubElement(manifest,"application",{A+"label":route["label"],A+"icon":"@drawable/icon",A+"banner":"@drawable/banner",A+"allowBackup":"false",A+"theme":"@android:style/Theme.Material.NoActionBar.Translucent"})
    ET.SubElement(app,"meta-data",{A+"name":"anderoid.route",A+"value":route["path"]})
    activity=ET.SubElement(app,"activity",{A+"name":"org.anderoid.launchers.LauncherActivity",A+"exported":"true",A+"excludeFromRecents":"true",A+"theme":"@android:style/Theme.Translucent.NoTitleBar"})
    for category in ("android.intent.category.LAUNCHER","android.intent.category.LEANBACK_LAUNCHER"):
        flt=ET.SubElement(activity,"intent-filter"); ET.SubElement(flt,"action",{A+"name":"android.intent.action.MAIN"}); ET.SubElement(flt,"category",{A+"name":category})
    # Use a public framework theme.
    app.set(A+"theme","@android:style/Theme.Translucent.NoTitleBar")
    ET.ElementTree(manifest).write(folder/"AndroidManifest.xml",encoding="utf-8",xml_declaration=True)
    compiled=folder/"res.zip"; raw=folder/"raw.apk"; aligned=folder/"aligned.apk"
    run(tools/"aapt2","compile","--dir",res,"-o",compiled)
    run(tools/"aapt2","link","-I",jar,"--manifest",folder/"AndroidManifest.xml","-o",raw,compiled)
    with zipfile.ZipFile(raw,"a",zipfile.ZIP_DEFLATED) as z: z.write(dex/"classes.dex","classes.dex")
    run(tools/"zipalign","-f","4",raw,aligned)
    apk=out/(route["id"]+".apk")
    run(tools/"apksigner","sign","--ks",key,"--ks-pass","pass:android","--key-pass","pass:android","--out",apk,aligned)
    run(tools/"apksigner","verify",apk)
    print("Built",pkg,apk,flush=True)
