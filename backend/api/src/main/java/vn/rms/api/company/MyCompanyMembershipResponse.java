package vn.rms.api.company;

import vn.rms.core.company.MyCompanyRecord;

public record MyCompanyMembershipResponse(CompanyResponse company, String role) {
    static MyCompanyMembershipResponse from(MyCompanyRecord membership) {
        return new MyCompanyMembershipResponse(CompanyResponse.from(membership.company()), membership.role());
    }
}
