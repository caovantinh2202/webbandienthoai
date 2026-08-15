package controller;

import dao.AccountDAO;
import dao.CategoryDAO;
import dao.OtpDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Collections;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import model.Account;
import utils.MailService;
import utils.PasswordUtil;

@WebServlet(name = "AuthPageServlet", urlPatterns = {"/register", "/forgot-password", "/verify-otp"})
public class AuthPageServlet extends HttpServlet {

    private static final String PURPOSE_REGISTER = "REGISTER";
    private static final String PURPOSE_FORGOT_PASSWORD = "FORGOT_PASSWORD";
    private static final String OTP_RESEND_AVAILABLE_AT = "otpResendAvailableAt";
    private static final int OTP_MINUTES = 3;
    private static final int RESEND_COOLDOWN_SECONDS = 30;

    private final AccountDAO accountDAO = new AccountDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final OtpDAO otpDAO = new OtpDAO();
    private final MailService mailService = new MailService();
    private final SecureRandom random = new SecureRandom();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Account account = session == null ? null : (Account) session.getAttribute("account");
        if (account != null) {
            if (account.isCustomer()) {
                response.sendRedirect(request.getContextPath() + "/home");
            } else {
                response.sendRedirect(request.getContextPath() + adminLandingPath(account));
            }
            return;
        }

        prepareAuthPage(request);

        String path = request.getServletPath();
        if ("/register".equals(path)) {
            request.getRequestDispatcher("/jsp/auth/register.jsp").forward(request, response);
            return;
        }
        if ("/forgot-password".equals(path)) {
            request.getRequestDispatcher("/jsp/auth/forgot-password.jsp").forward(request, response);
            return;
        }
        request.getRequestDispatcher("/jsp/auth/verify-otp.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String path = request.getServletPath();
        if ("/register".equals(path)) {
            handleRegister(request, response);
            return;
        }
        if ("/forgot-password".equals(path)) {
            handleForgotPassword(request, response);
            return;
        }
        handleVerifyOtp(request, response);
    }

    private void handleRegister(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fullName = trim(request.getParameter("fullName"));
        String username = trim(request.getParameter("username")).toLowerCase();
        String gender = trim(request.getParameter("gender"));
        String dateOfBirthInput = trim(request.getParameter("dateOfBirth"));
        String phone = trim(request.getParameter("phone"));
        String email = trim(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password") == null ? "" : request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword") == null ? "" : request.getParameter("confirmPassword");
        LocalDate dateOfBirth = parseBirthDate(dateOfBirthInput);

        List<String> errors = new ArrayList<>();
        if (fullName.isEmpty()) {
            errors.add("Họ và tên không được để trống.");
        } else if (!fullName.matches("^[\\p{L}\\s]+$")) {
            errors.add("Họ và tên không được chứa số hoặc ký tự đặc biệt.");
        }
        if (username.isEmpty()) {
            errors.add("Username không được để trống.");
        } else if (!username.matches("^[a-z0-9]+$")) {
            errors.add("Username không được chứa ký tự đặc biệt.");
        } else if (accountDAO.usernameExists(username)) {
            errors.add("Username này đã được sử dụng.");
        }
        if (!("Nam".equals(gender) || "Nữ".equals(gender))) {
            errors.add("Vui lòng chọn giới tính.");
        }
        if (dateOfBirthInput.isEmpty()) {
            errors.add("Ngày sinh không được để trống.");
        } else if (dateOfBirth == null) {
            errors.add("Ngày sinh không hợp lệ.");
        } else if (dateOfBirth.isAfter(LocalDate.now())) {
            errors.add("Ngày sinh không được lớn hơn ngày hiện tại.");
        }
        if (phone.isEmpty()) {
            errors.add("Số điện thoại không được để trống.");
        } else if (!phone.matches("^0\\d{9}$")) {
            errors.add("Số điện thoại không hợp lệ.");
        }
        if (email.isEmpty()) {
            errors.add("Email không được để trống.");
        } else if (!isValidEmail(email)) {
            errors.add("Email không hợp lệ.");
        } else if (accountDAO.emailExists(email)) {
            errors.add("Email này đã được sử dụng.");
        }
        if (password.isEmpty()) {
            errors.add("Mật khẩu không được để trống.");
        } else if (!isValidPassword(password)) {
            errors.add("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        if (confirmPassword.isEmpty()) {
            errors.add("Xác nhận mật khẩu không được để trống.");
        } else if (!password.equals(confirmPassword)) {
            errors.add("Xác nhận mật khẩu không khớp.");
        }
        if (!mailService.isConfigured()) {
            errors.add("Email OTP chưa được cấu hình.");
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("fullName", fullName);
            request.setAttribute("username", username);
            request.setAttribute("gender", gender);
            request.setAttribute("dateOfBirth", dateOfBirthInput);
            request.setAttribute("phone", phone);
            request.setAttribute("email", email);
            prepareAuthPage(request);
            request.getRequestDispatcher("/jsp/auth/register.jsp").forward(request, response);
            return;
        }

        String otpCode = generateOtp();
        try {
            otpDAO.createOtp(null, email, PURPOSE_REGISTER, otpCode, OTP_MINUTES);
            mailService.sendOtp(email, otpCode, PURPOSE_REGISTER);
        } catch (RuntimeException ex) {
            request.setAttribute("errors", Collections.singletonList(
                    "Không gửi được email OTP. Vui lòng kiểm tra lại Gmail App Password hoặc cấu hình SMTP."));
            request.setAttribute("fullName", fullName);
            request.setAttribute("username", username);
            request.setAttribute("gender", gender);
            request.setAttribute("dateOfBirth", dateOfBirthInput);
            request.setAttribute("phone", phone);
            request.setAttribute("email", email);
            prepareAuthPage(request);
            request.getRequestDispatcher("/jsp/auth/register.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("otpPurpose", PURPOSE_REGISTER);
        session.setAttribute("otpEmail", email);
        session.setAttribute("pendingRegistration", new PendingRegistration(fullName, username, gender, dateOfBirth,
                phone, email, PasswordUtil.sha256(password)));
        session.setAttribute("otpMessage", "Mã OTP đã được gửi đến " + email + ". Mã có hiệu lực trong 3 phút.");
        markOtpResendCooldown(session);
        response.sendRedirect(request.getContextPath() + "/verify-otp");
    }

    private void handleForgotPassword(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = trim(request.getParameter("email")).toLowerCase();
        List<String> errors = new ArrayList<>();
        Account account = null;
        if (!isValidEmail(email)) {
            errors.add("Email không hợp lệ.");
        } else {
            account = accountDAO.findByEmail(email);
            if (account == null || account.isDeleted() || !account.isActive()) {
                errors.add("Không tìm thấy tài khoản đang hoạt động với email này.");
            }
        }
        if (!mailService.isConfigured()) {
            errors.add("Email OTP chưa được cấu hình.");
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("email", email);
            prepareAuthPage(request);
            request.getRequestDispatcher("/jsp/auth/forgot-password.jsp").forward(request, response);
            return;
        }

        String otpCode = generateOtp();
        try {
            otpDAO.createOtp(account.getAccountID(), email, PURPOSE_FORGOT_PASSWORD, otpCode, OTP_MINUTES);
            mailService.sendOtp(email, otpCode, PURPOSE_FORGOT_PASSWORD);
        } catch (RuntimeException ex) {
            request.setAttribute("errors", Collections.singletonList(
                    "Không gửi được email OTP. Vui lòng kiểm tra lại Gmail App Password hoặc cấu hình SMTP."));
            request.setAttribute("email", email);
            prepareAuthPage(request);
            request.getRequestDispatcher("/jsp/auth/forgot-password.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("otpPurpose", PURPOSE_FORGOT_PASSWORD);
        session.setAttribute("otpEmail", email);
        session.setAttribute("otpMessage", "Mã OTP đặt lại mật khẩu đã được gửi đến " + email + ". Mã có hiệu lực trong 3 phút.");
        markOtpResendCooldown(session);
        response.sendRedirect(request.getContextPath() + "/verify-otp");
    }

    private void handleVerifyOtp(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(true);
        if ("resend".equals(trim(request.getParameter("action")))) {
            handleResendOtp(request, response, session);
            return;
        }

        String purpose = stringAttr(session, "otpPurpose");
        String email = stringAttr(session, "otpEmail");
        String otpCode = trim(request.getParameter("otpCode"));
        if (otpCode.isEmpty()) {
            otpCode = trim(request.getParameter("otp1"))
                    + trim(request.getParameter("otp2"))
                    + trim(request.getParameter("otp3"))
                    + trim(request.getParameter("otp4"))
                    + trim(request.getParameter("otp5"))
                    + trim(request.getParameter("otp6"));
        }

        List<String> errors = new ArrayList<>();
        if (email.isEmpty() || purpose.isEmpty()) {
            errors.add("Phiên xác thực OTP đã hết hạn. Vui lòng thực hiện lại.");
        }
        if (!otpCode.matches("\\d{6}")) {
            errors.add("Mã OTP phải gồm 6 chữ số.");
        }

        String newPassword = request.getParameter("newPassword") == null ? "" : request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword") == null ? "" : request.getParameter("confirmPassword");
        if (PURPOSE_FORGOT_PASSWORD.equals(purpose)) {
            if (newPassword.length() < 6) {
                errors.add("Mật khẩu mới phải có ít nhất 6 ký tự.");
            }
            if (!newPassword.equals(confirmPassword)) {
                errors.add("Xác nhận mật khẩu mới không khớp.");
            }
        }

        if (errors.isEmpty() && !otpDAO.verifyOtp(email, purpose, otpCode)) {
            errors.add("Mã OTP không đúng hoặc đã hết hạn.");
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            prepareAuthPage(request);
            request.getRequestDispatcher("/jsp/auth/verify-otp.jsp").forward(request, response);
            return;
        }

        if (PURPOSE_REGISTER.equals(purpose)) {
            PendingRegistration pending = (PendingRegistration) session.getAttribute("pendingRegistration");
            if (pending == null || !pending.email.equals(email)) {
                request.setAttribute("errors", Collections.singletonList("Thông tin đăng ký đã hết hạn. Vui lòng đăng ký lại."));
                prepareAuthPage(request);
                request.getRequestDispatcher("/jsp/auth/verify-otp.jsp").forward(request, response);
                return;
            }
            int accountID = accountDAO.createCustomer(pending.email, pending.passwordHash, pending.fullName,
                    pending.phone, pending.username, pending.dateOfBirth, pending.gender);
            Account account = accountDAO.findById(accountID);
            clearOtpSession(session);
            session.setAttribute("account", account);
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        if (PURPOSE_FORGOT_PASSWORD.equals(purpose)) {
            accountDAO.updatePasswordByEmail(email, PasswordUtil.sha256(newPassword));
            clearOtpSession(session);
            session.setAttribute("loginMessage", "Đặt lại mật khẩu thành công. Bạn có thể đăng nhập bằng mật khẩu mới.");
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }

    private void handleResendOtp(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws ServletException, IOException {
        String purpose = stringAttr(session, "otpPurpose");
        String email = stringAttr(session, "otpEmail");
        List<String> errors = new ArrayList<>();

        if (email.isEmpty() || purpose.isEmpty()) {
            errors.add("Phiên xác thực OTP đã hết hạn. Vui lòng thực hiện lại.");
        }
        int remainingSeconds = getOtpResendRemainingSeconds(session);
        if (remainingSeconds > 0) {
            errors.add("Vui lòng chờ " + remainingSeconds + " giây trước khi gửi lại mã OTP.");
        }
        if (!mailService.isConfigured()) {
            errors.add("Email OTP chưa được cấu hình.");
        }

        Integer accountID = null;
        if (errors.isEmpty()) {
            if (PURPOSE_FORGOT_PASSWORD.equals(purpose)) {
                Account account = accountDAO.findByEmail(email);
                if (account == null || account.isDeleted() || !account.isActive()) {
                    errors.add("Không tìm thấy tài khoản đang hoạt động với email này.");
                } else {
                    accountID = account.getAccountID();
                }
            } else if (PURPOSE_REGISTER.equals(purpose)) {
                PendingRegistration pending = (PendingRegistration) session.getAttribute("pendingRegistration");
                if (pending == null || !pending.email.equals(email)) {
                    errors.add("Thông tin đăng ký đã hết hạn. Vui lòng đăng ký lại.");
                }
            } else {
                errors.add("Loại OTP không hợp lệ. Vui lòng thực hiện lại.");
            }
        }

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            prepareAuthPage(request);
            request.getRequestDispatcher("/jsp/auth/verify-otp.jsp").forward(request, response);
            return;
        }

        String otpCode = generateOtp();
        try {
            otpDAO.createOtp(accountID, email, purpose, otpCode, OTP_MINUTES);
            mailService.sendOtp(email, otpCode, purpose);
        } catch (RuntimeException ex) {
            request.setAttribute("errors", Collections.singletonList(
                    "Không gửi được email OTP. Vui lòng kiểm tra lại Gmail App Password hoặc cấu hình SMTP."));
            prepareAuthPage(request);
            request.getRequestDispatcher("/jsp/auth/verify-otp.jsp").forward(request, response);
            return;
        }

        session.setAttribute("otpMessage", "Mã OTP mới đã được gửi đến " + email + ". Mã có hiệu lực trong 3 phút.");
        markOtpResendCooldown(session);
        response.sendRedirect(request.getContextPath() + "/verify-otp");
    }

    private void prepareAuthPage(HttpServletRequest request) {
        HttpSession session = request.getSession(true);
        Object otpMessage = session.getAttribute("otpMessage");
        if (otpMessage != null) {
            request.setAttribute("successMessage", otpMessage.toString());
            session.removeAttribute("otpMessage");
        }
        request.setAttribute("otpPurpose", session.getAttribute("otpPurpose"));
        request.setAttribute("otpEmail", session.getAttribute("otpEmail"));
        request.setAttribute("otpValidMinutes", OTP_MINUTES);
        request.setAttribute("resendCooldownSeconds", getOtpResendRemainingSeconds(session));

        try {
            request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());
        } catch (RuntimeException ignored) {
            request.setAttribute("navCategories", Collections.emptyList());
        }
    }

    private String adminLandingPath(Account account) {
        return "/admin/dashboard";
    }

    private void clearOtpSession(HttpSession session) {
        session.removeAttribute("otpPurpose");
        session.removeAttribute("otpEmail");
        session.removeAttribute("pendingRegistration");
        session.removeAttribute("otpMessage");
        session.removeAttribute(OTP_RESEND_AVAILABLE_AT);
    }

    private String generateOtp() {
        return String.valueOf(100000 + random.nextInt(900000));
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    private boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    private LocalDate parseBirthDate(String value) {
        if (value == null || !value.matches("\\d{4}-\\d{2}-\\d{2}")) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeException ex) {
            return null;
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String stringAttr(HttpSession session, String name) {
        Object value = session.getAttribute(name);
        return value == null ? "" : value.toString();
    }

    private void markOtpResendCooldown(HttpSession session) {
        session.setAttribute(OTP_RESEND_AVAILABLE_AT,
                System.currentTimeMillis() + RESEND_COOLDOWN_SECONDS * 1000L);
    }

    private int getOtpResendRemainingSeconds(HttpSession session) {
        Object value = session.getAttribute(OTP_RESEND_AVAILABLE_AT);
        if (!(value instanceof Long)) {
            return 0;
        }
        long remainingMillis = (Long) value - System.currentTimeMillis();
        if (remainingMillis <= 0) {
            return 0;
        }
        return (int) Math.ceil(remainingMillis / 1000.0);
    }

    public static class PendingRegistration {
        private final String fullName;
        private final String username;
        private final String gender;
        private final LocalDate dateOfBirth;
        private final String phone;
        private final String email;
        private final String passwordHash;

        public PendingRegistration(String fullName, String username, String gender, LocalDate dateOfBirth,
                String phone, String email, String passwordHash) {
            this.fullName = fullName;
            this.username = username;
            this.gender = gender;
            this.dateOfBirth = dateOfBirth;
            this.phone = phone;
            this.email = email;
            this.passwordHash = passwordHash;
        }
    }
}
