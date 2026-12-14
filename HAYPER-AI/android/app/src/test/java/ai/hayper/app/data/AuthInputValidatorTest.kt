package ai.hayper.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthInputValidatorTest {
    @Test
    fun acceptsValidEmailAndTrimsOuterWhitespace() {
        assertTrue(AuthInputValidator.isValidEmail("user@example.com"))
        assertTrue(AuthInputValidator.isValidEmail(" user+tag@mail.example.co.in "))
    }

    @Test
    fun rejectsMalformedEmailAddressesAndInvalidDomainLabels() {
        listOf(
            "", "userexample.com", "user@", "user@example",
            "user..name@example.com", "user@example..com",
            "user@-example.com", "user@example-.com",
            "user name@example.com"
        ).forEach { assertFalse("Expected invalid email: $it", AuthInputValidator.isValidEmail(it)) }
    }

    @Test
    fun enforcesMinimumPasswordLengthAndRejectsWhitespaceOnlyPasswords() {
        assertFalse(AuthInputValidator.isValidPassword("short7"))
        assertFalse(AuthInputValidator.isValidPassword("        "))
        assertTrue(AuthInputValidator.isValidPassword("pass word"))
        assertTrue(AuthInputValidator.isValidPassword("longpass8"))
    }

    @Test
    fun requiresMatchingNonEmptyPasswordConfirmation() {
        assertFalse(AuthInputValidator.passwordsMatch("", ""))
        assertFalse(AuthInputValidator.passwordsMatch("password8", "password9"))
        assertTrue(AuthInputValidator.passwordsMatch("password8", "password8"))
    }
}
