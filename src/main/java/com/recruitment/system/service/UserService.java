package com.recruitment.system.service;

import com.recruitment.system.dto.ResumeParseResponse;
import com.recruitment.system.dto.SignUpRequest;
import com.recruitment.system.exception.ResourceNotFoundException;
import com.recruitment.system.model.Profile;
import com.recruitment.system.model.User;
import com.recruitment.system.model.UserType;
import com.recruitment.system.repository.ProfileRepository;
import com.recruitment.system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private ResumeParsingService resumeParsingService;

    public User registerUser(SignUpRequest signUpRequest) {
        if (userRepository.findByEmail(signUpRequest.getEmail()).isPresent()) {
            throw new RuntimeException("Email already in use");
        }

        User user = new User();
        user.setName(signUpRequest.getName());
        user.setEmail(signUpRequest.getEmail());
        user.setAddress(signUpRequest.getAddress());
        user.setUserType(signUpRequest.getUserType());
        user.setProfileHeadline(signUpRequest.getProfileHeadline());
        user.setPassword(passwordEncoder.encode(signUpRequest.getPassword()));

        return userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    public User findById(String id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public List<User> findAllApplicants() {
        return userRepository.findByUserType(UserType.APPLICANT);
    }

    public Profile getApplicantProfile(String applicantId) {
        User user = findById(applicantId);
        if (user.getProfile() == null) {
            throw new ResourceNotFoundException("No profile found for applicant: " + applicantId);
        }
        return user.getProfile();
    }

    @Transactional
    public Profile uploadResume(MultipartFile file, String email) {
        User user = findByEmail(email);

        // 1. Store the file
        String filePath = fileStorageService.store(file, user.getId());


        ResumeParseResponse parsedData = resumeParsingService.parseResume(file);         // 2. Parse the file

        Profile profile = user.getProfile();                   // 3. Find existing profile or create new
        if (profile == null) {
            profile = new Profile();
        }

        profile.setName(parsedData.getName());                 // 4. Map parsed data to Profile model
        profile.setEmail(parsedData.getEmail());
        profile.setPhone(parsedData.getPhone());
        profile.setSkills(parsedData.getSkills());
        profile.setEducation(parsedData.getEducation());
        profile.setExperience(parsedData.getExperience());
        profile.setResumeFileAddress(filePath);


        Profile savedProfile = profileRepository.save(profile);  // 5. Save profile


        user.setProfile(savedProfile);                           // 6. Link profile to user and save user
        userRepository.save(user);

        return savedProfile;
    }
}