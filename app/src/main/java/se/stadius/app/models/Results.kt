package se.stadius.app.models

class Results<T : Any> {
    var data : MutableList<T> = mutableListOf();
    var types: MutableList<String> = mutableListOf()
}