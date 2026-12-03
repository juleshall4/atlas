package com.atlas.keyboard

import android.text.InputType
import android.view.inputmethod.EditorInfo

private const val TEXT = InputType.TYPE_CLASS_TEXT

private fun check(name: String, actual: Any?, expected: Any?) {
    if (actual != expected) throw AssertionError("$name: got $actual, expected $expected")
}

private fun field(inputType: Int, imeOptions: Int = 0) = Field.of(inputType, imeOptions)

fun main() {
    val message = field(TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)
    check("message capitals", message.capitals, Capitals.Sentences)
    check("message learns", message.learning, true)
    check("message corrects", message.corrections, true)
    check("message suggests", message.suggestions, true)
    check("plain text capitals", field(TEXT).capitals, Capitals.None)
    check("message offers typed details", message.typedDetails, true)
    check("password hides typed details", field(TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD).typedDetails, false)
    check("email field offers its own details", field(TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS).typedDetails, false)

    // The strongest capital hint wins.
    check("name capitals", field(TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES).capitals,
        Capitals.Words)
    check("code capitals", field(TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS or InputType.TYPE_TEXT_FLAG_CAP_WORDS).capitals,
        Capitals.Letters)
    check("password ignores capitals",
        field(TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS).capitals, Capitals.None)

    val filter = field(TEXT or InputType.TYPE_TEXT_VARIATION_FILTER)
    check("filter swipes", filter.words, true)
    check("filter suggests", filter.suggestions, true)
    check("filter does not learn", filter.learning, false)
    check("filter does not correct", filter.corrections, false)
    check("filter has no full stops", filter.fullStops, false)

    val quiet = field(TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES)
    check("no suggestions swipes", quiet.words, true)
    check("no suggestions", quiet.suggestions, false)
    check("no suggestions does not learn", quiet.learning, false)
    check("no suggestions does not correct", quiet.corrections, false)
    check("no suggestions keeps full stops", quiet.fullStops, true)
    check("no suggestions keeps capitals", quiet.capitals, Capitals.Sentences)
    check("no suggestions keeps details",
        Field.of(TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, 0, "Email address").detail, Details.Kind.Email)
    // Browsers give address bars the URL type with no suggestions, and search bars the URL type alone.
    check("address bar", field(TEXT or InputType.TYPE_TEXT_VARIATION_URI or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS).suggestions, false)
    check("search bar", field(TEXT or InputType.TYPE_TEXT_VARIATION_URI).starters, true)
    check("private field", field(TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING).learning, false)

    check("number field", field(InputType.TYPE_CLASS_NUMBER).numbers, true)
    check("phone field", field(InputType.TYPE_CLASS_PHONE).numbers, true)
    check("date field", field(InputType.TYPE_CLASS_DATETIME).numbers, true)
    check("text field", message.numbers, false)
    check("number field has no words", field(InputType.TYPE_CLASS_NUMBER).words, false)
    check("phone field keeps details", field(InputType.TYPE_CLASS_PHONE).detail, Details.Kind.Phone)

    check("word capital", Capitals.Words.word("london"), "London")
    check("letter capitals", Capitals.Letters.word("ab12cd"), "AB12CD")
    check("sentence capitals leave words", Capitals.Sentences.word("london"), "london")

    check("first letter of a name", Capitals.Words.letter("j", "", shifted = false), "J")
    check("letter after a space", Capitals.Words.letter("s", "Jo ", shifted = false), "S")
    check("letter after a bracket", Capitals.Words.letter("s", "Jo (", shifted = false), "S")
    check("letter inside a name", Capitals.Words.letter("o", "J", shifted = false), "o")
    check("letter after a hyphen", Capitals.Words.letter("j", "Smith-", shifted = false), "j")
    check("Shift gives lowercase at a word start", Capitals.Words.letter("V", "Ludwig ", shifted = true), "v")
    check("Shift gives a capital inside a word", Capitals.Words.letter("D", "Mc", shifted = true), "D")
    check("code letter", Capitals.Letters.letter("x", "AB", shifted = false), "X")
    check("Shift gives lowercase in a code", Capitals.Letters.letter("X", "AB", shifted = true), "x")
    check("code digit", Capitals.Letters.letter("4", "AB", shifted = false), "4")
    // Keys typed while a swipe is recognised arrive together.
    check("queued name", Capitals.Words.letter("jo smith", "", shifted = false), "Jo Smith")
    check("queued code", Capitals.Letters.letter("ab1", "", shifted = false), "AB1")
    check("queued Shift", Capitals.Words.letter("Van", "Ludwig ", shifted = true), "van")
}
