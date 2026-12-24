package vn.rms.api.candidate;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonSetter;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

public final class CandidateProfilePatchRequest {
    @NotNull @Min(0)
    private Integer version;
    @Size(max = 120)
    private String name;
    @Size(max = 20)
    private String phone;
    @Size(max = 160)
    private String headline;
    @Size(max = 3000)
    private String summary;
    @Size(max = 160)
    private String location;
    @Size(max = 50)
    private List<String> skillIds;
    private boolean nameProvided;
    private boolean phoneProvided;
    private boolean headlineProvided;
    private boolean summaryProvided;
    private boolean locationProvided;
    private boolean skillIdsProvided;
    private final List<String> unknownFields = new ArrayList<>();

    public Integer getVersion() { return version; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getHeadline() { return headline; }
    public String getSummary() { return summary; }
    public String getLocation() { return location; }
    public List<String> getSkillIds() { return skillIds; }
    boolean nameProvided() { return nameProvided; }
    boolean phoneProvided() { return phoneProvided; }
    boolean headlineProvided() { return headlineProvided; }
    boolean summaryProvided() { return summaryProvided; }
    boolean locationProvided() { return locationProvided; }
    boolean skillIdsProvided() { return skillIdsProvided; }
    List<String> unknownFields() { return List.copyOf(unknownFields); }

    @JsonSetter("version")
    public void setVersion(Integer value) { version = value; }
    @JsonSetter("name")
    public void setName(String value) { name = value; nameProvided = true; }
    @JsonSetter("phone")
    public void setPhone(String value) { phone = value; phoneProvided = true; }
    @JsonSetter("headline")
    public void setHeadline(String value) { headline = value; headlineProvided = true; }
    @JsonSetter("summary")
    public void setSummary(String value) { summary = value; summaryProvided = true; }
    @JsonSetter("location")
    public void setLocation(String value) { location = value; locationProvided = true; }
    @JsonSetter("skillIds")
    public void setSkillIds(List<String> value) { skillIds = value; skillIdsProvided = true; }
    @JsonAnySetter
    public void captureUnknownField(String name, Object ignored) { unknownFields.add(name); }
}
