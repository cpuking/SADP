package com.example.hrservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/hr")
public class HrController {

    private final RestTemplate restTemplate;
    private final String messageServiceUrl;

    public HrController(RestTemplate restTemplate,
                        @Value("${message.service.url}") String messageServiceUrl) {
        this.restTemplate = restTemplate;
        this.messageServiceUrl = messageServiceUrl;
    }

    // HR selects a candidate -> HR service calls the Message service
    @PostMapping("/select/{candidate}")
    public String selectCandidate(@PathVariable String candidate) {
        try {
            return restTemplate.postForObject(
                    messageServiceUrl + "/messages/interview?name={name}",
                    null, String.class, candidate);
        } catch (ResourceAccessException e) {      // message-service is down
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Message service is not available, try again later");
        }
    }
}
