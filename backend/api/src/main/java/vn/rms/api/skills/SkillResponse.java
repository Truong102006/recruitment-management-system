package vn.rms.api.skills;

import java.util.UUID;

public record SkillResponse(UUID id, String name, String category, boolean active) {
}
