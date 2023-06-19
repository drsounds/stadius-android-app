package se.stadius.shared.models

class Results<T : Any> {
    var data : MutableList<T> = mutableListOf();
    var types: MutableList<String> = mutableListOf()
}