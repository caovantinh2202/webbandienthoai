package controller;

import dao.AccountDAO;
import dao.ProfileDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Locale;
import java.util.List;
import model.Account;
import utils.UploadStorage;

@WebServlet(name = "AdminProfileServlet", urlPatterns = {"/admin/profile"})
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024)
public class AdminProfileServlet extends AdminServletSupport {

    private final AccountDAO accountDAO = new AccountDAO();
    private final ProfileDAO profileDAO = new ProfileDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!requireRoles(request, response, "Admin", "Staff", "Marketer", "Shipper")) {
            return;
        }
        prepare(request);
        request.getRequestDispatcher("/jsp/admin/profile/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!requireRoles(request, response, "Admin", "Staff", "Marketer", "Shipper")) {
            return;
        }
        request.setCharacterEncoding("UTF-8");
        Account account = currentAccount(request);
        String action = param(request, "action");
        if ("password".equals(action)) {
            changePassword(request, response, account);
            return;
        }
        updateProfile(request, response, account);
    }

    private void updateProfile(HttpServletRequest request, HttpServletResponse response, Account account)
            throws IOException, ServletException {
        String fullName = param(request, "fullName");
        String phone = param(request, "phone");
        List<String> errors = new ArrayList<>();
        if (fullName.length() < 2 || fullName.length() > 100) {
            errors.add("Họ và tên phải có từ 2 đến 100 ký tự.");
        }
        if (!phone.isEmpty() && !phone.matches("0\\d{9,10}")) {
            errors.add("Số điện thoại phải bắt đầu bằng 0 và có 10-11 chữ số.");
        }
        if (!errors.isEmpty()) {
            showErrors(request, response, errors);
            return;
        }

        String avatarUrl = uploadAvatar(request, account, errors);
        if (!errors.isEmpty()) {
            showErrors(request, response, errors);
            return;
        }

        profileDAO.updateBasicInfo(account.getAccountID(), fullName, phone, avatarUrl);
        request.getSession().setAttribute("account", accountDAO.findById(account.getAccountID()));
        request.getSession().setAttribute("adminProfileMessage", "Đã cập nhật hồ sơ.");
        response.sendRedirect(request.getContextPath() + "/admin/profile");
    }

    private void changePassword(HttpServletRequest request, HttpServletResponse response, Account account)
            throws IOException, ServletException {
        String currentPassword = request.getParameter("currentPassword") == null ? "" : request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword") == null ? "" : request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword") == null ? "" : request.getParameter("confirmPassword");
        List<String> errors = new ArrayList<>();
        if (newPassword.length() < 6) {
            errors.add("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        if (!newPassword.equals(confirmPassword)) {
            errors.add("Xác nhận mật khẩu mới không khớp.");
        }
        if (errors.isEmpty() && !profileDAO.changePassword(account.getAccountID(), currentPassword, newPassword)) {
            errors.add("Mật khẩu hiện tại không đúng.");
        }
        if (!errors.isEmpty()) {
            showErrors(request, response, errors);
            return;
        }
        request.getSession().setAttribute("adminProfileMessage", "Đã đổi mật khẩu.");
        response.sendRedirect(request.getContextPath() + "/admin/profile");
    }

    private void prepare(HttpServletRequest request) {
        request.setAttribute("profileAccount", accountDAO.findById(currentAccount(request).getAccountID()));
        Object message = request.getSession().getAttribute("adminProfileMessage");
        if (message != null) {
            request.setAttribute("adminProfileMessage", message);
            request.getSession().removeAttribute("adminProfileMessage");
        }
    }

    private String uploadAvatar(HttpServletRequest request, Account account, List<String> errors)
            throws IOException, ServletException {
        Part part;
        try {
            part = request.getPart("avatar");
        } catch (IllegalStateException ex) {
            errors.add("Ảnh đại diện không được vượt quá 2MB.");
            return null;
        }
        if (part == null || part.getSize() == 0 || part.getSubmittedFileName() == null
                || part.getSubmittedFileName().trim().isEmpty()) {
            return null;
        }
        String submitted = Paths.get(part.getSubmittedFileName()).getFileName().toString();
        String lower = submitted.toLowerCase(Locale.ROOT);
        String contentType = part.getContentType() == null ? "" : part.getContentType().toLowerCase(Locale.ROOT);
        String extension;
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) {
            extension = ".jpg";
        } else if (lower.endsWith(".png")) {
            extension = ".png";
        } else if (lower.endsWith(".webp")) {
            extension = ".webp";
        } else {
            errors.add("Ảnh đại diện chỉ nhận file JPG, PNG hoặc WEBP.");
            return null;
        }
        if (!contentType.startsWith("image/")) {
            errors.add("File ảnh đại diện không đúng định dạng ảnh.");
            return null;
        }
        String fileName = "admin-avatar-" + account.getAccountID() + "-" + System.currentTimeMillis() + extension;
        UploadStorage.saveAdmin(part, getServletContext(), "avatars", fileName);
        return "app/avatars/" + fileName;
    }

    private void showErrors(HttpServletRequest request, HttpServletResponse response, List<String> errors)
            throws ServletException, IOException {
        prepare(request);
        flashErrors(request, errors);
        request.getRequestDispatcher("/jsp/admin/profile/index.jsp").forward(request, response);
    }
}
