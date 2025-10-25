package com.recruitment.system.controller;

import com.recruitment.system.dto.JobRequest;
import com.recruitment.system.model.Job;
import com.recruitment.system.model.Profile;
import com.recruitment.system.model.User;
import com.recruitment.system.service.JobService;
import com.recruitment.system.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.List;

@RestController
public class ApiController {

    @Autowired
    private UserService userService;

    @Autowired
    private JobService jobService;

    // --- Applicant Routes ---

    @PostMapping("/uploadResume")
    public ResponseEntity<Profile> uploadResume(@RequestParam("file") MultipartFile file, Principal principal) {
        String email = principal.getName();
        Profile profile = userService.uploadResume(file, email);
        return ResponseEntity.ok(profile);
    }

    @GetMapping("/jobs")
    public ResponseEntity<List<Job>> getJobOpenings() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    @GetMapping("/jobs/apply")
    public ResponseEntity<Job> applyToJob(@RequestParam("job_id") String jobId, Principal principal) {
        String email = principal.getName();
        Job updatedJob = jobService.applyToJob(jobId, email);
        return ResponseEntity.ok(updatedJob);
    }

    // --- Admin Routes ---

    @PostMapping("/admin/job")
    public ResponseEntity<Job> createJob(@Valid @RequestBody JobRequest jobRequest, Principal principal) {
        String email = principal.getName();
        Job job = jobService.createJob(jobRequest, email);
        return new ResponseEntity<>(job, HttpStatus.CREATED);
    }

    @GetMapping("/admin/job/{job_id}")
    public ResponseEntity<Job> getJobDetails(@PathVariable("job_id") String jobId) {
        // The Job object contains the list of applicants
        return ResponseEntity.ok(jobService.getJobById(jobId));
    }

    @GetMapping("/admin/applicants")
    public ResponseEntity<List<User>> getAllApplicants() {
        return ResponseEntity.ok(userService.findAllApplicants());
    }

    @GetMapping("/admin/applicant/{applicant_id}")
    public ResponseEntity<Profile> getApplicantProfile(@PathVariable("applicant_id") String applicantId) {
        return ResponseEntity.ok(userService.getApplicantProfile(applicantId));
    }
}