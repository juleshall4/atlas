package com.atlas.keyboard

import android.content.Context
import android.text.InputType

/** Your details: email addresses and a phone number that the strip offers in form fields that ask for them. */
object Details {
    enum class Kind { Email, Phone }

    /** With [autosuggestions] off, the strip offers none of them anywhere. */
    class Saved(val emails: List<String>, val phone: String, val autosuggestions: Boolean = true) {
        fun values(kind: Kind) = if (!autosuggestions) emptyList() else when (kind) {
            Kind.Email -> emails
            Kind.Phone -> listOf(phone)
        }.filter { it.isNotEmpty() }
    }

    const val MAX_EMAILS = 3
    /** The longest an email address can be. */
    const val MAX_LENGTH = 254

    /**
     * What a field asks for, from its input type, or else from its hint, such as "Email address". Null when it is not
     * clear, because a wrong suggestion is worse than none.
     */
    fun kind(inputType: Int, hint: CharSequence?): Kind? {
        val type = inputType and InputType.TYPE_MASK_CLASS
        if (type == InputType.TYPE_CLASS_PHONE) return Kind.Phone
        if (type != InputType.TYPE_CLASS_TEXT) return null
        val words = hint?.toString()?.lowercase()?.replace(Regex("[^a-z]+"), " ")?.trim().orEmpty()
        when (inputType and InputType.TYPE_MASK_VARIATION) {
            InputType.TYPE_TEXT_VARIATION_PASSWORD, InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD -> return null
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS -> return Kind.Email
        }
        return when {
            words.isEmpty() -> null
            // The whole hint must ask for the detail: "Email subject" is not an email address.
            Regex("^(your )?(email|e mail)( address)?$").matches(words) -> Kind.Email
            Regex("^(your )?(mobile|phone|telephone|mobile phone)( number| no)?$").matches(words) -> Kind.Phone
            else -> null
        }
    }

    /** The values that finish what is already in the field. An empty field gets them all. */
    fun matches(values: List<String>, before: String) =
        values.filter { it.length > before.length && it.startsWith(before, ignoreCase = true) }

    /** A detail started in an ordinary text field: the [length] typed of it and the [values] it starts. */
    class Typed(val length: Int, val values: List<String>)

    /**
     * The detail that [before], the text up to the cursor, ends with the start of. It must be typed exactly, apart from
     * case, and must be more than the start of a word ([startsWord]), so "jule" does not offer jules@example.com.
     */
    fun typed(saved: Saved, before: String, startsWord: (String) -> Boolean): Typed? {
        if (!saved.autosuggestions) return null
        phone(saved.phone, before)?.let { return it }
        val start = before.takeLastWhile { !it.isWhitespace() && it !in OPENING }
        if (start.length < 2) return null
        val emails = saved.emails.filter { it.length > start.length && it.startsWith(start, ignoreCase = true) }
        if (emails.isEmpty()) return null
        // "@", digits and dots never appear in a word, so the address is clear before the word list rules it in.
        val word = start.all { it.isLetter() || it == '\'' || it == '’' }
        return if (!word || !startsWord(start)) Typed(start.length, emails) else null
    }

    /** At least [PHONE_DIGITS] digits of the number. Spaces, dashes, dots and brackets do not count. */
    private fun phone(phone: String, before: String): Typed? {
        if (phone.isEmpty() || before.lastOrNull()?.isDigit() != true) return null
        val typed = before.takeLastWhile { it.isDigit() || it in " +-.()" }.trimStart { it == ' ' || it == '-' || it == '.' || it == ')' }
        val previous = before.getOrNull(before.length - typed.length - 1)
        if (previous != null && !previous.isWhitespace() && previous !in OPENING) return null
        val digits = numberPart(typed)
        val number = numberPart(phone)
        if (digits.count { it.isDigit() } < PHONE_DIGITS || number.length <= digits.length || !number.startsWith(digits)) return null
        return Typed(typed.length, listOf(phone))
    }

    private fun numberPart(text: String) = text.filter { it.isDigit() || it == '+' }

    private const val PHONE_DIGITS = 4
    private const val OPENING = "(<[\"“‘"

    fun saved(context: Context): Saved {
        val preferences = preferences(context)
        return Saved(preferences.getString(EMAILS, "").orEmpty().split("\n").filter { it.isNotEmpty() },
            preferences.getString(PHONE, "").orEmpty(), preferences.getBoolean(AUTOSUGGESTIONS, true))
    }

    fun save(context: Context, details: Saved) {
        val emails = details.emails.map(::clean).filter { it.isNotEmpty() }.distinct()
        require(emails.size <= MAX_EMAILS) { "You can add up to $MAX_EMAILS email addresses" }
        preferences(context).edit()
            .putString(EMAILS, emails.joinToString("\n"))
            .putString(PHONE, clean(details.phone))
            .putBoolean(AUTOSUGGESTIONS, details.autosuggestions)
            .apply()
    }

    private fun clean(value: String) = value.replace(Regex("\\s+"), " ").trim().take(MAX_LENGTH)

    // Kept apart from the typing settings and the learned words, so a words export never holds them.
    private fun preferences(context: Context) = context.getSharedPreferences("details", Context.MODE_PRIVATE)

    private const val EMAILS = "emails"
    private const val PHONE = "phone"
    private const val AUTOSUGGESTIONS = "autosuggestions"
}
