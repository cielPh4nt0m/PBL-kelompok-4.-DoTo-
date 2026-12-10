package id.ac.polinema;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class ForgotPasswordDotoTest {

    @Test
    public void testEmailValidation() {
        assertTrue(ForgotPasswordDoto.isValidEmail("hamas@gmail.com"));
        assertTrue(ForgotPasswordDoto.isValidEmail("  user.name-1@polinema.ac.id  "));
        assertFalse(ForgotPasswordDoto.isValidEmail(null));
        assertFalse(ForgotPasswordDoto.isValidEmail(""));
        assertFalse(ForgotPasswordDoto.isValidEmail("tanpa-at.com"));
        assertFalse(ForgotPasswordDoto.isValidEmail("nama@domain"));
    }

    @Test
    public void testGenerateOtpProducesSixDigits() {
        for (int i = 0; i < 20; i++) {
            String otp = ForgotPasswordDoto.generateOtp();
            assertEquals(6, otp.length());
            assertTrue(otp.matches("\\d{6}"));
        }
    }

    @Test
    public void testOtpValidation() {
        assertNotNull(ForgotPasswordDoto.validateOtpInput("", "123456"));
        assertNotNull(ForgotPasswordDoto.validateOtpInput("123", "123456"));
        assertNotNull(ForgotPasswordDoto.validateOtpInput("654321", "123456"));
        assertNotNull(ForgotPasswordDoto.validateOtpInput("123456", null));
        assertNull(ForgotPasswordDoto.validateOtpInput("123456", "123456"));
        assertNull(ForgotPasswordDoto.validateOtpInput(" 123456 ", "123456"));
    }

    @Test
    public void testNewPasswordValidation() {
        assertNotNull(ForgotPasswordDoto.validateNewPassword("", "", "oldpass"));
        assertNotNull(ForgotPasswordDoto.validateNewPassword("12345", "12345", "oldpass"));
        assertNotNull(ForgotPasswordDoto.validateNewPassword("newpass1", "newpass2", "oldpass"));
        assertNotNull(ForgotPasswordDoto.validateNewPassword("oldpass", "oldpass", "oldpass"));
        assertNull(ForgotPasswordDoto.validateNewPassword("newpass1", "newpass1", "oldpass"));
    }

    @Test
    public void testSha256HashComparison() {
        String h1 = ForgotPasswordDoto.sha256Hex("rahasia123");
        String h2 = ForgotPasswordDoto.sha256Hex("rahasia123");
        String h3 = ForgotPasswordDoto.sha256Hex("rahasia456");
        assertEquals(64, h1.length());
        assertEquals(h1, h2);
        assertNotEquals(h1, h3);
    }
}
