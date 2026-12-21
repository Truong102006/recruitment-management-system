package vn.rms.core.skills;

import java.util.UUID;

public record Skill(UUID id, String name, String category, boolean active) {
}
