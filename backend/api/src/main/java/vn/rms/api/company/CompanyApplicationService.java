package vn.rms.api.company;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rms.core.company.CompanyException;
import vn.rms.core.company.CompanyMembershipRecord;
import vn.rms.core.company.CompanyRecord;
import vn.rms.core.company.CompanyRepository;
import vn.rms.core.company.CompanyUserRecord;
import vn.rms.core.company.MyCompanyRecord;
import vn.rms.core.identity.SessionAuthContext;

@Service
public class CompanyApplicationService {
    private static final Set<String> ALLOWED_PERMISSIONS = Set.of("RECRUITER", "INTERVIEWER");
    private static final Set<String> ALLOWED_ADD_ROLES = Set.of("RECRUITER", "INTERVIEWER");
    private static final java.util.regex.Pattern UUID_V4 = java.util.regex.Pattern.compile(
            "(?i)^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$");

    private final CompanyRepository repository;

    public CompanyApplicationService(CompanyRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<MyCompanyMembershipResponse> listMyCompanies(SessionAuthContext context) {
        UUID actorId = actorId(context);
        return repository.listMyCompanies(actorId).stream().map(MyCompanyMembershipResponse::from).toList();
    }

    @Transactional
    public CompanyResponse createCompany(SessionAuthContext context, CreateCompanyRequest request) {
        UUID actorId = actorId(context);
        List<String> roles = context.session().roles();
        if (!roles.contains("RECRUITER") && !roles.contains("ADMIN")) {
            throw new CompanyException(403, "RECRUITER_ROLE_REQUIRED",
                    "Only users with RECRUITER role can register a new company");
        }
        String name = normalizeRequired(request.getName(), "name");
        String taxCode = normalizeTaxCode(request.getTaxCode());
        validateTaxCode(taxCode);
        String address = normalizeRequired(request.getAddress(), "address");
        String website = normalizeNullable(request.getWebsite(), "website");
        String description = normalizeNullable(request.getDescription(), "description");

        CompanyUserRecord actor = repository.findUser(actorId, true).orElse(null);
        if (actor == null || !"ACTIVE".equals(actor.status())) {
            throw new CompanyException(403, "ACCOUNT_NOT_ACTIVE", "Account is not active");
        }
        if (actor.emailVerifiedAt() == null) {
            throw new CompanyException(403, "EMAIL_NOT_VERIFIED", "Email verification required");
        }
        if (!repository.hasRole(actorId, "RECRUITER")) {
            throw new CompanyException(403, "RECRUITER_ROLE_REQUIRED", "Recruiter role required");
        }

        CompanyRecord company = repository.createCompany(name, taxCode, address, website, description, actorId)
                .orElseThrow(() -> new CompanyException(409, "TAX_CODE_ALREADY_EXISTS",
                        "A company with this tax/registration code already exists"));
        repository.createOwnerMembership(company.id(), actorId);
        repository.appendCompanyCreated(company.id(), actorId, company.version());
        return CompanyResponse.from(company);
    }

    @Transactional(readOnly = true)
    public CompanyResponse getCompanyDetail(SessionAuthContext context, String id) {
        UUID companyId = parseUuid(id);
        UUID actorId = actorId(context);
        CompanyRecord company = repository.findCompany(companyId, false)
                .orElseThrow(() -> companyNotFound());
        assertMemberReadAccess(repository.findMembership(companyId, actorId, false).orElse(null));
        return CompanyResponse.from(company);
    }

    @Transactional
    public CompanyResponse updateCompany(SessionAuthContext context, String id, UpdateCompanyRequest request) {
        UUID companyId = parseUuid(id);
        UUID actorId = actorId(context);
        int expectedVersion = requireVersion(request.getVersion(), "version");
        requireActiveVerifiedAccount(repository.findUser(actorId, true).orElse(null));
        CompanyRecord company = repository.findCompany(companyId, true).orElseThrow(CompanyApplicationService::companyNotFound);
        assertOwnerAccess(repository.findMembership(companyId, actorId, true).orElse(null));
        assertCompanyCanBeUpdated(company.approvalStatus());

        String name = request.isNameSpecified() ? normalizeRequired(request.getName(), "name") : null;
        String address = request.isAddressSpecified() ? normalizeRequired(request.getAddress(), "address") : null;
        String website = request.isWebsiteSpecified() ? normalizeNullable(request.getWebsite(), "website") : null;
        String description = request.isDescriptionSpecified()
                ? normalizeNullable(request.getDescription(), "description") : null;
        return CompanyResponse.from(repository.updateCompany(companyId, expectedVersion, name, address,
                website, request.isWebsiteSpecified(), description, request.isDescriptionSpecified()));
    }

    @Transactional
    public CompanyResponse resubmitCompany(SessionAuthContext context, String id, ResubmitCompanyRequest request) {
        UUID companyId = parseUuid(id);
        UUID actorId = actorId(context);
        int expectedVersion = requireVersion(request.getVersion(), "version");
        requireActiveVerifiedAccount(repository.findUser(actorId, true).orElse(null));
        CompanyRecord company = repository.findCompany(companyId, true).orElseThrow(CompanyApplicationService::companyNotFound);
        assertOwnerAccess(repository.findMembership(companyId, actorId, true).orElse(null));
        assertCompanyCanBeResubmitted(company.approvalStatus());

        String name = request.isNameSpecified() ? normalizeRequired(request.getName(), "name") : null;
        String address = request.isAddressSpecified() ? normalizeRequired(request.getAddress(), "address") : null;
        String website = request.isWebsiteSpecified() ? normalizeNullable(request.getWebsite(), "website") : null;
        String description = request.isDescriptionSpecified()
                ? normalizeNullable(request.getDescription(), "description") : null;
        return CompanyResponse.from(repository.resubmitCompany(companyId, expectedVersion, name, address,
                website, request.isWebsiteSpecified(), description, request.isDescriptionSpecified()));
    }

    @Transactional(readOnly = true)
    public List<CompanyMemberResponse> listMembers(SessionAuthContext context, String id) {
        UUID companyId = parseUuid(id);
        UUID actorId = actorId(context);
        assertMemberReadAccess(repository.findMembership(companyId, actorId, false).orElse(null));
        return repository.listMembers(companyId).stream().map(CompanyMemberResponse::from).toList();
    }

    @Transactional
    public CompanyMemberResponse addMember(SessionAuthContext context, String id, AddMemberRequest request) {
        UUID companyId = parseUuid(id);
        UUID actorId = actorId(context);
        String role = request.getRole();
        validateAddRole(role);
        if (request.getPermissions() != null) {
            validatePermissions(request.getPermissions());
        }
        String email = normalizeEmail(request.getEmail());
        UUID targetId = repository.findUserIdByEmail(email)
                .orElseThrow(() -> new CompanyException(404, "USER_NOT_FOUND", "Target user not found"));
        Map<UUID, CompanyUserRecord> accounts = lockAccounts(actorId, targetId);
        CompanyUserRecord target = accounts.get(targetId);
        if (target == null || !target.email().equals(email)) {
            throw new CompanyException(409, "SCOPE_CHANGED", "Target changed");
        }

        CompanyRecord company = repository.findCompany(companyId, true).orElseThrow(CompanyApplicationService::companyNotFound);
        assertOwnerAccess(repository.findMembership(companyId, actorId, true).orElse(null));
        if (!"ACTIVE".equals(target.status()) || target.emailVerifiedAt() == null) {
            throw validation("Target user account is locked or inactive");
        }
        CompanyMembershipRecord existing = repository.findMembership(companyId, targetId, true).orElse(null);
        if (existing != null && existing.active()) {
            throw new CompanyException(409, "MEMBER_ALREADY_EXISTS",
                    "User is already an active member of this company");
        }
        if (repository.hasOpenApplication(targetId, companyId)) {
            throw new CompanyException(409, "CANDIDATE_APPLICATION_CONFLICT",
                    "Cannot add candidate as company member while they have open applications with this company");
        }

        List<String> permissions = sanitizePermissions(role, request.getPermissions());
        if ("INTERVIEWER".equals(role) || permissions.contains("INTERVIEWER")) {
            jdbcAddInterviewerRole(targetId);
        }
        CompanyMembershipRecord member = repository.addOrReactivateMember(companyId, targetId,
                existing == null ? 0 : existing.version(), role, permissions, existing != null);
        int newCompanyVersion = repository.incrementCompanyVersion(companyId);
        repository.appendMembershipChanged(companyId, targetId, role, true, newCompanyVersion);
        return CompanyMemberResponse.from(withUser(member, target));
    }

    @Transactional
    public CompanyMemberResponse updateMember(SessionAuthContext context, String id, String userId,
            UpdateMemberRequest request) {
        UUID companyId = parseUuid(id);
        UUID actorId = actorId(context);
        UUID targetId = parseUuid(userId);
        int expectedMemberVersion = requireVersion(request.getVersion(), "version");
        int expectedCompanyVersion = requireVersion(request.getCompanyVersion(), "companyVersion");
        if (request.isRoleSpecified()) {
            validateAddRole(request.getRole());
        }
        if (request.isPermissionsSpecified()) {
            if (request.getPermissions() == null) {
                throw validation("Membership permissions must be an array");
            }
            validatePermissions(request.getPermissions());
        }
        if (request.isActiveSpecified() && request.getActive() == null) {
            throw validation("Membership active must be boolean");
        }

        Map<UUID, CompanyUserRecord> accounts = lockAccounts(actorId, targetId);
        CompanyUserRecord targetAccount = accounts.get(targetId);
        if (Boolean.TRUE.equals(request.getActive())
                && (targetAccount == null || !"ACTIVE".equals(targetAccount.status())
                    || targetAccount.emailVerifiedAt() == null)) {
            throw new CompanyException(409, "MEMBER_INELIGIBLE", "Target account must be active and verified");
        }

        CompanyRecord company = repository.findCompany(companyId, true).orElseThrow(CompanyApplicationService::companyNotFound);
        if (company.version() != expectedCompanyVersion) {
            throw new CompanyException(409, "STALE_VERSION", "Company version mismatch");
        }
        assertOwnerAccess(repository.findMembership(companyId, actorId, true).orElse(null));
        CompanyMembershipRecord targetMembership = repository.findMembership(companyId, targetId, true)
                .orElseThrow(() -> new CompanyException(404, "MEMBER_NOT_FOUND", "Member not found"));
        List<CompanyMembershipRecord> allMembers = repository.listMembers(companyId);

        boolean willDemoteOrDeactivate = (request.isRoleSpecified() && "OWNER".equals(targetMembership.role()))
                || (Boolean.FALSE.equals(request.getActive()) && "OWNER".equals(targetMembership.role()));
        if (willDemoteOrDeactivate && availableOtherOwners(allMembers, targetId) == 0) {
            throw new CompanyException(409, "LAST_OWNER_REQUIRED",
                    "Cannot remove, demote, or deactivate the last available company owner");
        }
        boolean willDemoteInterviewer = (request.isRoleSpecified() && !"INTERVIEWER".equals(request.getRole()))
                || (request.isPermissionsSpecified() && !request.getPermissions().contains("INTERVIEWER"))
                || Boolean.FALSE.equals(request.getActive());
        if (willDemoteInterviewer && repository.hasUnresolvedInterview(targetId, companyId)) {
            // Nest's current InterviewMembershipPort throws a plain Error and the global filter hides its detail.
            throw new CompanyException(500, "INTERNAL_SERVER_ERROR", "An internal server error occurred");
        }

        if (("INTERVIEWER".equals(request.getRole())
                || (request.isPermissionsSpecified() && request.getPermissions().contains("INTERVIEWER")))
                && !Boolean.FALSE.equals(request.getActive())) {
            jdbcAddInterviewerRole(targetId);
        }
        CompanyMembershipRecord updated = repository.updateMember(companyId, targetId, expectedMemberVersion,
                request.getRole(), request.isRoleSpecified(), request.getPermissions(), request.isPermissionsSpecified(),
                request.getActive(), request.isActiveSpecified());
        int newCompanyVersion = repository.incrementCompanyVersion(companyId);
        repository.appendMembershipChanged(companyId, targetId, updated.role(), updated.active(), newCompanyVersion);
        CompanyUserRecord user = repository.findUser(targetId, false).orElse(null);
        if (user == null) {
            user = new CompanyUserRecord(targetId, "", "", "", null);
        }
        return CompanyMemberResponse.from(withUser(updated, user));
    }

    @Transactional
    public void transferOwner(SessionAuthContext context, String id, TransferOwnerRequest request) {
        UUID companyId = parseUuid(id);
        UUID actorId = actorId(context);
        UUID targetId = parseUuid(request.getTargetUserId());
        int targetMemberVersion = requireVersion(request.getTargetMemberVersion(), "targetMemberVersion");
        int companyVersion = requireVersion(request.getCompanyVersion(), "companyVersion");
        Map<UUID, CompanyUserRecord> accounts = lockAccounts(actorId, targetId);
        CompanyUserRecord targetAccount = accounts.get(targetId);
        CompanyRecord company = repository.findCompany(companyId, true).orElseThrow(CompanyApplicationService::companyNotFound);
        assertOwnerAccess(repository.findMembership(companyId, actorId, true).orElse(null));
        CompanyMembershipRecord target = repository.findMembership(companyId, targetId, true)
                .orElseThrow(() -> new CompanyException(404, "MEMBER_NOT_FOUND", "Target member not found"));
        if (!target.active()) {
            throw new CompanyException(409, "MEMBER_INACTIVE", "Target member is inactive");
        }
        if ("OWNER".equals(target.role())) {
            throw new CompanyException(409, "ALREADY_OWNER", "Target member is already OWNER");
        }
        if (targetAccount == null || !"ACTIVE".equals(targetAccount.status()) || targetAccount.emailVerifiedAt() == null) {
            throw new CompanyException(409, "MEMBER_INELIGIBLE", "Target account must be active and verified");
        }
        repository.transferOwner(companyId, actorId, targetId, targetMemberVersion, companyVersion);
        repository.appendMembershipChanged(companyId, targetId, "OWNER", true, company.version() + 1);
        repository.appendMembershipChanged(companyId, actorId, "RECRUITER", true, company.version() + 1);
    }

    private Map<UUID, CompanyUserRecord> lockAccounts(UUID actorId, UUID targetId) {
        List<UUID> ids = new ArrayList<>(new LinkedHashSet<>(List.of(actorId, targetId)));
        ids.sort(UUID::compareTo);
        Map<UUID, CompanyUserRecord> accounts = new java.util.HashMap<>();
        for (UUID id : ids) {
            repository.findUser(id, true).ifPresent(user -> accounts.put(id, user));
        }
        requireActiveVerifiedAccount(accounts.get(actorId));
        return accounts;
    }

    private void jdbcAddInterviewerRole(UUID userId) {
        repository.addGlobalInterviewerRole(userId);
    }

    private int availableOtherOwners(List<CompanyMembershipRecord> members, UUID excludedUserId) {
        return (int) members.stream().filter(member -> !member.userId().equals(excludedUserId))
                .filter(member -> "OWNER".equals(member.role()) && member.active())
                .filter(member -> "ACTIVE".equals(member.accountStatus()) && member.emailVerifiedAt() != null).count();
    }

    private CompanyMembershipRecord withUser(CompanyMembershipRecord membership, CompanyUserRecord user) {
        return new CompanyMembershipRecord(membership.companyId(), membership.userId(), membership.role(),
                membership.permissions(), membership.active(), membership.version(), membership.joinedAt(),
                user.email(), user.fullName(), user.status(), user.emailVerifiedAt());
    }

    private void assertMemberReadAccess(CompanyMembershipRecord membership) {
        if (membership == null || !membership.active()) {
            throw new CompanyException(404, "COMPANY_NOT_FOUND", "Company not found or access denied");
        }
    }

    private void assertOwnerAccess(CompanyMembershipRecord membership) {
        if (membership == null || !membership.active()) {
            throw new CompanyException(404, "COMPANY_NOT_FOUND", "Company not found or access denied");
        }
        if (!"OWNER".equals(membership.role())) {
            throw new CompanyException(403, "OWNER_PERMISSION_REQUIRED", "Only company owners can perform this action");
        }
    }

    private void requireActiveVerifiedAccount(CompanyUserRecord user) {
        if (user == null || !"ACTIVE".equals(user.status()) || user.emailVerifiedAt() == null) {
            throw new CompanyException(403, "FORBIDDEN", "Active verified account required");
        }
    }

    private void assertCompanyCanBeUpdated(String status) {
        if ("SUSPENDED".equals(status)) {
            throw new CompanyException(403, "COMPANY_SUSPENDED",
                    "Company is suspended and cannot be modified by members; contact administrator");
        }
        if (!List.of("PENDING", "APPROVED", "REJECTED").contains(status)) {
            throw new CompanyException(409, "INVALID_COMPANY_STATUS", "Company in status " + status + " cannot be modified");
        }
    }

    private void assertCompanyCanBeResubmitted(String status) {
        if ("PENDING".equals(status)) {
            throw new CompanyException(409, "COMPANY_ALREADY_PENDING", "Company is already pending review");
        }
        if ("APPROVED".equals(status)) {
            throw new CompanyException(409, "COMPANY_ALREADY_APPROVED", "Approved company cannot be resubmitted");
        }
        if ("SUSPENDED".equals(status)) {
            throw new CompanyException(403, "COMPANY_SUSPENDED", "Suspended company cannot be resubmitted; contact administrator");
        }
        if (!"REJECTED".equals(status)) {
            throw new CompanyException(409, "INVALID_COMPANY_STATUS", "Only REJECTED companies can be resubmitted");
        }
    }

    private void validateAddRole(String role) {
        if (role == null || !ALLOWED_ADD_ROLES.contains(role)) {
            throw validation("Invalid membership role: " + role + ". Only RECRUITER or INTERVIEWER can be added.");
        }
    }

    private void validatePermissions(List<String> permissions) {
        for (String permission : permissions) {
            if (permission == null || !ALLOWED_PERMISSIONS.contains(permission)) {
                throw validation("Invalid permission: " + permission + ". Must be RECRUITER or INTERVIEWER.");
            }
        }
    }

    private List<String> sanitizePermissions(String role, List<String> requested) {
        LinkedHashSet<String> permissions = new LinkedHashSet<>();
        if ("RECRUITER".equals(role)) permissions.add("RECRUITER");
        if ("INTERVIEWER".equals(role)) permissions.add("INTERVIEWER");
        if (requested != null) requested.stream().filter(ALLOWED_PERMISSIONS::contains).forEach(permissions::add);
        return List.copyOf(permissions);
    }

    private String normalizeEmail(String email) {
        if (email == null) throw validation("Email is invalid");
        String normalized = trimUnicode(email).toLowerCase(java.util.Locale.ROOT);
        if (normalized.length() > 254 || !normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw validation("Email is invalid");
        }
        return normalized;
    }

    private String normalizeTaxCode(String taxCode) {
        return taxCode == null ? "" : normalizeText(taxCode).toUpperCase(java.util.Locale.ROOT);
    }

    private void validateTaxCode(String taxCode) {
        if (!taxCode.matches("^[A-Z0-9-]{1,50}$")) {
            throw validation("Invalid tax/registration code. Must be 1 to 50 alphanumeric characters or hyphens.");
        }
    }

    private String normalizeRequired(String value, String field) {
        if (value == null) {
            throw new CompanyException(400, "VALIDATION_FAILED", "Company " + field + " must be text.",
                    Map.of(field, List.of("Text is required")));
        }
        String normalized = normalizeText(value);
        int length = normalized.codePointCount(0, normalized.length());
        int min = "name".equals(field) ? 2 : 5;
        int max = "name".equals(field) ? 255 : 500;
        if (length < min || length > max) {
            throw new CompanyException(400, "VALIDATION_FAILED",
                    "Company " + field + " must contain between " + min + " and " + max + " characters.",
                    Map.of(field, List.of("Length must be between " + min + " and " + max + " Unicode code points")));
        }
        return normalized;
    }

    private String normalizeNullable(String value, String field) {
        if (value == null) return null;
        String normalized = normalizeText(value);
        int length = normalized.codePointCount(0, normalized.length());
        if ("website".equals(field) && length > 255) {
            throw new CompanyException(400, "VALIDATION_FAILED", "Company website must contain at most 255 characters.",
                    Map.of("website", List.of("Length must be at most 255 Unicode code points")));
        }
        return normalized.isEmpty() ? null : normalized;
    }

    private String normalizeText(String value) {
        return Normalizer.normalize(trimUnicode(value), Normalizer.Form.NFC);
    }

    private String trimUnicode(String value) {
        int start = 0;
        int end = value.length();
        while (start < end) {
            int cp = value.codePointAt(start);
            if (!isWhitespace(cp)) break;
            start += Character.charCount(cp);
        }
        while (start < end) {
            int cp = value.codePointBefore(end);
            if (!isWhitespace(cp)) break;
            end -= Character.charCount(cp);
        }
        return value.substring(start, end);
    }

    private boolean isWhitespace(int cp) {
        return Character.isWhitespace(cp) || Character.isSpaceChar(cp) || cp == 0xfeff;
    }

    private int requireVersion(Integer value, String field) {
        if (value == null || value < 0) {
            throw new CompanyException(400, "VALIDATION_FAILED", "Validation failed",
                    Map.of(field, List.of("Must be a non-negative integer")));
        }
        return value;
    }

    private UUID actorId(SessionAuthContext context) {
        if (context == null || context.session() == null || context.session().userId() == null) {
            throw new CompanyException(401, "UNAUTHORIZED", "Session cookie required");
        }
        return context.session().userId();
    }

    private UUID parseUuid(String value) {
        try {
            if (value == null || !UUID_V4.matcher(value).matches()) {
                throw new IllegalArgumentException("Not UUID v4");
            }
            UUID parsed = UUID.fromString(value);
            if (parsed.version() != 4) throw new IllegalArgumentException("Not UUID v4");
            return parsed;
        } catch (RuntimeException invalid) {
            throw validation("Validation failed (uuid v4 is expected)");
        }
    }

    private static CompanyException companyNotFound() {
        return new CompanyException(404, "COMPANY_NOT_FOUND", "Company not found");
    }

    private CompanyException validation(String message) {
        return new CompanyException(400, "VALIDATION_FAILED", message);
    }
}
