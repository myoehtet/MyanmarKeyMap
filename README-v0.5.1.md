# myoehtet keymap v0.5.1 — Smart Unicode Only
Based on v0.3.7. Version code 13. No changes to signing or original icon.
Upload app/ to main. The v0.4.0 layout provider is unregistered by the replacement manifest. For clean source, delete app/src/main/java/com/example/myanmarkeymap/LayoutReceiver.kt, app/src/main/res/xml/physical_layouts.xml, app/src/main/res/raw/myanmar3_physical.kcm if present (not required for unregistering).
Use English (US) physical layout for myoehtet keymap IME; select myoehtet keymap through system picker. Ctrl+Space toggles Myanmar/English; Ctrl+Shift+Space switches to Gboard if Android delivers shortcut. Return via system picker.
Automatic pending vowel preview: A displays ◌ေ as composing text, R replaces with မေ. Backspace or normal boundaries cancel incomplete prefixes. Editors that discard composing spans may behave differently; test on device. No accessibility, internet, layout provider or own touchscreen keyboard.
16 Kotlin engine checks passed. Android build and device testing not performed.

App display name changed to myoehtet keymap. Package ID and signing remain unchanged. Windows+Space is an Android system shortcut, device support must be tested.
