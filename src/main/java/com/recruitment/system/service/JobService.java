package com.recruitment.system.service;

import com.recruitment.system.dto.JobRequest;
import com.recruitment.system.exception.ResourceNotFoundException;
import com.recruitment.system.model.Job;
import com.recruitment.system.model.User;
import com.recruitment.system.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserService userService;

    public Job createJob(JobRequest jobRequest, String adminEmail) {
        User admin = userService.findByEmail(adminEmail);

        Job job = new Job();
        job.setTitle(jobRequest.getTitle());
        job.setDescription(jobRequest.getDescription());
        job.setCompanyName(jobRequest.getCompanyName());
        job.setPostedBy(admin);
        job.setPostedOn(LocalDateTime.now());

        return jobRepository.save(job);
    }

    public Job getJobById(String jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public Job applyToJob(String jobId, String applicantEmail) {
        User applicant = userService.findByEmail(applicantEmail);
        Job job = getJobById(jobId);

        if (applicant.getProfile() == null) {
            throw new RuntimeException("Please upload a resume/profile before applying.");
        }

        // Check if already applied
        if (job.getApplicants().stream().anyMatch(user -> user.getId().equals(applicant.getId()))) {
            throw new RuntimeException("You have already applied for this job.");
        }

        job.getApplicants().add(applicant);
        return jobRepository.save(job);
    }
}