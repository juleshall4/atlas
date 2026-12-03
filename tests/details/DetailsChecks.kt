package com.atlas.keyboard

import android.text.InputType
import com.atlas.keyboard.Details.Kind

private const val TEXT = InputType.TYPE_CLASS_TEXT

private fun check(name: String, actual: Any?, expected: Any?) {
    if (actual != expected) throw AssertionError("$name: got $actual, expected $expected")
}

fun main() {
    check("email type", Details.kind(TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, null), Kind.Email)
    check("web email type", Details.kind(TEXT or InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS, "Username"), Kind.Email)
    check("phone class", Details.kind(InputType.TYPE_CLASS_PHONE, null), Kind.Phone)
    check("email hint", Details.kind(TEXT, "Email address"), Kind.Email)
    check("e-mail hint", Details.kind(TEXT, "E-mail*"), Kind.Email)
    check("mobile hint", Details.kind(TEXT, "Mobile number"), Kind.Phone)
    // A wrong suggestion is worse than none.
    check("email subject hint", Details.kind(TEXT, "Email subject"), null)
    check("mobile carrier hint", Details.kind(TEXT, "Mobile carrier"), null)
    check("username hint", Details.kind(TEXT, "Username"), null)
    check("message", Details.kind(TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, "Message"), null)
    check("no hint", Details.kind(TEXT, null), null)
    check("name field", Details.kind(TEXT or InputType.TYPE_TEXT_VARIATION_PERSON_NAME, "First name"), null)
    check("name hint", Details.kind(TEXT, "Full name"), null)
    check("password with email hint", Details.kind(TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD, "Email password"), null)
    check("number", Details.kind(InputType.TYPE_CLASS_NUMBER, "Phone"), null)

    val emails = listOf("jo@work.com", "jo@home.org", "post@jo.dev")
    check("empty field offers all", Details.matches(emails, ""), emails)
    check("prefix narrows", Details.matches(emails, "jo@h"), listOf("jo@home.org"))
    check("case does not matter", Details.matches(emails, "JO@W"), listOf("jo@work.com"))
    check("finished value is not offered", Details.matches(emails, "post@jo.dev"), emptyList<String>())
    check("other text matches nothing", Details.matches(emails, "x"), emptyList<String>())

    val saved = Details.Saved(emails, "")
    check("emails offered", saved.values(Kind.Email), emails)
    check("empty phone offers nothing", saved.values(Kind.Phone), emptyList<String>())

    // Typed in any field: offered once it cannot be the start of a word, and only when typed exactly.
    val mine = Details.Saved(listOf("juleshall@example.com", "jo.smith@work.com"), "07700 900123")
    val wordStarts = setOf("j", "ju", "jul", "jule", "jules", "jo")
    fun typed(before: String) = Details.typed(mine, before) { prefix -> prefix.lowercase() in wordStarts }?.let { it.length to it.values }
    check("word start offers nothing", typed("hi jule"), null)
    check("whole word offers nothing", typed("jules"), null)
    check("past any word", typed("mail juleshal"), 8 to listOf("juleshall@example.com"))
    check("capital start", typed("Juleshal"), 8 to listOf("juleshall@example.com"))
    check("typo offers nothing", typed("jlehall"), null)
    check("letters after a word offer nothing", typed("xjuleshal"), null)
    check("dot is not a word", typed("jo."), 3 to listOf("jo.smith@work.com"))
    check("at sign is not a word", typed("juleshall@"), 10 to listOf("juleshall@example.com"))
    check("in brackets", typed("(juleshal"), 8 to listOf("juleshall@example.com"))
    check("one letter offers nothing", typed("x j"), null)
    check("finished address offers nothing", typed("juleshall@example.com"), null)
    check("phone after four digits", typed("call 0770"), 4 to listOf("07700 900123"))
    check("phone with spacing", typed("call 07700 9"), 7 to listOf("07700 900123"))
    check("phone with dashes", typed("077-009"), 7 to listOf("07700 900123"))
    check("three digits offer nothing", typed("call 077"), null)
    check("other number offers nothing", typed("call 0780"), null)
    check("digits inside a word offer nothing", typed("abc0770"), null)
    check("finished number offers nothing", typed("0770090012 3"), null)
    check("no phone saved", Details.typed(Details.Saved(emptyList(), ""), "0770") { false }, null)

    // Auto-suggestions off offers your details nowhere, forms included.
    val off = Details.Saved(emails, "07700 900123", autosuggestions = false)
    check("off offers no emails", off.values(Kind.Email), emptyList<String>())
    check("off offers no typed phone", Details.typed(off, "call 0770") { false }, null)
}
