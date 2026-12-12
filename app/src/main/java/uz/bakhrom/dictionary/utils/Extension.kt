package uz.bakhrom.dictionary.utils

import android.content.Context
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import androidx.core.content.ContextCompat
import uz.bakhrom.dictionary.R

/** Colours the part of the text that matches the search [query] (matched from the start). */
fun String.highlighted(query: String, context: Context): CharSequence {
    if (query.isEmpty() || !startsWith(query, ignoreCase = true)) return this
    return SpannableString(this).apply {
        setSpan(
            ForegroundColorSpan(ContextCompat.getColor(context, R.color.primary)),
            0, query.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
        setSpan(StyleSpan(Typeface.BOLD), 0, query.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
}

/** Turns the dictionary's grammar code, e.g. "[ C or U ]", into words. */
fun String.countabilityLabel(): String =
    trim().removePrefix("[").removeSuffix("]")
        .split(" ").filter { it.isNotBlank() }
        .joinToString(" ") {
            when (it) {
                "C" -> "countable"
                "U" -> "uncountable"
                "S" -> "singular"
                else -> it
            }
        }
