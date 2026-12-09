package com.example.message;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/messages")
public class MessageController {

    @PostMapping("/interview")
    public String sendInterviewMessage(@RequestParam String name) {
        String message = "Dear " + name + ", You have been selected for an interview";
        System.out.println("[MESSAGE-SERVICE] Sending -> " + message);   // pretend SMS/e-mail
        return message;
    }
}
