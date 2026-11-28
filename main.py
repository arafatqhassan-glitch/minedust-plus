from kivy.app import App
from kivy.clock import Clock

GAME_URL = "https://arafatqhassan-glitch.github.io/minedust/"


class MineDustPlus(App):
    def on_start(self):
        Clock.schedule_once(lambda _dt: self.open_game(), 0.4)

    def open_game(self):
        try:
            from jnius import autoclass
            from android.runnable import run_on_ui_thread

            PythonActivity = autoclass("org.kivy.android.PythonActivity")
            WebView = autoclass("android.webkit.WebView")
            WebViewClient = autoclass("android.webkit.WebViewClient")
            WebChromeClient = autoclass("android.webkit.WebChromeClient")
            LayoutParams = autoclass("android.view.ViewGroup$LayoutParams")
            WindowManager = autoclass("android.view.WindowManager")
            ActivityInfo = autoclass("android.content.pm.ActivityInfo")

            @run_on_ui_thread
            def show_webview():
                activity = PythonActivity.mActivity
                activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
                activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
                webview = WebView(activity)
                settings = webview.getSettings()
                settings.setJavaScriptEnabled(True)
                settings.setDomStorageEnabled(True)
                settings.setDatabaseEnabled(True)
                settings.setMediaPlaybackRequiresUserGesture(False)
                webview.setWebViewClient(WebViewClient())
                webview.setWebChromeClient(WebChromeClient())
                webview.setOverScrollMode(2)
                webview.loadUrl(GAME_URL)
                activity.setContentView(webview, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT))
                self.webview = webview

            show_webview()
        except Exception as exc:
            print("MineDust WebView startup failed:", exc)

    def on_pause(self):
        return True


if __name__ == "__main__":
    MineDustPlus().run()
