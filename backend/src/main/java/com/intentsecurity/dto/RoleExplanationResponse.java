package com.intentsecurity.dto;

import com.intentsecurity.model.Assessment;
import java.util.List;
import java.util.Map;

public class RoleExplanationResponse {
    private UserRole role;
    private String summary;
    private List<Assessment.Reason> reasons;
    private Map<String, Object> details;

    public RoleExplanationResponse() {}

    public RoleExplanationResponse(UserRole role, String summary, List<Assessment.Reason> reasons, Map<String, Object> details) {
        this.role = role;
        this.summary = summary;
        this.reasons = reasons;
        this.details = details;
    }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<Assessment.Reason> getReasons() { return reasons; }
    public void setReasons(List<Assessment.Reason> reasons) { this.reasons = reasons; }
    public Map<String, Object> getDetails() { return details; }
    public void setDetails(Map<String, Object> details) { this.details = details; }
}
