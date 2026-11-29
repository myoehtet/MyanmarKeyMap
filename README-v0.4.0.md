# Myanmar KeyMap 0.4.0 — Dual Mode (experimental)
Upload app/ to repository root on main. Existing signed release workflow and secrets unchanged. Version code 12.

Gboard mode: enable Burmese in Gboard; select Gboard as IME; connect keyboard; Android Settings > System > Keyboard > Physical keyboard > connected keyboard > choose Myanmar3 (KeyMap) for Burmese. Select English (US) for English. Gboard may not process hardware characters through its dictionary or visual-order composer. Test actual Unicode output and a known dictionary shortcut. The layout uses existing Myanmar3 mapping, not Google's proprietary mapping. No automatic IME switching.

Smart mode: select Myanmar KeyMap IME and English (US) physical layout. Optional Settings > Show pending e (experimental) displays dotted-circle e as composing text, replaced by consonant + e. Default off for compatibility; some editors may commit composing text early. Disable if stray dotted circles or incorrect text occur. Existing IME behavior otherwise retained.

No new permissions, no accessibility service. Original icon bytes retained. Local Kotlin smoke checks (8) passed; Android build and device testing not performed.
