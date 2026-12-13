/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.util;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * @desc Automated SMTP email notification service for cross-enterprise
 * approvals (WR2 Rental Orders, WR4 Deliveries, WR5 Damage Claims, and WR6
 * Wellness Subsidies).
 *
 * @author Mayu Rocha Yamada
 */
public class EmailNotificationService {

    private static final String HARDCODED_API_TOKEN = "88495df0104cf645a2e044b40feeb873";

    private static final String MAILTRAP_SEND_URL = "https://send.api.mailtrap.io/api/send";
    private static final String FROM_EMAIL = "hello@demomailtrap.co";
    private static final String FROM_NAME = "GoodLife-FlexGear Ecosystem";
    private static final boolean USE_DEMO_RECIPIENT_OVERRIDE = true;
    private static final String DEMO_RECIPIENT_EMAIL = "themakers.group9@gmail.com";
    private static final String DEFAULT_CATEGORY = "GoodLife-FlexGear Notification";

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static String resolveApiToken() {
        String envToken = System.getenv("MAILTRAP_API_TOKEN");
        if (envToken != null && !envToken.isBlank()) {
            return envToken.trim();
        }
        if (HARDCODED_API_TOKEN != null && !HARDCODED_API_TOKEN.isBlank()
                && !HARDCODED_API_TOKEN.equals("<YOUR_API_TOKEN>")) {
            return HARDCODED_API_TOKEN.trim();
        }
        return null;
    }

    public static void sendNotificationAsync(String recipientEmail, String subject, String body) {
        if (!AppValidator.isValidEmail(recipientEmail)) {
            System.out.println("[Email Skipped] Invalid or missing recipient email: " + recipientEmail);
            return;
        }
        Thread mailThread = new Thread(() -> sendNotification(recipientEmail, subject, body));
        mailThread.setDaemon(true);
        mailThread.start();
    }

    public static boolean sendNotification(String recipientEmail, String subject, String body) {
        if (!AppValidator.isValidEmail(recipientEmail)) {
            return false;
        }

        String token = resolveApiToken();
        if (token == null) {
            System.out.println("[Email Simulated - Replace <YOUR_API_TOKEN>] To: "
                    + recipientEmail + " | Subject: " + subject);
            return true;
        }

        String actualTo = USE_DEMO_RECIPIENT_OVERRIDE ? DEMO_RECIPIENT_EMAIL : recipientEmail.trim();
        String finalBody = USE_DEMO_RECIPIENT_OVERRIDE
                ? "[Intended Ecosystem Recipient: " + recipientEmail.trim() + "]\n\n" + body
                : body;

        String jsonPayload = "{"
                + "\"from\":{\"email\":\"" + escapeJson(FROM_EMAIL) + "\",\"name\":\"" + escapeJson(FROM_NAME) + "\"},"
                + "\"to\":[{\"email\":\"" + escapeJson(actualTo) + "\"}],"
                + "\"subject\":\"" + escapeJson(subject) + "\","
                + "\"text\":\"" + escapeJson(finalBody) + "\","
                + "\"category\":\"" + escapeJson(DEFAULT_CATEGORY) + "\""
                + "}";

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(MAILTRAP_SEND_URL))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                System.out.println("[Mailtrap API Sent] To: " + actualTo
                        + " (Intended: " + recipientEmail + ") | Response: " + response.body());
                return true;
            } else {
                System.err.println("[Mailtrap API Error " + response.statusCode() + "] " + response.body());
                return false;
            }
        } catch (IOException | InterruptedException ex) {
            System.err.println(ex.getMessage() + "[Mailtrap API Fallback] Failed to reach Mailtrap: ");
            return false;
        }
    }

    private static String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
    
    public static void main(String[] args) {
        boolean ok = sendNotification(
                "clubmgr1@goodlife.ca",
                "Mailtrap API Test - GoodLife FlexGear",
                "If you see this in Gmail and Mailtrap Email Logs, Option 1 works."
        );
        System.out.println("API Test Result: " + ok);
    }
}