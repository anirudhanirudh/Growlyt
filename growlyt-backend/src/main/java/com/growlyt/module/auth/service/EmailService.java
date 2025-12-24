package com.growlyt.module.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

/**
 * Service for sending emails.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:noreply@growlyt.com}")
    private String fromEmail;

    @Value("${growlyt.frontend.url:http://localhost:3000}")
    private String frontendUrl;

    /**
     * Send verification email asynchronously.
     */
    // @Async - temporarily disabled for debugging
    public void sendVerificationEmail(String to, String firstName, String token) {
        log.info("Sending verification email to: {}", to);
        String subject = "Verify your email address - Growlyt";
        String verificationLink = frontendUrl + "/verify-email?token=" + token;

        String htmlContent = """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { text-align: center; padding: 20px 0; }
                    .logo { font-size: 28px; font-weight: bold; color: #0ea5e9; }
                    .content { background: #f8fafc; padding: 30px; border-radius: 8px; }
                    .button { display: inline-block; background: #0ea5e9; color: white; padding: 12px 30px; text-decoration: none; border-radius: 6px; margin: 20px 0; }
                    .footer { text-align: center; padding: 20px; font-size: 12px; color: #64748b; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <div class="logo">Growlyt</div>
                    </div>
                    <div class="content">
                        <h2>Welcome, %s!</h2>
                        <p>Thanks for signing up for Growlyt. Please verify your email address to get started.</p>
                        <p style="text-align: center;">
                            <a href="%s" class="button">Verify Email Address</a>
                        </p>
                        <p>Or copy and paste this link into your browser:</p>
                        <p style="word-break: break-all; color: #0ea5e9;">%s</p>
                        <p>This link will expire in 24 hours.</p>
                        <p>If you didn't create an account with Growlyt, you can safely ignore this email.</p>
                    </div>
                    <div class="footer">
                        <p>Growlyt - AI-Powered Digital Marketing</p>
                        <p>This is an automated message, please do not reply.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(firstName, verificationLink, verificationLink);

        sendHtmlEmail(to, subject, htmlContent);
    }

    /**
     * Send password reset email asynchronously.
     */
    @Async
    public void sendPasswordResetEmail(String to, String firstName, String token) {
        String subject = "Reset your password - Growlyt";
        String resetLink = frontendUrl + "/reset-password?token=" + token;

        String htmlContent = """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { text-align: center; padding: 20px 0; }
                    .logo { font-size: 28px; font-weight: bold; color: #0ea5e9; }
                    .content { background: #f8fafc; padding: 30px; border-radius: 8px; }
                    .button { display: inline-block; background: #0ea5e9; color: white; padding: 12px 30px; text-decoration: none; border-radius: 6px; margin: 20px 0; }
                    .footer { text-align: center; padding: 20px; font-size: 12px; color: #64748b; }
                    .warning { background: #fef3c7; padding: 15px; border-radius: 6px; margin: 15px 0; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <div class="logo">Growlyt</div>
                    </div>
                    <div class="content">
                        <h2>Reset Your Password</h2>
                        <p>Hi %s,</p>
                        <p>We received a request to reset your password. Click the button below to choose a new password:</p>
                        <p style="text-align: center;">
                            <a href="%s" class="button">Reset Password</a>
                        </p>
                        <p>Or copy and paste this link into your browser:</p>
                        <p style="word-break: break-all; color: #0ea5e9;">%s</p>
                        <div class="warning">
                            <strong>Important:</strong> This link will expire in 1 hour for security reasons.
                        </div>
                        <p>If you didn't request a password reset, please ignore this email or contact support if you have concerns.</p>
                    </div>
                    <div class="footer">
                        <p>Growlyt - AI-Powered Digital Marketing</p>
                        <p>This is an automated message, please do not reply.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(firstName, resetLink, resetLink);

        sendHtmlEmail(to, subject, htmlContent);
    }

    /**
     * Send team invitation email asynchronously.
     */
    @Async
    public void sendInvitationEmail(String to, String inviterName, String organizationName,
                                    String roleName, String token) {
        String subject = "You've been invited to join " + organizationName + " on Growlyt";
        String inviteLink = frontendUrl + "/accept-invitation?token=" + token;

        String htmlContent = """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { text-align: center; padding: 20px 0; }
                    .logo { font-size: 28px; font-weight: bold; color: #0ea5e9; }
                    .content { background: #f8fafc; padding: 30px; border-radius: 8px; }
                    .button { display: inline-block; background: #0ea5e9; color: white; padding: 12px 30px; text-decoration: none; border-radius: 6px; margin: 20px 0; }
                    .footer { text-align: center; padding: 20px; font-size: 12px; color: #64748b; }
                    .role-badge { display: inline-block; background: #dbeafe; color: #1e40af; padding: 4px 12px; border-radius: 4px; font-size: 14px; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <div class="logo">Growlyt</div>
                    </div>
                    <div class="content">
                        <h2>You're Invited!</h2>
                        <p><strong>%s</strong> has invited you to join <strong>%s</strong> on Growlyt.</p>
                        <p>Your role: <span class="role-badge">%s</span></p>
                        <p style="text-align: center;">
                            <a href="%s" class="button">Accept Invitation</a>
                        </p>
                        <p>Or copy and paste this link into your browser:</p>
                        <p style="word-break: break-all; color: #0ea5e9;">%s</p>
                        <p>This invitation will expire in 7 days.</p>
                    </div>
                    <div class="footer">
                        <p>Growlyt - AI-Powered Digital Marketing</p>
                        <p>This is an automated message, please do not reply.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(inviterName, organizationName, roleName, inviteLink, inviteLink);

        sendHtmlEmail(to, subject, htmlContent);
    }

    /**
     * Send password changed notification email.
     */
    @Async
    public void sendPasswordChangedNotification(String to, String firstName) {
        String subject = "Your password has been changed - Growlyt";

        String htmlContent = """
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { text-align: center; padding: 20px 0; }
                    .logo { font-size: 28px; font-weight: bold; color: #0ea5e9; }
                    .content { background: #f8fafc; padding: 30px; border-radius: 8px; }
                    .footer { text-align: center; padding: 20px; font-size: 12px; color: #64748b; }
                    .warning { background: #fee2e2; padding: 15px; border-radius: 6px; margin: 15px 0; color: #991b1b; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <div class="logo">Growlyt</div>
                    </div>
                    <div class="content">
                        <h2>Password Changed</h2>
                        <p>Hi %s,</p>
                        <p>Your password has been successfully changed.</p>
                        <div class="warning">
                            <strong>Didn't make this change?</strong><br>
                            If you didn't change your password, please contact our support team immediately.
                        </div>
                    </div>
                    <div class="footer">
                        <p>Growlyt - AI-Powered Digital Marketing</p>
                        <p>This is an automated message, please do not reply.</p>
                    </div>
                </div>
            </body>
            </html>
            """.formatted(firstName);

        sendHtmlEmail(to, subject, htmlContent);
    }

    /**
     * Send HTML email.
     */
    private void sendHtmlEmail(String to, String subject, String htmlContent) {
        log.info("sendHtmlEmail called - to: {}, subject: {}, fromEmail: {}", to, subject, fromEmail);
        try {
            MimeMessage message = mailSender.createMimeMessage();
            log.info("MimeMessage created");
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            log.info("About to send email...");
            mailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send email to: {}", to, e);
            // For development, fall back to simple text email
            sendSimpleEmail(to, subject, "Please enable HTML to view this email.");
        } catch (Exception e) {
            log.error("Unexpected error sending email to: {}", to, e);
        }
    }

    /**
     * Send simple text email (fallback).
     */
    private void sendSimpleEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
            log.info("Simple email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send simple email to: {}", to, e);
        }
    }
}
