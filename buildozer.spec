[app]

title = minedust-plus
package.name = dust
package.domain = org.mine
source.dir = scripts
source.include_exts = py,html,png,jpg,kv,atlas
version = 1.0.0
requirements = python3,kivy,pyjnius
orientation = landscape
fullscreen = 1
android.api = 35
android.minapi = 23
android.ndk = 26c
android.archs = arm64-v8a
android.permissions = INTERNET
android.features = android.hardware.touchscreen
android.allow_backup = True
android.private_storage = True
android.accept_sdk_license = True
# Add assets/logo.png and uncomment to use your custom app icon:
# icon.filename = assets/logo.png

[buildozer]
log_level = 2
warn_on_root = 1
