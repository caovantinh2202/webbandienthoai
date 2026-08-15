package controller;

import dao.AccountDAO;
import dao.CategoryDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.Account;
import utils.PasswordUtil;
import utils.RememberMeUtil;

@WebServlet(name = "AuthServlet", urlPatterns = {"/login"})
public class AuthServlet extends HttpServlet {

    private final AccountDAO accountDAO = new AccountDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Account account = session == null ? null : (Account) session.getAttribute("account");
        if (account != null) {
            response.sendRedirect(getRedirectUrl(request, account));
            return;
        }

        Account rememberedAccount = RememberMeUtil.restoreRememberedAccount(request, response, accountDAO);
        if (rememberedAccount != null) {
            request.getSession(true).setAttribute("account", rememberedAccount);
            response.sendRedirect(getRedirectUrl(request, rememberedAccount));
            return;
        }

        showLogin(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String email = trim(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password") == null ? "" : request.getParameter("password");

        if (email.isEmpty()) {
            request.setAttribute("errorMessage", "Email không được để trống.");
            request.setAttribute("email", email);
            showLogin(request, response);
            return;
        }
        if (!isValidEmail(email)) {
            request.setAttribute("errorMessage", "Email không hợp lệ.");
            request.setAttribute("email", email);
            showLogin(request, response);
            return;
        }
        if (password.isEmpty()) {
            request.setAttribute("errorMessage", "Mật khẩu không được để trống.");
            request.setAttribute("email", email);
            showLogin(request, response);
            return;
        }
        if (password.length() < 6) {
            request.setAttribute("errorMessage", "Mật khẩu phải có ít nhất 6 ký tự.");
            request.setAttribute("email", email);
            showLogin(request, response);
            return;
        }

        Account account = accountDAO.findByEmail(email);
        String passwordHash = accountDAO.findPasswordHashByEmail(email);

        if (account == null) {
            request.setAttribute("errorMessage", "Tài khoản không tồn tại.");
            request.setAttribute("emailError", "Tài khoản không tồn tại.");
            request.setAttribute("email", email);
            showLogin(request, response);
            return;
        }

        if (passwordHash == null || !passwordHash.equalsIgnoreCase(PasswordUtil.sha256(password))) {
            request.setAttribute("errorMessage", "Email hoặc mật khẩu không đúng.");
            request.setAttribute("passwordError", "Mật khẩu không đúng.");
            request.setAttribute("email", email);
            showLogin(request, response);
            return;
        }

        if (account.isDeleted() || !account.isActive()) {
            request.setAttribute("errorMessage", "Tài khoản đã bị vô hiệu hóa.");
            request.setAttribute("email", email);
            showLogin(request, response);
            return;
        }

        if (account.isLocked()) {
            request.setAttribute("errorMessage", "Tài khoản đang bị khóa. Vui lòng liên hệ quản trị viên.");
            request.setAttribute("email", email);
            showLogin(request, response);
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("account", account);
        accountDAO.updateLastLogin(account.getAccountID());
        if (account.isCustomer()) {
            RememberMeUtil.remember(request, response, account, passwordHash);
        } else {
            RememberMeUtil.clear(request, response);
        }

        response.sendRedirect(getRedirectUrl(request, account));
    }

    private String getRedirectUrl(HttpServletRequest request, Account account) {
        String contextPath = request.getContextPath();
        if (account.isCustomer()) {
            return contextPath + "/home";
        }
        return contextPath + adminLandingPath(account);
    }

    private String adminLandingPath(Account account) {
        return "/admin/dashboard";
    }

    private void showLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Object loginError = request.getSession(true).getAttribute("loginError");
        if (loginError != null) {
            request.getSession(true).removeAttribute("loginError");
            if (request.getAttribute("errorMessage") == null) {
                request.setAttribute("errorMessage", loginError.toString());
            }
        }
        Object loginMessage = request.getSession(true).getAttribute("loginMessage");
        if (loginMessage != null) {
            request.getSession(true).removeAttribute("loginMessage");
            request.setAttribute("successMessage", loginMessage.toString());
        }

        try {
            request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());
        } catch (RuntimeException ignored) {
            request.setAttribute("navCategories", java.util.Collections.emptyList());
        }
        request.getRequestDispatcher("/jsp/auth/login.jsp").forward(request, response);
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }
}
