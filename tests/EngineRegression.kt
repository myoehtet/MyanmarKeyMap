package com.example.myanmarkeymap

fun main() {
    fun type(keys: String): String {
        val e = UnicodeEngine(); val result = StringBuilder()
        fun flush() { result.append(e.editorText()); e.clear() }
        for (k in keys) {
            val c = MyanmarLayout.map(k.lowercaseChar(), k.isUpperCase()) ?: k
            if (!e.accepts(c)) { flush(); result.append(c); continue }
            if (e.needsBoundary(c)) flush()
            e.add(c)
        }
        flush(); return result.toString()
    }
    val cases = listOf(
        "ar ar" to "မေ မေ", "arar" to "မေမေ", "ararar" to "မေမေမေ",
        "auau" to "ကေကေ", "aeae" to "နေနေ", "ata t".replace(" ", "") to "အေအေ",
        "ausmif;" to "ကျောင်း", "aujG;" to "ကြွေး", "rjdkh" to "မြို့", "rjkdh" to "မြို့",
        "puFul" to "စက္ကူ", "oifFabm" to "သင်္ဘော", "1230" to "၁၂၃၀",
        "aj u".replace(" ", "") to "ကြေ", "aa r".replace(" ", "") to "မေ",
        "ar,ar" to "မေ,မေ", "ar ar ar" to "မေ မေ မေ", "a" to "", "a " to " "
    )
    var count=0
    for ((keys, expected) in cases) {
        val actual=type(keys)
        check(actual==expected) { "$keys: $actual != $expected" }
        println("PASS $keys -> $actual"); count++
    }
    val e=UnicodeEngine()
    e.add('ေ'); check(e.editorText().isEmpty()); e.add('မ'); check(e.editorText()=="မေ")
    check(e.backspace()); check(e.editorText().isEmpty()); check(e.backspace()); check(e.isEmpty)
    println("PASS pending prefix and backspace"); count++
    e.add('ေ'); e.add('မ'); check(e.needsBoundary('ေ')); e.clear(); e.add('ေ'); check(e.editorText().isEmpty()); e.add('မ'); check(e.editorText()=="မေ")
    println("PASS repeated pre-vowel boundary"); count++
    println("$count checks passed")
}
