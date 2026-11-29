"""MineDust Plus Windows desktop launcher.

The game itself is hosted on the live MineDust website. A fresh WebView2
private session is used each time so the launcher does not retain old site
cache between launches.
"""
import webview

GAME_URL = "https://arafatqhassan-glitch.github.io/minedust/"


def main():
    webview.create_window(
        "MineDust Plus",
        GAME_URL,
        width=1280,
        height=720,
        min_size=(800, 450),
        background_color="#000000",
    )
    # WebView2 private mode avoids reusing a persistent browser cache/profile.
    webview.start(gui="edgechromium", private_mode=True)


if __name__ == "__main__":
    main()
