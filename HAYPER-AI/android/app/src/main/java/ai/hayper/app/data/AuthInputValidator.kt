package ai.hayper.app.data

object AuthInputValidator {
    private val emailPattern = Regex(
        """^[A-Za-z0-9!#$%&'*+/=?^`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^`{|}~-]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,63}$"""
    )

    fun isValidEmail(email: String): Boolean = email.trim().matches(emailPattern)

    // Keep the original password unchanged; only reject short or whitespace-only values.
    fun isValidPassword(password: String): Boolean =
        password.length >= 8 && password.any { !it.isWhitespace() }

    fun passwordsMatch(password: String, confirmation: String): Boolean =
        password.isNotEmpty() && password == confirmation
}
