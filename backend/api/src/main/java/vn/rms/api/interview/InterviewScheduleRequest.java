package vn.rms.api.interview;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonAnySetter;

public class InterviewScheduleRequest {
    private String startAt;
    private String endAt;
    private List<String> interviewerIds;
    private final Map<String, Object> unknownFields = new LinkedHashMap<>();

    public String getStartAt() { return startAt; }
    public void setStartAt(String value) { startAt = value; }
    public String getEndAt() { return endAt; }
    public void setEndAt(String value) { endAt = value; }
    public List<String> getInterviewerIds() { return interviewerIds; }
    public void setInterviewerIds(List<String> value) { interviewerIds = value; }
    @JsonAnySetter public void unknown(String name, Object value) { unknownFields.put(name, value); }
    public Map<String, Object> unknownFields() { return unknownFields; }
}
