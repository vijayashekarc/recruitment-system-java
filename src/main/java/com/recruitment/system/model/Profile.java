package com.recruitment.system.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Document(collection = "profiles")
public class Profile {
    @Id
    private String id;

    // User data extracted from resume
    private String name;
    private String email;
    private String phone;

    // Parsed data
    private List<String> skills;
    private List<Education> education;
    private List<Experience> experience;

    // Link to the stored file
    private String resumeFileAddress;
}