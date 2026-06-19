package com.example.library.email_service.controller;

import com.example.library.email_service.dto.EmailRequest;
import com.example.library.email_service.service.EmailService;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@Getter
@Setter
public class EmailController {

    private final EmailService emailService;


    @PostMapping("/send-email")
    public ResponseEntity<String> sendEmail(@RequestBody EmailRequest request) {
        emailService.send(request.getEmail(), request.getMessage());
        return ResponseEntity.ok("Email sent");
    }
}
