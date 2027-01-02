package com.autoku.app

const val PRELUDE_LOG =
    "if(typeof log==='undefined'){window.log=function(p,l){AutoKu.log(String(p),String(l===undefined?'info':l))}}" +
    "if(typeof simpan==='undefined'){window.simpan=function(k,v){AutoKu.simpan(String(k),String(v))}}" +
    "if(typeof ambil==='undefined'){window.ambil=function(k){return String(AutoKu.ambil(String(k)))}}"
