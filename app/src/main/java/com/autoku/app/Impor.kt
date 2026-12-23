package com.autoku.app

fun sesuaikanHeader(kode: String): String {
    val re = Regex("^(\\s*//\\s*@(?:match|include)\\s+)(\\S+)\\s*$")
    return kode.lines().joinToString("\n") { l ->
        val m = re.find(l)
        if (m == null) {
            l
        } else {
            val v = m.groupValues[2]
            if (v.startsWith("web:") || v.startsWith("app:")) {
                l
            } else {
                m.groupValues[1].replace("@include", "@match") + "web:" + v.replace(Regex("^(\\*|https?)://"), "")
            }
        }
    }
}
