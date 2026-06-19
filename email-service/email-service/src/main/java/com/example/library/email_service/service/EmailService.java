package com.example.library.email_service.service;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Getter
@Setter
@Slf4j
@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public void send(String receiver,String body){
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("jadboukaram19@gmail.com");
        message.setTo(receiver);
        message.setSubject("Library Notification");
        message.setText(body);

        mailSender.send(message);

        log.info("Email sent to {} with message: {}", receiver, body);

    }
}
