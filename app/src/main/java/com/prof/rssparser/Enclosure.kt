package com.prof.rssparser

data class Enclosure(
    var url : String? = null,
    var contentType : String? = null,
    var color: String? = null,
    var length : Long = 0L
)
