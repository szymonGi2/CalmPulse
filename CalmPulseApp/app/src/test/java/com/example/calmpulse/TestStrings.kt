package com.example.calmpulse

import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Reads the translations straight from the `strings.xml` files in `res/values` and `res/values-xx`, so JVM tests can check the texts of every
 * language without Android. [name] turns a resource id (what the model classes hold) back into its key.
 */
object TestStrings {
    /** The six languages of the app; "en" is the default (`values/`). */
    val languages = listOf("en", "de", "es", "fr", "pl", "pt")

    private val module = File(".").absoluteFile.let { if (File(it, "src/main").exists()) it else File(it, "app") }
    val resDir = File(module, "src/main/res")

    private fun stringsFile(lang: String) =
        File(resDir, if (lang == "en") "values/strings.xml" else "values-$lang/strings.xml")

    /** key -> text for one language (apostrophe escapes removed, as Android does). */
    fun load(lang: String): Map<String, String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(stringsFile(lang))
        val nodes = doc.getElementsByTagName("string")
        return (0 until nodes.length).map { nodes.item(it) as Element }
            .filter { it.getAttribute("translatable") != "false" }
            .associate { it.getAttribute("name") to it.textContent.replace("\\'", "'").replace("\\\"", "\"") }
    }

    val all: Map<String, Map<String, String>> by lazy { languages.associateWith { load(it) } }

    private val namesById: Map<Int, String> by lazy {
        R.string::class.java.fields.filter { it.type == Int::class.javaPrimitiveType }.associate { it.getInt(null) to it.name }
    }

    fun name(id: Int): String = namesById[id] ?: error("no string with id $id")

    fun text(lang: String, id: Int): String = all.getValue(lang).getValue(name(id))
}
