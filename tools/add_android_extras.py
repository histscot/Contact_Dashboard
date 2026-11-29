"""Add the home-screen widget and app-icon shortcuts to the generated Android project.

Run after `npx cap add android` (the android/ folder is generated in CI, not committed):
  python3 tools/add_android_extras.py
Copies android-extras/ over android/ and registers the widget + shortcuts in the manifest.
"""
import pathlib, re, shutil, sys

root = pathlib.Path(__file__).resolve().parent.parent
src, dst = root / "android-extras", root / "android"
if not (dst / "app/src/main/AndroidManifest.xml").exists():
    sys.exit("android/ project not found - run `npx cap add android` first")

for f in src.rglob("*"):
    if f.is_file():
        out = dst / f.relative_to(src)
        out.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(f, out)
        print("copied", out.relative_to(root))

mf = dst / "app/src/main/AndroidManifest.xml"
xml = mf.read_text()

receiver = """
        <receiver android:name=".GimmickWidget" android:exported="false" android:label="@string/gw_title">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
            </intent-filter>
            <meta-data android:name="android.appwidget.provider" android:resource="@xml/gimmick_widget_info" />
        </receiver>
"""
if "GimmickWidget" not in xml:
    xml = xml.replace("</application>", receiver + "    </application>", 1)

shortcuts = '\n            <meta-data android:name="android.app.shortcuts" android:resource="@xml/shortcuts" />\n'
if "android.app.shortcuts" not in xml:
    m = re.search(r'<activity\b[^>]*\.MainActivity"[\s\S]*?</activity>', xml)
    if not m:
        sys.exit("MainActivity not found in AndroidManifest.xml")
    block = m.group(0)
    xml = xml.replace(block, block[: -len("</activity>")] + shortcuts.lstrip("\n") + "        </activity>", 1)

if "GimmickWidget" not in xml or "android.app.shortcuts" not in xml:
    sys.exit("manifest patch failed")
mf.write_text(xml)
print("manifest: widget receiver + shortcuts registered")
