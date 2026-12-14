package ai.hayper.app.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthInputValidatorTest {
    @Test
    fun acceptsValidEmailAndTrimsOuterWhitespace() {
        assertTrue(AuthInputValidator.isValidEmail("user@example.com"))
        assertTrue(AuthInputValidator.isValidEmail(" user@example.co.in "))
    }

    @Test
    fun rejectsMalformedEmailAddresses() {
        assertFalse(AuthInputValidator.isValidEmail(""))
        assertFalse(AuthInputValidator.isValidEmail("userexample.com"))
        assertFalse(AuthInputValidator.isValidEmail("user@"))
        assertFalse(AuthInputValidator.isValidEmail("user@example"))
    }

    @Test
    fun enforcesMinimumPasswordLength() {
        assertFalse(AuthInputValidator.isValidPassword("short7"))
        assertTrue(AuthInputValidator.isValidPassword("longpass8"))
    }

    @Test
    fun requiresMatchingNonEmptyPasswordConfirmation() {
        assertFalse(AuthInputValidator.passwordsMatch("", ""))
        assertFalse(AuthInputValidator.passwordsMatch("password8", "password9"))
        assertTrue(AuthInputValidator.passwordsMatch("password8", "password8"))
    }
}
