package com.atlas.keyboard

import android.text.InputType
import android.view.inputmethod.EditorInfo
import java.util.Locale

/** Which letters the field asks to be capitals. */
enum class Capitals {
    None, Sentences, Words, Letters;

    /** A whole word as the field asks for it. Sentence capitals depend on the sentence, so they are left to the caller. */
    fun word(word: String): String = when (this) {
        Words -> word.replaceFirstChar { it.titlecase(Locale.UK) }
        Letters -> word.uppercase(Locale.UK)
        else -> word
    }

    /**
     * Typed [text] after [before], which may be several keys that arrived together.
     * One press of Shift ([shifted]) gives lowercase where the first capital would come.
     */
    fun letter(text: String, before: String, shifted: Boolean): String {
        var previous = before.lastOrNull()
        return buildString {
            text.forEachIndexed { i, c ->
                val capital = this@Capitals == Letters || this@Capitals == Words && startsWord(previous)
                append(when {
                    !capital -> c.toString()
                    shifted && i == 0 -> c.lowercase(Locale.UK)
                    else -> c.uppercase(Locale.UK)
                })
                previous = c
            }
        }
    }

    private fun startsWord(previous: Char?) = previous == null || previous.isWhitespace() || previous in "([{\"“‘"
}

/** What the focused text field allows. */
data class Field(
    /** Swipes and touchpad taps type words. */
    val words: Boolean,
    /** Typed words get suggestions. Nothing is learned unless [learning] is also true. */
    val suggestions: Boolean,
    /** Typing here may teach the keyboard new words. */
    val learning: Boolean,
    /** Two quick spaces after a word become a full stop. */
    val fullStops: Boolean,
    /** A search bar that is empty or fully selected shows starter words. */
    val starters: Boolean,
    /** Which letters become capitals by themselves. */
    val capitals: Capitals,
    /** Typed words may be respelled, and look-alikes such as "were" and "we're" swapped. */
    val corrections: Boolean = false,
    /** A number, phone, date or time field, where letter keys type their Alt character without Alt. */
    val numbers: Boolean = false,
    /** The detail the field asks for, such as an email address, which the strip offers from Your details. */
    val detail: Details.Kind? = null,
    /** Your details are offered once you start typing one, though the field does not ask for it. */
    val typedDetails: Boolean = false,
) {
    companion object {
        val None = Field(words = false, suggestions = false, learning = false, fullStops = false, starters = false,
            capitals = Capitals.None)

        fun of(inputType: Int, imeOptions: Int, hint: CharSequence? = null): Field {
            val detail = Details.kind(inputType, hint)
            when (inputType and InputType.TYPE_MASK_CLASS) {
                InputType.TYPE_CLASS_TEXT -> {}
                InputType.TYPE_CLASS_NUMBER, InputType.TYPE_CLASS_PHONE, InputType.TYPE_CLASS_DATETIME ->
                    return None.copy(numbers = true, detail = detail)
                else -> return None.copy(detail = detail)
            }
            val variation = inputType and InputType.TYPE_MASK_VARIATION
            val password = variation == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            val url = variation == InputType.TYPE_TEXT_VARIATION_URI
            // A plain text field whose hint asks for an email address gets the same care as an email field.
            val email = variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
                || variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS || detail == Details.Kind.Email
            val address = url || email
            val private = imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING != 0
            // A search box that narrows a list, where words are often app or contact names.
            val filter = variation == InputType.TYPE_TEXT_VARIATION_FILTER
            val noSuggestions = inputType and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS != 0
            // Browsers often give search bars the URL type.
            val search = url && !noSuggestions
            val capitals = when {
                password || address -> Capitals.None
                inputType and InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS != 0 -> Capitals.Letters
                inputType and InputType.TYPE_TEXT_FLAG_CAP_WORDS != 0 -> Capitals.Words
                inputType and InputType.TYPE_TEXT_FLAG_CAP_SENTENCES != 0 -> Capitals.Sentences
                else -> Capitals.None
            }
            return Field(words = !password, suggestions = !password && !email && (!url || search) && !noSuggestions,
                learning = !password && !address && !private && !filter && !noSuggestions,
                fullStops = !password && !address && !filter, starters = search, capitals = capitals,
                corrections = !password && !address && !filter && !noSuggestions, detail = detail,
                typedDetails = !password && detail == null)
        }
    }
}
