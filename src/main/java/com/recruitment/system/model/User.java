package com.recruitment.system.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "users")
public class User {
    @Id
    private String id;

    private String name;

    @Indexed(unique = true)
    private String email;

    private String address;
    private UserType userType;
    private String password; // Will store BCrypt hash
    private String profileHeadline;

    @DBRef
    private Profile profile; // Link to the applicant's profile
}