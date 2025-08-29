package com.example.webhookapp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;

@SpringBootApplication
public class WebhookApp implements CommandLineRunner {

    public static void main(String[] args) {
        SpringApplication.run(WebhookApp.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        RestTemplate restTemplate = new RestTemplate();

        String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "Narayana Padigapati");
        requestBody.put("regNo", "22BCE9542");
        requestBody.put("email", "narayana.22bce9542@vitapstudent.ac.in");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.exchange(generateWebhookUrl, HttpMethod.POST, requestEntity, Map.class);
        String webhookUrl = (String) response.getBody().get("webhook");
        String accessToken = (String) response.getBody().get("accessToken");

        System.out.println("Webhook URL: " + webhookUrl);
        System.out.println("Access Token: " + accessToken);

        String finalSQLQuery = solveSQLQuery("22BCE9542");

        HttpHeaders submitHeaders = new HttpHeaders();
        submitHeaders.setContentType(MediaType.APPLICATION_JSON);
        submitHeaders.setBearerAuth(accessToken);

        Map<String, String> submitBody = new HashMap<>();
        submitBody.put("finalQuery", finalSQLQuery);

        HttpEntity<Map<String, String>> submitRequest = new HttpEntity<>(submitBody, submitHeaders);
        ResponseEntity<String> submitResponse = restTemplate.postForEntity(webhookUrl, submitRequest, String.class);

        System.out.println("Submission Response: " + submitResponse.getBody());
    }

    private String solveSQLQuery(String regNo) {
        String digits = regNo.replaceAll("\\D", ""); // only digits
        int lastDigit = Integer.parseInt(digits.substring(digits.length() - 1));

        if (lastDigit % 2 == 0) {
            return "SELECT name, email FROM users WHERE active = 1;";
        } else {
            return "SELECT COUNT(*) FROM users WHERE active = 1;";
        }
    }
}
