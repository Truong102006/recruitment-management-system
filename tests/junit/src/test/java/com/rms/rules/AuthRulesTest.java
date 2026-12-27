package com.rms.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AuthRulesTest {
    private String check(String email, String password, String name, String role, String status, boolean verified) {
        return AuthRules.validate(email, password, name, role, status, verified);
    }
    @Test @DisplayName("UTCID01: normalize email and accept 8-character password") void utc01() { assertEquals("user@mail.com", check("\uFEFFUser@Mail.COM\u00a0","Abc12345","Name","CANDIDATE","ACTIVE",true)); assertEquals("user@mail.com",check("  User@Mail.COM ","Abc12345","Name","CANDIDATE","ACTIVE",true)); }
    @Test @DisplayName("UTCID02: invalid email") void utc02() { assertThrows(IllegalArgumentException.class, () -> check("a".repeat(250)+"@b.co","password10","Name","CANDIDATE","ACTIVE",true)); assertThrows(IllegalArgumentException.class, () -> check("invalid","password10","Name","CANDIDATE","ACTIVE",true)); }
    @Test @DisplayName("UTCID03: seven-character password") void utc03() { assertThrows(IllegalArgumentException.class, () -> check("a@b.com","1234567","Name","CANDIDATE","ACTIVE",true)); }
    @Test @DisplayName("UTCID04: 73 UTF-8 bytes") void utc04() { assertThrows(IllegalArgumentException.class, () -> check("a@b.com","x".repeat(73),"Name","CANDIDATE","ACTIVE",true)); }
    @Test @DisplayName("UTCID05: disallowed public roles") void utc05() { for(String role:new String[]{"ADMIN","INTERVIEWER"}) assertThrows(IllegalArgumentException.class, () -> check("a@b.com","password10","Name",role,"ACTIVE",true)); }
    @Test @DisplayName("UTCID06: locked account") void utc06() { assertThrows(IllegalArgumentException.class, () -> check("a@b.com","password10","Name","CANDIDATE","LOCKED",true)); }
    @Test @DisplayName("UTCID07: unverified account") void utc07() { assertThrows(IllegalArgumentException.class, () -> check("a@b.com","password10","Name","CANDIDATE","ACTIVE",false)); }
    @Test @DisplayName("UTCID08: whitespace name") void utc08() { assertThrows(IllegalArgumentException.class, () -> check("a@b.com","password10","  ","CANDIDATE","ACTIVE",true)); }
    @Test @DisplayName("UTCID09: 72 UTF-8 bytes") void utc09() { assertDoesNotThrow(() -> check("a@b.com","x".repeat(72),"Name","CANDIDATE","ACTIVE",true)); }
    @Test @DisplayName("UTCID10: preserve leading password space") void utc10() { assertDoesNotThrow(() -> check("a@b.com"," 1234567","Name","CANDIDATE","ACTIVE",true)); }
}
