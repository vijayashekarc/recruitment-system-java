package com.recruitment.system;

import com.recruitment.system.service.FileStorageService;
import jakarta.annotation.Resource;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RecruitmentSystemApplication implements CommandLineRunner {

    @Resource
    FileStorageService fileStorageService;

    public static void main(String[] args) {
        SpringApplication.run(RecruitmentSystemApplication.class, args);
    }

    // This method initializes the file upload directory on startup.
    @Override
    public void run(String... arg) throws Exception {
        fileStorageService.init();
    }
}