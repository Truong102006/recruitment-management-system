package vn.rms.api.cv;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MultipartFile;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionAuthContext;

@RestController
@RequestMapping("/api")
public class CvController {
    public record InitiateRequest(@NotBlank @Size(max = 255) String originalName) {}

    private final CvManagementService service;

    public CvController(CvManagementService service) {
        this.service = service;
    }

    @PostMapping("/cv/uploads")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiEnvelope<CvManagementService.UploadReservation> initiate(
            HttpServletRequest request, @Valid @RequestBody InitiateRequest body) {
        return new ApiEnvelope<>(service.initiate(session(request), body.originalName()));
    }

    @PutMapping("/cv/{id}/content")
    public ApiEnvelope<Map<String, Object>> uploadContent(
            HttpServletRequest request,
            @PathVariable UUID id,
            @RequestParam UUID attemptId,
            HttpServletRequest body) throws IOException {
        requireUuid4(id);
        requireUuid4(attemptId);
        return new ApiEnvelope<>(service.upload(session(request), id, attemptId, request.getContentType(), body.getInputStream()));
    }

    @PostMapping("/cv/{id}/complete")
    public ApiEnvelope<Map<String, Object>> complete(HttpServletRequest request, @PathVariable UUID id) {
        requireUuid4(id);
        CvManagementService.ScanResult scan = service.complete(session(request), id);
        return new ApiEnvelope<>(Map.of("cvId", id, "outcome", scan.outcome(), "status", scan.status()));
    }

    @GetMapping("/cv")
    public ApiEnvelope<List<Map<String, Object>>> listCanonical(HttpServletRequest request) {
        return new ApiEnvelope<>(service.list(session(request)));
    }

    @GetMapping("/candidate/cvs")
    public ApiEnvelope<List<Map<String, Object>>> listCandidate(HttpServletRequest request) {
        return new ApiEnvelope<>(service.list(session(request)));
    }

    @PostMapping(value = "/candidate/cvs", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ApiEnvelope<Map<String, Object>> uploadCandidateCv(
            HttpServletRequest request, @RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw unsupported("A PDF file is required");
        if (file.getSize() > CvManagementService.MAX_CV_BYTES) {
            throw new IdentityAuthException(413, "FILE_TOO_LARGE", "CV exceeds 10 MiB");
        }
        String filename = service.normalizePdfFilename(decodeUploadedFilename(file.getOriginalFilename()));
        if (!"application/pdf".equals(normalizeMimeType(file.getContentType()))) {
            throw unsupported("PDF MIME type required");
        }
        byte[] bytes = file.getBytes();
        if (bytes.length == 0) throw unsupported("Empty CV");
        if (bytes.length > CvManagementService.MAX_CV_BYTES) {
            throw new IdentityAuthException(413, "FILE_TOO_LARGE", "CV exceeds 10 MiB");
        }
        if (!hasPdfSignature(bytes)) throw unsupported("PDF signature required");
        CvManagementService.UploadReservation reservation = service.initiate(session(request), filename);
        service.upload(session(request), reservation.cvId(), reservation.attemptId(), file.getContentType(),
                new java.io.ByteArrayInputStream(bytes));
        CvManagementService.ScanResult scan = service.complete(session(request), reservation.cvId());
        Map<String, Object> created = service.list(session(request)).stream()
                .filter(item -> reservation.cvId().equals(item.get("id"))).findFirst()
                .orElseThrow(() -> new IdentityAuthException(404, "RESOURCE_NOT_FOUND", "CV not found after upload"));
        if ("REJECTED".equals(scan.outcome())) {
            throw new IdentityAuthException(422, "UNPROCESSABLE_ENTITY", rejectionMessage(scan.scanReason()));
        }
        return new ApiEnvelope<>(created);
    }

    @GetMapping("/cv/{id}/download")
    public ApiEnvelope<Map<String, String>> downloadCanonical(
            HttpServletRequest request, @PathVariable UUID id, @RequestParam(required = false) UUID companyId) {
        requireUuid4(id);
        if (companyId != null) requireUuid4(companyId);
        return new ApiEnvelope<>(resolveDownload(request, id, companyId));
    }

    @GetMapping("/candidate/cvs/{id}/download")
    public ApiEnvelope<Map<String, String>> downloadCandidate(
            HttpServletRequest request, @PathVariable UUID id, @RequestParam(required = false) UUID companyId) {
        requireUuid4(id);
        if (companyId != null) requireUuid4(companyId);
        return new ApiEnvelope<>(resolveDownload(request, id, companyId));
    }

    @DeleteMapping("/cv/{id}")
    public ResponseEntity<Void> deleteCanonical(HttpServletRequest request, @PathVariable UUID id) {
        requireUuid4(id);
        service.requestDelete(session(request), id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/candidate/cvs/{id}")
    public ResponseEntity<Void> deleteCandidate(HttpServletRequest request, @PathVariable UUID id) {
        requireUuid4(id);
        service.requestDelete(session(request), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cv/signed/{token}")
    public void downloadSigned(@PathVariable String token, HttpServletResponse response) throws IOException {
        byte[] bytes = service.readSigned(token);
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_PDF_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"cv.pdf\"");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader(HttpHeaders.CACHE_CONTROL, "private, no-store");
        response.getOutputStream().write(bytes);
    }

    private Map<String, String> resolveDownload(HttpServletRequest request, UUID id, UUID companyId) {
        SessionAuthContext context = session(request);
        String url = companyId == null ? service.download(context, id)
                : service.downloadForRecruiter(context, id, companyId);
        return Map.of("url", url);
    }

    private SessionAuthContext session(HttpServletRequest request) {
        Object context = request.getAttribute(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE);
        return context instanceof SessionAuthContext value ? value : null;
    }

    private void requireUuid4(UUID id) {
        if (id == null || id.version() != 4) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Invalid UUID");
        }
    }

    private String decodeUploadedFilename(String value) {
        if (value == null || value.chars().allMatch(character -> character <= 127)) return value;
        if (value.chars().anyMatch(character -> character > 255)) return value;
        try {
            return new String(value.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
        } catch (RuntimeException invalid) {
            return value;
        }
    }

    private String normalizeMimeType(String value) {
        if (value == null) return "";
        int semicolon = value.indexOf(';');
        return (semicolon < 0 ? value : value.substring(0, semicolon)).trim().toLowerCase(java.util.Locale.ROOT);
    }

    private boolean hasPdfSignature(byte[] bytes) {
        return bytes.length >= 5 && new String(bytes, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-");
    }

    private String rejectionMessage(String reason) {
        return switch (reason == null ? "" : reason) {
            case "ENCRYPTED" -> "Tệp PDF được bảo vệ bằng mật khẩu. Vui lòng gỡ mật khẩu trước khi tải lên.";
            case "MALWARE" -> "Tệp CV không vượt qua kiểm tra an toàn mã độc.";
            case "CHECKSUM_MISMATCH" -> "Dữ liệu tệp CV không khớp checksum sau khi lưu trữ.";
            default -> "Tệp PDF bị hỏng hoặc không đúng cấu trúc tiêu chuẩn.";
        };
    }

    private IdentityAuthException unsupported(String message) {
        return new IdentityAuthException(415, "UNSUPPORTED_MEDIA_TYPE", message);
    }
}
