package com.recruitment.system.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "jobs")
public class Job {
    @Id
    private String id;

    private String title;
    private String description;
    private String companyName;
    private LocalDateTime postedOn;

    @DBRef
    private User postedBy; // Admin user who posted

    @DBRef(lazy = true) // Load applicants only when needed
    private List<User> applicants = new ArrayList<>();

    public int getTotalApplications() {
        return applicants.size();
    }
}