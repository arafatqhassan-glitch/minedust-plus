"""MineDust Plus Windows launcher with a grey launcher UI and live WebView game."""
import json
import os
import urllib.request
from pathlib import Path

import webview

GAME_URL = "https://arafatqhassan-glitch.github.io/minedust/"
DEFAULT_SETTINGS = {
    "zoom": 100,
    "window_size": "1280x720",
    "clear_cache": True,
}


def settings_path():
    base = Path(os.environ.get("APPDATA", str(Path.home())))
    folder = base / "MineDustPlus"
    folder.mkdir(parents=True, exist_ok=True)
    return folder / "settings.json"


def read_settings():
    try:
        data = json.loads(settings_path().read_text(encoding="utf-8"))
        result = dict(DEFAULT_SETTINGS)
        result.update(data)
        result["zoom"] = max(80, min(125, int(result["zoom"])))
        if result["window_size"] not in ("1280x720", "1600x900", "1920x1080"):
            result["window_size"] = "1280x720"
        result["clear_cache"] = bool(result["clear_cache"])
        return result
    except Exception:
        return dict(DEFAULT_SETTINGS)


class LauncherApi:
    def __init__(self, window):
        self.window = window

    def get_settings(self):
        return read_settings()

    def save_settings(self, settings):
        current = dict(DEFAULT_SETTINGS)
        if isinstance(settings, dict):
            current.update(settings)
        current["zoom"] = max(80, min(125, int(current["zoom"])))
        if current["window_size"] not in ("1280x720", "1600x900", "1920x1080"):
            current["window_size"] = "1280x720"
        current["clear_cache"] = bool(current["clear_cache"])
        settings_path().write_text(json.dumps(current, indent=2), encoding="utf-8")
        return {
            "ok": True,
            "message": "Settings saved. Cache preference applies after restarting the client."
        }

    def test_site(self):
        try:
            request = urllib.request.Request(
                GAME_URL,
                headers={"User-Agent": "MineDustPlus-Windows"},
                method="GET",
            )
            with urllib.request.urlopen(request, timeout=12) as response:
                return {
                    "ok": 200 <= response.status < 400,
                    "message": "MineDust website is reachable (HTTP %s)." % response.status,
                }
        except Exception as exc:
            return {"ok": False, "message": "Could not reach MineDust: %s" % exc}

    def play_game(self):
        size = read_settings()["window_size"]
        width, height = (int(part) for part in size.split("x"))
        try:
            self.window.resize(width, height)
        except Exception:
            pass
        self.window.load_url(GAME_URL)
        return {"ok": True}


HTML = r"""<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>MineDust Plus</title>
<style>
:root{color-scheme:dark;--bg:#202124;--panel:#292b2f;--panel2:#32353a;--line:#45484e;--text:#f1f2f4;--muted:#aeb2ba;--accent:#d5d8dd}
*{box-sizing:border-box}body{margin:0;background:radial-gradient(ellipse at 48% 30%,#34373d 0,#24262a 48%,#1b1c1f 100%);color:var(--text);font:15px "Segoe UI",Arial,sans-serif;min-height:100vh}
.top{height:76px;padding:0 34px;display:flex;align-items:center;justify-content:space-between;border-bottom:1px solid #ffffff10;background:#1c1d20a8}
.brand{display:flex;align-items:center;gap:13px;font-size:18px;font-weight:650;letter-spacing:.3px}.mark{width:32px;height:32px;border-radius:9px;background:#bfc3c9;color:#25272a;display:grid;place-items:center;font-weight:900}
.settings-btn{border:1px solid var(--line);background:#303237;color:#e9eaed;padding:11px 17px;border-radius:11px;font-size:14px;cursor:pointer}.settings-btn:hover,.secondary:hover{background:#3a3d43}
main{height:calc(100vh - 76px);min-height:480px;display:flex;flex-direction:column;align-items:center;justify-content:center;padding:36px 28px 110px;position:relative}
.hero{text-align:center;max-width:640px}.eyebrow{font-size:12px;letter-spacing:3px;text-transform:uppercase;color:#b5b8bf;margin-bottom:20px}
h1{font-size:clamp(38px,6vw,68px);font-weight:700;letter-spacing:-2px;margin:0 0 15px}h1 span{color:#bfc3ca}
.desc{color:#b0b4bc;font-size:16px;line-height:1.7;margin:0 auto;max-width:520px}
.status{margin-top:28px;color:#9297a0;font-size:13px;min-height:20px}
.footer{position:absolute;bottom:34px;right:36px;left:36px;display:flex;align-items:center;justify-content:flex-end;gap:13px}
.secondary{background:#303237;border:1px solid #50535a;color:#e1e3e7;border-radius:13px;padding:16px 20px;min-height:56px;font-weight:600;cursor:pointer}
.play{display:flex;align-items:center;gap:12px;background:#d0d3d8;color:#202226;border:0;border-radius:14px;padding:16px 25px;font-weight:750;font-size:16px;min-height:60px;cursor:pointer;box-shadow:0 8px 25px #0004}
.play:hover{background:#e1e3e7;transform:translateY(-1px)}.play .arrow{font-size:22px}
.overlay{position:fixed;inset:0;background:#0009;display:none;align-items:center;justify-content:center;padding:22px;z-index:5}.overlay.show{display:flex}
.modal{width:min(520px,100%);background:#292b30;border:1px solid #4a4d54;border-radius:18px;padding:25px;box-shadow:0 22px 70px #0008}
.modal-head{display:flex;justify-content:space-between;align-items:center;margin-bottom:22px}.modal h2{font-size:23px;margin:0}.close{background:transparent;border:0;color:#c5c8ce;font-size:25px;cursor:pointer}
.setting{padding:15px 0;border-top:1px solid #41444a}.setting label{display:flex;justify-content:space-between;gap:15px;font-weight:600}.help{color:#a9adb5;font-size:12px;line-height:1.5;margin:8px 0 0}
input[type=range]{width:100%;margin:16px 0 0;accent-color:#d0d3d8}select{margin-top:12px;width:100%;padding:11px;background:#202226;color:#f0f1f3;border:1px solid #4b4e55;border-radius:9px}
.checkrow{display:flex;align-items:center;gap:10px;margin-top:13px;color:#e1e3e7}.checkrow input{accent-color:#d0d3d8;width:17px;height:17px}
.save{width:100%;margin-top:18px;padding:14px;border:0;border-radius:11px;background:#d0d3d8;color:#202226;font-weight:750;font-size:15px;cursor:pointer}
@media(max-width:560px){.top{padding:0 18px}.footer{left:18px;right:18px;bottom:20px}.secondary{padding:13px 14px}.play{padding:14px 18px}main{padding-bottom:95px}.brand{font-size:16px}}
</style>
</head>
<body>
<header class="top">
  <div class="brand"><div class="mark">M</div> MineDust <span style="color:#aeb2ba">Plus</span></div>
  <button class="settings-btn" onclick="openSettings()">⚙ Settings</button>
</header>
<main>
  <section class="hero">
    <div class="eyebrow">Your game. Your world.</div>
    <h1>MineDust <span>Plus</span></h1>
    <p class="desc">A simple desktop launcher for the live MineDust experience.<br>Press Play when you're ready to jump in.</p>
    <div class="status" id="status">Ready to launch</div>
  </section>
  <div class="footer">
    <button class="secondary" onclick="testSite()">Test MineDust Plus</button>
    <button class="play" onclick="playGame()"><span class="arrow">▶</span> Play</button>
  </div>
</main>
<div class="overlay" id="overlay" onclick="if(event.target===this)closeSettings()">
  <section class="modal">
    <div class="modal-head"><h2>Settings</h2><button class="close" onclick="closeSettings()">×</button></div>
    <div class="setting">
      <label for="zoom">WebView zoom <span id="zoomValue">100%</span></label>
      <input id="zoom" type="range" min="80" max="125" step="5" value="100" oninput="document.getElementById("zoomValue").textContent=this.value+'%'">
      <p class="help">Adjusts the game's page scale inside the WebView.</p>
    </div>
    <div class="setting">
      <label for="windowSize">Game window size</label>
      <select id="windowSize">
        <option value="1280x720">1280 × 720 — recommended</option>
        <option value="1600x900">1600 × 900</option>
        <option value="1920x1080">1920 × 1080</option>
      </select>
      <p class="help">Network streaming speed cannot be increased by the client setting; it depends on your internet connection and the game server. Use Test MineDust Plus to check reachability.</p>
    </div>
    <div class="setting">
      <label>Cache behavior</label>
      <label class="checkrow"><input id="clearCache" type="checkbox"> Clear browser cache on each launch</label>
      <p class="help">Applies after restarting the client. Clearing cache may make the first load take longer.</p>
    </div>
    <button class="save" onclick="saveSettings()">Save settings</button>
  </section>
</div>
<script>
let current={zoom:100,loading:"balanced",clear_cache:true};
const statusEl=document.getElementById("status");
function openSettings(){document.getElementById("overlay").classList.add("show");}
function closeSettings(){document.getElementById("overlay").classList.remove("show");}
function setStatus(text){statusEl.textContent=text;}
async function loadSettings(){
 try{current=await window.pywebview.api.get_settings();document.getElementById("zoom").value=current.zoom;document.getElementById("zoomValue").textContent=current.zoom+"%";document.getElementById("windowSize").value=current.window_size;document.getElementById("clearCache").checked=current.clear_cache;}
 catch(e){}
}
async function saveSettings(){
 current={zoom:Number(document.getElementById("zoom").value),window_size:document.getElementById("windowSize").value,clear_cache:document.getElementById("clearCache").checked};
 try{const r=await window.pywebview.api.save_settings(current);setStatus(r.message);closeSettings();}
 catch(e){setStatus("Could not save settings: "+e);}
}
async function testSite(){
 setStatus("Checking MineDust website…");
 try{const r=await window.pywebview.api.test_site();setStatus(r.message);}
 catch(e){setStatus("Connection test failed.");}
}
async function playGame(){
 setStatus("Launching MineDust…");
 try{await window.pywebview.api.play_game();}
 catch(e){setStatus("Could not launch game: "+e);}
}
window.addEventListener("pywebviewready",loadSettings);
</script>
</body>
</html>"""


def main():
    settings = read_settings()
    api = LauncherApi(None)
    window = webview.create_window(
        "MineDust Plus",
        html=HTML,
        js_api=api,
        width=1100,
        height=700,
        min_size=(760, 500),
        background_color="#24262a",
        text_select=False,
    )
    api.window = window

    def apply_game_zoom():
        try:
            window.evaluate_js(
                "document.documentElement.style.zoom = '%s%%';"
                % read_settings()["zoom"]
            )
        except Exception:
            pass

    def on_loaded():
        # If Play navigated to the game, apply the saved page zoom.
        try:
            if GAME_URL in window.get_current_url():
                apply_game_zoom()
        except Exception:
            pass

    window.events.loaded += on_loaded
    # private_mode prevents old website cache from being reused when enabled.
    webview.start(gui="edgechromium", private_mode=settings["clear_cache"])


if __name__ == "__main__":
    main()
