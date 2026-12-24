package vn.rms.api.identity;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import vn.rms.core.identity.IdentityAuthException;

class IdentityInputRulesTest {
    @Test
    void emailTrimsUnicodeAndChecksLength() {
        assertEquals("a@b.co", IdentityInputRules.email("\uFEFF A@B.co\u00a0"));
        assertEquals(254, IdentityInputRules.email("a".repeat(249) + "@b.co").length());
        for (String email : new String[] {null, "bad", "a".repeat(250) + "@b.co"}) {
            assertThrows(IdentityAuthException.class, () -> IdentityInputRules.email(email));
        }
    }

    @Test
    void fullNameUsesNormalizedCodePoints() {
        assertEquals("Á", IdentityInputRules.fullName(" A\u0301 "));
        assertEquals("😀".repeat(120), IdentityInputRules.fullName("😀".repeat(120)));
        for (String name : new String[] {null, "\uFEFF\u00a0", "😀".repeat(121)}) {
            assertThrows(IdentityAuthException.class, () -> IdentityInputRules.fullName(name));
        }
    }

    @Test
    void passwordKeepsSpacesAndEnforcesByteLimit() {
        IdentityInputRules.password(" 1234567");
        IdentityInputRules.password("ấ".repeat(24));
        for (String value : new String[] {null, "😀".repeat(7), "ấ".repeat(24) + "x"}) {
            assertThrows(IdentityAuthException.class, () -> IdentityInputRules.password(value));
        }
    }
}
