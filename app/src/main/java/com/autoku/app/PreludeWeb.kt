package com.autoku.app

object PreludeWeb {
    const val KODE = """
function bacaWeb(sel) {
  var k = sel
    ? "(function(){var e=document.querySelector(" + JSON.stringify(String(sel)) + ");return e?e.innerText:''})()"
    : "(document.body||document.documentElement).innerText";
  return String(app.jsWeb(k));
}
function htmlWeb() { return String(app.jsWeb("document.documentElement.outerHTML")); }
function jsWeb(k) { return String(app.jsWeb(String(k))); }
function urlWeb() { return String(app.urlWeb()); }
function bukaWeb(u) { app.bukaWeb(String(u)); }
function muatUlangWeb() { app.muatUlangWeb(); }
function log(p, l) { app.log(String(p), String(l === undefined ? "info" : l)); }
function bukaPlutus() { return bukaAutoKu(); }
"""
}
