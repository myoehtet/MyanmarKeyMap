# Myanmar KeyMap v0.3.4 — typing stability

Upload the app directory and replace .github/workflows/build-apk.yml with the included version. Keep the same signing secrets and key from v0.3.3. Do not upload your private signing key. Version code 8, unchanged application ID.

Changes: hold leading U+1031 until a base consonant arrives, batch composing updates, avoid clearing a pending prefix due to delayed selection callbacks, check current editor on suspicious callbacks, support medial-before-base with a leading e, handle repeated pending e. An incomplete e is discarded on a boundary rather than inserted as a stray mark. Physical keyboard only; no accessibility service or Internet permission.

Regression tests (pure Kotlin):
`kotlinc app/src/main/java/com/example/myanmarkeymap/{UnicodeEngine,MyanmarLayout}.kt tests/EngineRegression.kt -include-runtime -d engine-tests.jar && java -jar engine-tests.jar`
21 checks passed locally. Android APK build and device testing are still required. The engine tests do not reproduce Android editor callbacks.
