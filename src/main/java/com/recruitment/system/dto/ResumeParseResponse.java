package com.recruitment.system.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.recruitment.system.model.Education;
import com.recruitment.system.model.Experience;
import lombok.Data;
import java.util.List;

// This DTO matches the JSON structure from the 3rd-party API
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ResumeParseResponse {
    private List<Education> education;
    private String email;
    private List<Experience> experience;
    private String name;
    private String phone;
    private List<String> skills;
}