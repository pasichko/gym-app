package gymapp.util;

import com.epam.gymapp.util.Utils;
import org.junit.jupiter.api.RepeatedTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UtilsTest {

    @RepeatedTest(10)
    void testGeneratePasswordLength() {
        String password = Utils.generatePassword();
        assertEquals(10, password.length());
    }

    @RepeatedTest(10)
    void testGeneratePasswordCharacters() {
        String password = Utils.generatePassword();
        String allowedChars = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        for (char c : password.toCharArray()) {
            assertTrue(allowedChars.indexOf(c) >= 0);
        }
    }

}
