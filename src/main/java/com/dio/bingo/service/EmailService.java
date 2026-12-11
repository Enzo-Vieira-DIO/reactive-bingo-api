package com.dio.bingo.service;

import com.dio.bingo.document.PlayerDocument;
import com.dio.bingo.repository.PlayerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.retry.Retry;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final PlayerRepository playerRepository;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    public Mono<Void> sendWinningNotification(String playerId, String roundId, String cardId) {
        return playerRepository.findById(playerId)
                .switchIfEmpty(Mono.empty())
                .flatMap(player -> sendEmail(player.getEmail(), "Bingo Winner!", buildWinningEmail(player.getName(), roundId, cardId)))
                .onErrorResume(e -> {
                    log.error("Failed to send winning notification to player {}: {}", playerId, e.getMessage());
                    return Mono.empty();
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> sendRoundStartedNotification(String playerId, String roundId, String roundName) {
        return playerRepository.findById(playerId)
                .switchIfEmpty(Mono.empty())
                .flatMap(player -> sendEmail(player.getEmail(), "Round Started: " + roundName, buildRoundStartedEmail(player.getName(), roundName, roundId)))
                .onErrorResume(e -> {
                    log.error("Failed to send round started notification to player {}: {}", playerId, e.getMessage());
                    return Mono.empty();
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> sendRoundFinishedNotification(String playerId, String roundId, String roundName) {
        return playerRepository.findById(playerId)
                .switchIfEmpty(Mono.empty())
                .flatMap(player -> sendEmail(player.getEmail(), "Round Finished: " + roundName, buildRoundFinishedEmail(player.getName(), roundName, roundId)))
                .onErrorResume(e -> {
                    log.error("Failed to send round finished notification to player {}: {}", playerId, e.getMessage());
                    return Mono.empty();
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    public Mono<Void> sendCardGeneratedNotification(String playerId, String roundId, String cardId) {
        return playerRepository.findById(playerId)
                .switchIfEmpty(Mono.empty())
                .flatMap(player -> sendEmail(player.getEmail(), "Bingo Card Generated", buildCardGeneratedEmail(player.getName(), roundId, cardId)))
                .onErrorResume(e -> {
                    log.error("Failed to send card generated notification to player {}: {}", playerId, e.getMessage());
                    return Mono.empty();
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    private Mono<Void> sendEmail(String to, String subject, String htmlContent) {
        return Mono.fromRunnable(() -> {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
                helper.setFrom(fromEmail);
                helper.setTo(to);
                helper.setSubject(subject);
                helper.setText(htmlContent, true);
                mailSender.send(message);
                log.info("Email sent to {} with subject: {}", to, subject);
            } catch (MessagingException e) {
                log.error("Failed to send email to {}: {}", to, e.getMessage());
                throw new RuntimeException("Failed to send email", e);
            }
        }).then()
        .retryWhen(Retry.backoff(3, Duration.ofMillis(1000))
                .filter(throwable -> throwable instanceof RuntimeException)
                .onRetryExhaustedThrow((retryBackoffSpec, retrySignal) -> retrySignal.failure()));
    }

    private String buildWinningEmail(String playerName, String roundId, String cardId) {
        return String.format("""
            <html>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px;">
                <div style="background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); padding: 30px; border-radius: 10px; text-align: center; color: white;">
                    <h1>🎉 BINGO! 🎉</h1>
                    <p style="font-size: 18px;">Congratulations, %s!</p>
                </div>
                <div style="padding: 20px; background: #f8f9fa; border-radius: 10px; margin-top: 20px;">
                    <p>You've won the round! Your card <strong>%s</strong> in round <strong>%s</strong> is a winner!</p>
                    <p style="text-align: center; margin-top: 30px;">
                        <a href="%s/rounds/%s" style="background: #667eea; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; display: inline-block;">
                            View Round Details
                        </a>
                    </p>
                </div>
                <div style="text-align: center; margin-top: 20px; color: #6c757d; font-size: 14px;">
                    <p>Reactive Bingo API - Powered by Spring WebFlux</p>
                </div>
            </body>
            </html>
            """, playerName, cardId, roundId, frontendUrl, roundId);
    }

    private String buildRoundStartedEmail(String playerName, String roundName, String roundId) {
        return String.format("""
            <html>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px;">
                <div style="background: linear-gradient(135deg, #11998e 0%%, #38ef7d 100%%); padding: 30px; border-radius: 10px; text-align: center; color: white;">
                    <h1>🎮 Round Started!</h1>
                </div>
                <div style="padding: 20px; background: #f8f9fa; border-radius: 10px; margin-top: 20px;">
                    <p>Hi %s,</p>
                    <p>The round <strong>%s</strong> has started! Get ready to play.</p>
                    <p style="text-align: center; margin-top: 30px;">
                        <a href="%s/rounds/%s" style="background: #11998e; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; display: inline-block;">
                            Join Round
                        </a>
                    </p>
                </div>
            </body>
            </html>
            """, playerName, roundName, frontendUrl, roundId);
    }

    private String buildRoundFinishedEmail(String playerName, String roundName, String roundId) {
        return String.format("""
            <html>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px;">
                <div style="background: linear-gradient(135deg, #fc466b 0%%, #3f5efb 100%%); padding: 30px; border-radius: 10px; text-align: center; color: white;">
                    <h1>🏁 Round Finished</h1>
                </div>
                <div style="padding: 20px; background: #f8f9fa; border-radius: 10px; margin-top: 20px;">
                    <p>Hi %s,</p>
                    <p>The round <strong>%s</strong> has finished. Check the results!</p>
                    <p style="text-align: center; margin-top: 30px;">
                        <a href="%s/rounds/%s" style="background: #fc466b; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; display: inline-block;">
                            View Results
                        </a>
                    </p>
                </div>
            </body>
            </html>
            """, playerName, roundName, frontendUrl, roundId);
    }

    private String buildCardGeneratedEmail(String playerName, String roundId, String cardId) {
        return String.format("""
            <html>
            <body style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px;">
                <div style="background: linear-gradient(135deg, #f093fb 0%%, #f5576c 100%%); padding: 30px; border-radius: 10px; text-align: center; color: white;">
                    <h1>🃏 Card Generated</h1>
                </div>
                <div style="padding: 20px; background: #f8f9fa; border-radius: 10px; margin-top: 20px;">
                    <p>Hi %s,</p>
                    <p>Your bingo card <strong>%s</strong> has been generated for round <strong>%s</strong>.</p>
                    <p style="text-align: center; margin-top: 30px;">
                        <a href="%s/cards/%s" style="background: #f093fb; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; display: inline-block;">
                            View Card
                        </a>
                    </p>
                </div>
            </body>
            </html>
            """, playerName, cardId, roundId, frontendUrl, cardId);
    }
}