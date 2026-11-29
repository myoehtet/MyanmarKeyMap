package com.example.myanmarkeymap
fun main() {
    var count = 0
    fun eq(actual: String, expected: String) { check(actual == expected) { "Expected $expected, got $actual" }; count++ }
    val e = UnicodeEngine()
    fun type(keys: String): String {
        e.clear(); val out = StringBuilder()
        for (c in keys) {
            if (!e.accepts(c)) { if(e.hasBase) out.append(e.text()); e.clear(); out.append(c); continue }
            if(e.needsBoundary(c)) { if(e.hasBase) out.append(e.text()); e.clear() }; e.add(c)
        }
        if(e.hasBase) out.append(e.text()); return out.toString()
    }
    e.add('ေ'); eq(e.editorText(), "◌ေ"); e.add('မ'); eq(e.editorText(), "မေ"); e.backspace(); eq(e.editorText(), "◌ေ"); e.backspace(); eq(e.editorText(), "")
    eq(type("ေမေမ"), "မေမေ"); eq(type("ေဖေဖ"), "ဖေဖေ"); eq(type("ေနေန"), "နေနေ"); eq(type("ေကေက"), "ကေကေ"); eq(type("ေကျာင်း"), "ကျောင်း"); eq(type("ေကြွး"), "ကြွေး"); eq(type("ြမို့"), "မြို့"); eq(type("ေမ ေမ"), "မေ မေ"); eq(type("ေေမ"), "မေ"); eq(type("ေမေ"), "မေ"); eq(type("စက္ကူ"), "စက္ကူ"); eq(type("၁၂၃"), "၁၂၃")
    println("$count checks passed")
}
