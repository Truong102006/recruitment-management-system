package vn.rms.api.interview;

public class RescheduleInterviewRequest extends InterviewScheduleRequest {
    private Integer interviewVersion;

    public Integer getInterviewVersion() { return interviewVersion; }
    public void setInterviewVersion(Integer value) { interviewVersion = value; }
}
