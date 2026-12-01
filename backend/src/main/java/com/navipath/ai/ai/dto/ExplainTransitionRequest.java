package com.navipath.ai.ai.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public class ExplainTransitionRequest {

    @NotBlank(message = "Current role is required")
    private String fromRole;

    @NotBlank(message = "Target role is required")
    private String toRole;

    private List<String> transferableSkills;
    private List<String> missingSkills;

    public ExplainTransitionRequest() {
    }

    public ExplainTransitionRequest(String fromRole, String toRole, List<String> transferableSkills, List<String> missingSkills) {
        this.fromRole = fromRole;
        this.toRole = toRole;
        this.transferableSkills = transferableSkills;
        this.missingSkills = missingSkills;
    }

    public String getFromRole() {
        return fromRole;
    }

    public void setFromRole(String fromRole) {
        this.fromRole = fromRole;
    }

    public String getToRole() {
        return toRole;
    }

    public void setToRole(String toRole) {
        this.toRole = toRole;
    }

    public List<String> getTransferableSkills() {
        return transferableSkills;
    }

    public void setTransferableSkills(List<String> transferableSkills) {
        this.transferableSkills = transferableSkills;
    }

    public List<String> getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(List<String> missingSkills) {
        this.missingSkills = missingSkills;
    }
}
