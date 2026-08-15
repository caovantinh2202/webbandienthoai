package utils;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class MailService {

    public boolean isConfigured() {
        return IntegrationConfig.has("mail.host")
                && IntegrationConfig.has("mail.port")
                && IntegrationConfig.has("mail.username")
                && IntegrationConfig.has("mail.password");
    }

    public void sendOtp(String toEmail, String otpCode, String purpose) {
        String subject = "Mã xác nhận Aura Mobile";
        String actionTitle = "FORGOT_PASSWORD".equals(purpose) ? "Đặt lại mật khẩu" : "Xác thực tài khoản";
        String actionText = "FORGOT_PASSWORD".equals(purpose)
                ? "Bạn đang yêu cầu đặt lại mật khẩu. Vui lòng sử dụng mã OTP bên dưới để tiếp tục."
                : "Cảm ơn bạn đã đăng ký tài khoản. Vui lòng sử dụng mã OTP bên dưới để kích hoạt tài khoản.";
        String html = "<div style=\"margin:0;padding:0;background:#f3f4f6;font-family:Arial,Helvetica,sans-serif;color:#242832;\">"
                + "<table role=\"presentation\" width=\"100%\" cellspacing=\"0\" cellpadding=\"0\" style=\"background:#f3f4f6;padding:32px 12px;\">"
                + "<tr><td align=\"center\">"
                + "<table role=\"presentation\" width=\"600\" cellspacing=\"0\" cellpadding=\"0\" style=\"max-width:600px;width:100%;background:#ffffff;border-collapse:collapse;box-shadow:0 10px 35px rgba(0,0,0,.08);\">"
                + "<tr><td align=\"center\" style=\"background:#f28c00;padding:28px 24px;color:#ffffff;\">"
                + "<div style=\"font-size:26px;font-weight:800;line-height:1.2;\">Aura Mobile</div>"
                + "<div style=\"margin-top:6px;font-size:14px;opacity:.9;\">Điện thoại và phụ kiện chính hãng</div>"
                + "</td></tr>"
                + "<tr><td style=\"padding:42px 36px 26px;\">"
                + "<h2 style=\"margin:0 0 18px;font-size:26px;line-height:1.3;color:#111827;\">" + actionTitle + "</h2>"
                + "<p style=\"margin:0 0 28px;font-size:15px;line-height:1.7;color:#4b5563;\">" + actionText + "</p>"
                + "<div style=\"background:#f8fafc;border:1px solid #edf0f3;border-radius:10px;padding:28px 18px;text-align:center;\">"
                + "<div style=\"font-size:14px;color:#6b7280;margin-bottom:14px;\">Mã xác nhận của bạn</div>"
                + "<div style=\"font-size:34px;font-weight:800;letter-spacing:10px;color:#f28c00;line-height:1;\">" + otpCode + "</div>"
                + "<div style=\"font-size:13px;color:#8a94a6;margin-top:18px;\">Mã này sẽ hết hạn sau 3 phút.</div>"
                + "</div>"
                + "<p style=\"margin:28px 0 0;font-size:14px;line-height:1.7;color:#6b7280;\">"
                + "Nếu bạn không thực hiện yêu cầu này, vui lòng bỏ qua email. Không chia sẻ mã này với bất kỳ ai."
                + "</p>"
                + "</td></tr>"
                + "<tr><td align=\"center\" style=\"padding:20px 24px;background:#f8fafc;border-top:1px solid #edf0f3;color:#8a94a6;font-size:12px;\">"
                + "&copy; 2026 Aura Mobile Vietnam. All rights reserved."
                + "</td></tr>"
                + "</table>"
                + "</td></tr>"
                + "</table>"
                + "</div>";
        sendHtml(toEmail, subject, html);
    }

    public void sendOrderConfirmation(String toEmail, String orderCode) {
        String subject = "Aura Mobile đã nhận đơn hàng " + orderCode;
        String html = "<div style=\"font-family:Arial,sans-serif;line-height:1.6;color:#222\">"
                + "<h2 style=\"color:#f28c00\">Aura Mobile</h2>"
                + "<p>Cam on ban da dat hang. Don hang <b>" + orderCode + "</b> da duoc ghi nhan.</p>"
                + "<p>Cua hang se xu ly va cap nhat trang thai trong thoi gian som nhat.</p>"
                + "</div>";
        sendHtml(toEmail, subject, html);
    }

    private void sendHtml(String toEmail, String subject, String html) {
        if (!isConfigured()) {
            throw new IllegalStateException("Email SMTP chua duoc cau hinh.");
        }

        Properties properties = new Properties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", IntegrationConfig.get("mail.starttls").isEmpty()
                ? "true"
                : IntegrationConfig.get("mail.starttls"));
        properties.put("mail.smtp.host", IntegrationConfig.get("mail.host"));
        properties.put("mail.smtp.port", IntegrationConfig.get("mail.port"));
        properties.put("mail.smtp.ssl.trust", IntegrationConfig.get("mail.host"));

        String username = IntegrationConfig.get("mail.username");
        String password = IntegrationConfig.get("mail.password").replace(" ", "");
        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            MimeMessage message = new MimeMessage(session);
            String fromName = IntegrationConfig.has("mail.fromName") ? IntegrationConfig.get("mail.fromName") : "Aura Mobile";
            message.setFrom(new InternetAddress(username, fromName, StandardCharsets.UTF_8.name()));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail, false));
            message.setSubject(subject, StandardCharsets.UTF_8.name());
            message.setContent(html, "text/html; charset=UTF-8");
            Transport.send(message);
        } catch (MessagingException | UnsupportedEncodingException ex) {
            throw new RuntimeException("Không thể gửi email.", ex);
        }
    }
}
