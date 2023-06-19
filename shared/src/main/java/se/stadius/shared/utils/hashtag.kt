package se.stadius.shared.utils

import java.util.regex.Matcher
import java.util.regex.Pattern

fun String.findHashtags() : MutableList<String> {
    // Code based on https://kotlinlang.org/docs/extensions.html
    val pattern : Pattern = Pattern.compile("(#[a-zA-Z0-9ğüşöçıİĞÜŞÖÇ]{2,50}\\b)")
    val mat: Matcher = pattern.matcher(this)
    val strs: MutableList<String> = ArrayList()
    while (mat.find()) {
        strs.add(mat.group(1)!!)
    }
    return strs

}