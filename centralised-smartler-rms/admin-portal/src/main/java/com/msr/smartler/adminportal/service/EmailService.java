package com.msr.smartler.adminportal.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.net.UnknownHostException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class EmailService {

    private final RestClient restClient;

    @Value("${app.email-api.url}")
    private String emailApiUrl;

    @Value("${app.email-api.fallback-url:}")
    private String fallbackEmailApiUrl;

    @Value("${app.email-api.email-type:CFS_TFA}")
    private String emailType;

    @Value("${app.email-api.subject:Your Admin Portal OTP}")
    private String defaultSubject;

    @Value("${app.email-api.sender-personilised-name:CFA Team}")
    private String senderPersonilisedName;

    @Value("${app.email-api.hub-registration-id:}")
    private String hubRegistrationId;

    @Value("${app.email-api.max-attempts:2}")
    private int maxAttempts;

    @Value("${app.email-api.retry-delay-ms:300}")
    private long retryDelayMs;

    @Value("${app.email-api.error-body-log-max-chars:500}")
    private int errorBodyLogMaxChars;

    @Value("${app.email-api.log-otp-code:false}")
    private boolean logOtpCode;

    public EmailService(
            @Value("${app.email-api.connect-timeout-ms:3000}") int connectTimeoutMs,
            @Value("${app.email-api.read-timeout-ms:5000}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeoutMs);
        requestFactory.setReadTimeout(readTimeoutMs);
        this.restClient = RestClient.builder().requestFactory(requestFactory).build();
    }

    @Async
    public void sendOtpEmail(String to, String otpCode) {
        if (to == null || to.isBlank()) {
            log.warn("Skipping OTP email send because recipient is empty");
            return;
        }
        final String traceId = UUID.randomUUID().toString();
        final String recipient = to.trim();
        final String maskedRecipient = maskEmail(recipient);
        final int attempts = Math.max(1, maxAttempts);

        EmailPostRequest request = new EmailPostRequest(
                emailType,
                "",
                List.of(recipient),
                List.of(),
                List.of(),
                defaultSubject,
                null,
                senderPersonilisedName,
                "",
                LocalDateTime.now(),
                true,
                Map.of("otp", otpCode),
                hubRegistrationId
        );

        log.info("[2FA-MAIL:{}] Sending OTP mail via API. recipient={}, emailType={}, maxAttempts={}",
                traceId, maskedRecipient, emailType, attempts);
        if (logOtpCode) {
            log.info("[2FA-MAIL:{}] OTP code for recipient {} is {}", traceId, maskedRecipient, otpCode);
        }

        String activeEmailApiUrl = emailApiUrl;
        boolean fallbackActivated = false;

        for (int attempt = 1; attempt <= attempts; attempt++) {
            long startNanos = System.nanoTime();
            try {
                String response = restClient.post()
                        .uri(activeEmailApiUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.TEXT_PLAIN)
                        .body(request)
                        .retrieve()
                        .body(String.class);

                long elapsedMs = toElapsedMs(startNanos);
                log.info("[2FA-MAIL:{}] OTP email sent successfully. recipient={}, attempt={}/{}, elapsedMs={}, apiResponse={}",
                        traceId, maskedRecipient, attempt, attempts, elapsedMs, abbreviate(response));
                return;
            } catch (RestClientResponseException ex) {
                long elapsedMs = toElapsedMs(startNanos);
                boolean lastAttempt = attempt >= attempts;
                if (lastAttempt) {
                    log.error("[2FA-MAIL:{}] OTP email failed after retries. recipient={}, attempt={}/{}, elapsedMs={}, statusCode={}, responseBody={}",
                            traceId, maskedRecipient, attempt, attempts, elapsedMs, ex.getStatusCode().value(),
                            abbreviate(ex.getResponseBodyAsString()), ex);
                    return;
                }
                log.warn("[2FA-MAIL:{}] OTP email API returned error, retrying. recipient={}, attempt={}/{}, elapsedMs={}, statusCode={}, responseBody={}",
                        traceId, maskedRecipient, attempt, attempts, elapsedMs, ex.getStatusCode().value(),
                        abbreviate(ex.getResponseBodyAsString()));
                sleepBeforeRetry();
            } catch (RestClientException ex) {
                long elapsedMs = toElapsedMs(startNanos);
                boolean lastAttempt = attempt >= attempts;
                boolean dnsFailure = hasCause(ex, UnknownHostException.class);
                if (dnsFailure && !fallbackActivated && fallbackEmailApiUrl != null && !fallbackEmailApiUrl.isBlank()) {
                    fallbackActivated = true;
                    activeEmailApiUrl = fallbackEmailApiUrl.trim();
                    log.warn("[2FA-MAIL:{}] DNS resolution failed for primary email API URL, switching to fallback URL. recipient={}, attempt={}/{}, elapsedMs={}",
                            traceId, maskedRecipient, attempt, attempts, elapsedMs);
                    if (!lastAttempt) {
                        sleepBeforeRetry();
                        continue;
                    }
                }
                if (lastAttempt) {
                    log.error("[2FA-MAIL:{}] OTP email failed after retries due to client error. recipient={}, attempt={}/{}, elapsedMs={}",
                            traceId, maskedRecipient, attempt, attempts, elapsedMs, ex);
                    return;
                }
                log.warn("[2FA-MAIL:{}] OTP email client error, retrying. recipient={}, attempt={}/{}, elapsedMs={}",
                        traceId, maskedRecipient, attempt, attempts, elapsedMs);
                sleepBeforeRetry();
            } catch (Exception ex) {
                long elapsedMs = toElapsedMs(startNanos);
                log.error("[2FA-MAIL:{}] Unexpected error while sending OTP email. recipient={}, attempt={}/{}, elapsedMs={}",
                        traceId, maskedRecipient, attempt, attempts, elapsedMs, ex);
                return;
            }
        }
    }

    private long toElapsedMs(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }

    private boolean hasCause(Throwable throwable, Class<? extends Throwable> causeType) {
        Throwable current = throwable;
        while (current != null) {
            if (causeType.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private void sleepBeforeRetry() {
        if (retryDelayMs <= 0) {
            return;
        }
        try {
            Thread.sleep(retryDelayMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 1) {
            return "***";
        }
        return email.charAt(0) + "***" + email.substring(at - 1);
    }

    private String abbreviate(String text) {
        if (text == null) {
            return "";
        }
        int maxChars = Math.max(0, errorBodyLogMaxChars);
        if (maxChars == 0 || text.length() <= maxChars) {
            return text;
        }
        return text.substring(0, maxChars) + "...";
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private record EmailPostRequest(
            String emailType,
            String message,
            List<String> toList,
            List<String> ccList,
            List<String> bccList,
            String subject,
            String fromEmail,
            String senderPersonilisedName,
            String attachment,
            LocalDateTime sendDate,
            Boolean status,
            Map<String, Object> mailData,
            String hubRegistrationId
    ) {
    }
}
