package vn.rms.core.company;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompanyRepository {
    List<MyCompanyRecord> listMyCompanies(UUID userId);

    Optional<CompanyRecord> findCompany(UUID companyId, boolean lock);

    Optional<CompanyMembershipRecord> findMembership(UUID companyId, UUID userId, boolean lock);

    List<CompanyMembershipRecord> listMembers(UUID companyId);

    Optional<UUID> findUserIdByEmail(String email);

    Optional<CompanyUserRecord> findUser(UUID userId, boolean lock);

    boolean hasRole(UUID userId, String role);

    void addGlobalInterviewerRole(UUID userId);

    Optional<CompanyRecord> createCompany(String name, String taxCode, String address, String website,
            String description, UUID createdBy);

    CompanyRecord updateCompany(UUID companyId, int expectedVersion, String name, String address,
            String website, boolean websiteSpecified, String description, boolean descriptionSpecified);

    CompanyRecord resubmitCompany(UUID companyId, int expectedVersion, String name, String address,
            String website, boolean websiteSpecified, String description, boolean descriptionSpecified);

    CompanyMembershipRecord createOwnerMembership(UUID companyId, UUID userId);

    boolean hasOpenApplication(UUID candidateId, UUID companyId);

    boolean hasUnresolvedInterview(UUID userId, UUID companyId);

    CompanyMembershipRecord addOrReactivateMember(UUID companyId, UUID userId, int expectedVersion,
            String role, List<String> permissions, boolean existing);

    CompanyMembershipRecord updateMember(UUID companyId, UUID userId, int expectedVersion, String role,
            boolean roleSpecified, List<String> permissions, boolean permissionsSpecified,
            Boolean active, boolean activeSpecified);

    void transferOwner(UUID companyId, UUID currentOwnerId, UUID targetUserId,
            int targetMemberVersion, int companyVersion);

    int incrementCompanyVersion(UUID companyId);

    void appendCompanyCreated(UUID companyId, UUID ownerUserId, int aggregateVersion);

    void appendMembershipChanged(UUID companyId, UUID userId, String role, boolean active, int aggregateVersion);
}
