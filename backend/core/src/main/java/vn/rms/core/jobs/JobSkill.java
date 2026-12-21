package vn.rms.core.jobs;

import java.util.UUID;

public record JobSkill(UUID id, String name, String category, boolean active) {
}
