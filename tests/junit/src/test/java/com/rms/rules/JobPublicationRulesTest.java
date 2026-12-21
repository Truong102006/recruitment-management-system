package com.rms.rules;

import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JobPublicationRulesTest {
    private final Instant now = Instant.parse("2026-01-01T00:00:00Z");
    private JobPublicationRules.Job job(String title, String desc, String location, int count,
            Double min, Double max, String currency, Instant deadline, String company) {
        return new JobPublicationRules.Job(title, desc, location, count, min, max, currency, deadline, company);
    }
    private JobPublicationRules.Job valid() {
        return job("A".repeat(10), "D".repeat(100), "HCM", 1, null, null, null, now.plusSeconds(1), "APPROVED");
    }
    @Test @DisplayName("UTCID01: valid job") void utc01() { assertDoesNotThrow(() -> JobPublicationRules.validate(valid(), now)); }
    @Test @DisplayName("UTCID02: title has 9 characters") void utc02() { var j=valid(); assertThrows(IllegalArgumentException.class, () -> JobPublicationRules.validate(job("A".repeat(9),j.description(),j.location(),1,null,null,null,j.deadline(),j.companyStatus()),now)); }
    @Test @DisplayName("UTCID03: description has 99 characters") void utc03() { var j=valid(); assertThrows(IllegalArgumentException.class, () -> JobPublicationRules.validate(job(j.title(),"D".repeat(99),j.location(),1,null,null,null,j.deadline(),j.companyStatus()),now)); }
    @Test @DisplayName("UTCID04: headcount is 0 or 101") void utc04() { var j=valid(); for(int n:new int[]{0,101}) assertThrows(IllegalArgumentException.class, () -> JobPublicationRules.validate(job(j.title(),j.description(),j.location(),n,null,null,null,j.deadline(),j.companyStatus()),now)); }
    @Test @DisplayName("UTCID05: invalid salary") void utc05() { var j=valid(); assertThrows(IllegalArgumentException.class, () -> JobPublicationRules.validate(job(j.title(),j.description(),j.location(),1,20d,10d,"VND",j.deadline(),j.companyStatus()),now)); assertThrows(IllegalArgumentException.class, () -> JobPublicationRules.validate(job(j.title(),j.description(),j.location(),1,10d,20d,null,j.deadline(),j.companyStatus()),now)); }
    @Test @DisplayName("UTCID06: deadline equals current time") void utc06() { var j=valid(); assertThrows(IllegalArgumentException.class, () -> JobPublicationRules.validate(job(j.title(),j.description(),j.location(),1,null,null,null,now,j.companyStatus()),now)); }
    @Test @DisplayName("UTCID07: company pending or suspended") void utc07() { var j=valid(); for(String s:new String[]{"PENDING","SUSPENDED"}) assertThrows(IllegalArgumentException.class, () -> JobPublicationRules.validate(job(j.title(),j.description(),j.location(),1,null,null,null,j.deadline(),s),now)); }
    @Test @DisplayName("UTCID08: empty location") void utc08() { var j=valid(); assertThrows(IllegalArgumentException.class, () -> JobPublicationRules.validate(job(j.title(),j.description()," ",1,null,null,null,j.deadline(),j.companyStatus()),now)); }
    @Test @DisplayName("UTCID09: minimum headcount") void utc09() { assertDoesNotThrow(() -> JobPublicationRules.validate(valid(),now)); }
    @Test @DisplayName("UTCID10: maximum headcount") void utc10() { var j=valid(); assertDoesNotThrow(() -> JobPublicationRules.validate(job(j.title(),j.description(),j.location(),100,0d,0d,"USD",j.deadline(),j.companyStatus()),now)); }
}
