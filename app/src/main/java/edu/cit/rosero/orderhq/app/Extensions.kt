package edu.cit.rosero.orderhq.app

import android.content.Context
import android.content.Intent
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import edu.cit.rosero.orderhq.R

// ─── Context extensions ──────────────────────────────────────────────────────

/** Show a short toast without the boilerplate. */
fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

/** Show a long toast without the boilerplate. */
fun Context.showLongToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}

/** Start an Activity using a reified type parameter — no explicit Intent needed. */
inline fun <reified T> Context.navigateTo(block: Intent.() -> Unit = {}) {
    val intent = Intent(this, T::class.java).apply(block)
    startActivity(intent)
}

// ─── Fragment extensions ─────────────────────────────────────────────────────

/** Convenience toast for Fragments — delegates to requireContext(). */
fun Fragment.showToast(message: String) {
    requireContext().showToast(message)
}

/** Start an Activity from a Fragment using a reified type parameter. */
inline fun <reified T> Fragment.navigateTo(block: Intent.() -> Unit = {}) {
    requireContext().navigateTo<T>(block)
}

// ─── EditText extensions ─────────────────────────────────────────────────────

/** Mark a field as invalid: sets error drawable and error message. */
fun EditText.setError(message: String) {
    error = message
    setBackgroundResource(R.drawable.edittext_outline_error)
}

/** Clear a field's error state and restore the normal outline drawable. */
fun EditText.clearError() {
    error = null
    setBackgroundResource(R.drawable.edittext_outline)
}