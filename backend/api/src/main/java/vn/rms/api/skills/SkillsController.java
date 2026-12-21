package vn.rms.api.skills;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.core.skills.SkillCatalog;

@RestController
@RequestMapping("/api/skills")
public class SkillsController {
    private final SkillCatalog skillCatalog;

    public SkillsController(SkillCatalog skillCatalog) {
        this.skillCatalog = skillCatalog;
    }

    @GetMapping
    public ApiEnvelope<List<SkillResponse>> listActiveSkills() {
        List<SkillResponse> skills = skillCatalog.findActiveSkills().stream()
                .map(skill -> new SkillResponse(
                        skill.id(), skill.name(), skill.category(), skill.active()))
                .toList();
        return new ApiEnvelope<>(skills);
    }
}
