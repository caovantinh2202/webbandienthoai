package controller;

import dao.AccountDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import model.Account;
import utils.GoogleOAuthService;
import utils.RememberMeUtil;

@WebServlet(name = "GoogleAuthServlet", urlPatterns = {"/auth/google", "/auth/google/callback"})
public class GoogleAuthServlet extends HttpServlet {

    private final AccountDAO accountDAO = new AccountDAO();
    private final GoogleOAuthService googleOAuthService = new GoogleOAuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!googleOAuthService.isConfigured()) {
            fail(request, response, "Google login chưa được cấu hình.");
            return;
        }

        if ("/auth/google".equals(request.getServletPath())) {
            String state = googleOAuthService.createState(request);
            response.sendRedirect(googleOAuthService.buildAuthorizationUrl(state));
            return;
        }

        String error = request.getParameter("error");
        if (error != null && !error.trim().isEmpty()) {
            fail(request, response, "Google đã từ chối đăng nhập: " + error);
            return;
        }

        String state = request.getParameter("state");
        if (!googleOAuthService.isValidState(request, state)) {
            fail(request, response, "Phiên đăng nhập Google không hợp lệ. Vui lòng thử lại.");
            return;
        }

        String code = request.getParameter("code");
        if (code == null || code.trim().isEmpty()) {
            fail(request, response, "Google không trả về mã xác thực.");
            return;
        }

        try {
            GoogleOAuthService.GoogleProfile profile = googleOAuthService.fetchProfile(code);
            if (profile.email == null || profile.email.trim().isEmpty() || profile.googleID == null || profile.googleID.trim().isEmpty()) {
                fail(request, response, "Không lấy được email từ Google.");
                return;
            }
            if (!profile.emailVerified) {
                fail(request, response, "Email Google chưa được xác thực.");
                return;
            }

            Account account = accountDAO.findOrCreateGoogleCustomer(profile.googleID, profile.email,
                    profile.fullName, profile.avatarUrl, profile.emailVerified);
            if (account.isDeleted() || !account.isActive()) {
                fail(request, response, "Tài khoản đã bị vô hiệu hóa.");
                return;
            }
            if (account.isLocked()) {
                fail(request, response, "Tài khoản đang bị khóa. Vui lòng liên hệ quản trị viên.");
                return;
            }

            request.getSession(true).setAttribute("account", account);
            accountDAO.updateLastLogin(account.getAccountID());
            RememberMeUtil.remember(request, response, account, accountDAO.findPasswordHashById(account.getAccountID()));
            response.sendRedirect(request.getContextPath() + (account.isCustomer() ? "/home" : adminLandingPath(account)));
        } catch (RuntimeException | IOException ex) {
            fail(request, response, "Không thể đăng nhập Google. Vui lòng thử lại.");
        }
    }

    private String adminLandingPath(Account account) {
        return "/admin/dashboard";
    }

    private void fail(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        request.getSession(true).setAttribute("loginError", message);
        response.sendRedirect(request.getContextPath() + "/login");
    }
}
