/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package business.util;

import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * @desc Automated SMTP email notification service for cross-enterprise
 * approvals (WR2 Rental Orders, WR4 Deliveries, WR5 Damage Claims, and WR6
 * Wellness Subsidies). Sends asynchronously on a background thread so the Java
 * Swing UI never freezes during live demos, and falls back to console logging
 * when SMTP environment variables are not configured.
 *
 * @author Mayu Rocha Yamada
 */
public class EmailNotificationService {

    // @desc SMTP host and port loaded from environment variables (defaults to Mailtrap sandbox)
    private static final String SMTP_HOST = getEnvOrDefault("SMTP_HOST", "sandbox.smtp.mailtrap.io");
    private static final String SMTP_PORT = getEnvOrDefault("SMTP_PORT", "587");

    // @desc SMTP login credentials read from Windows environment variables (never hardcoded)
    private static final String SMTP_USERNAME = System.getenv("SMTP_USERNAME");
    private static final String SMTP_PASSWORD = System.getenv("SMTP_PASSWORD");

    // @desc Valid sender email address used in the "From" header (required when SMTP_USERNAME is a non-email ID like Mailtrap)
    private static final String FROM_EMAIL = resolveFromEmail();

    /**
     * @desc Reads an environment variable and returns a fallback value if unset
     * or blank.
     * @param key Environment variable name
     * @param fallback Default value when variable is missing
     * @return Trimmed environment value or fallback
     */
    private static String getEnvOrDefault(String key, String fallback) {
        String val = System.getenv(key);
        return (val == null || val.isBlank()) ? fallback : val.trim();
    }

    /**
     * @desc Resolves a valid RFC-5322 "From" email address for the email
     * header. Uses SMTP_FROM if set, otherwise SMTP_USERNAME if it is a valid
     * email, or a default sender address.
     * @return Sender email address string
     */
    private static String resolveFromEmail() {
        String customFrom = System.getenv("SMTP_FROM");
        if (customFrom != null && !customFrom.isBlank() && AppValidator.isValidEmail(customFrom.trim())) {
            return customFrom.trim();
        }
        if (SMTP_USERNAME != null && AppValidator.isValidEmail(SMTP_USERNAME.trim())) {
            return SMTP_USERNAME.trim();
        }
        return "noreply@goodlifeflexgear.com";
    }

    /**
     * @desc Dispatches an email notification on a background daemon thread so
     * Swing stays responsive.
     * @param recipientEmail Target recipient email address
     * @param subject Email subject line
     * @param body Plain-text email body
     */
    public static void sendNotificationAsync(String recipientEmail, String subject, String body) {
        // @desc Validate recipient email before starting a background thread
        if (!AppValidator.isValidEmail(recipientEmail)) {
            System.out.println("[Email Skipped] Invalid or missing recipient email: " + recipientEmail);
            return;
        }
        Thread mailThread = new Thread(() -> sendNotification(recipientEmail, subject, body));
        mailThread.setDaemon(true);
        mailThread.start();
    }

    /**
     * @desc Sends an email via STARTTLS SMTP (falls back cleanly to console
     * output if credentials are absent).
     * @param recipientEmail Target recipient email address
     * @param subject Email subject line
     * @param body Plain-text email body
     * @return true if sent or safely simulated, false if invalid recipient or
     * SMTP failure
     */
    public static boolean sendNotification(String recipientEmail, String subject, String body) {
        // @desc Reject null or malformed recipient addresses
        if (!AppValidator.isValidEmail(recipientEmail)) {
            return false;
        }

        // @desc Fall back to simulated console log if SMTP_USERNAME or SMTP_PASSWORD is missing
        if (SMTP_USERNAME == null || SMTP_PASSWORD == null
                || SMTP_USERNAME.isBlank() || SMTP_PASSWORD.isBlank()) {
            System.out.println("[Email Simulated - Set SMTP_USERNAME & SMTP_PASSWORD] To: "
                    + recipientEmail + " | Subject: " + subject);
            return true;
        }

        try {
            // @desc Configure JavaMail SMTP properties with TLSv1.2 encryption
            Properties props = new Properties();
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");
            props.put("mail.smtp.ssl.trust", SMTP_HOST);

            // @desc Authenticate with the configured SMTP relay (Mailtrap or Gmail)
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(SMTP_USERNAME.trim(), SMTP_PASSWORD.trim());
                }
            });

            // @desc Build the MIME email message using a valid "From" header address
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(FROM_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail.trim()));
            message.setSubject(subject);
            message.setText(body);

            // @desc Transmit the message over SMTP
            Transport.send(message);
            System.out.println("[Email Sent via " + SMTP_HOST + "] From: " + FROM_EMAIL
                    + " | To: " + recipientEmail + " | Subject: " + subject);
            return true;
        } catch (MessagingException ex) {
            // @desc Log SMTP errors without crashing the Swing event thread
            System.err.println("[Email Fallback] SMTP failed (" + SMTP_HOST + "): " + ex.getMessage());
            return false;
        }
    }
}
