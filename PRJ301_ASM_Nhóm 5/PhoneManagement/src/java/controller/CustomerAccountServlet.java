package controller;

import dao.AccountDAO;
import dao.CategoryDAO;
import dao.ProfileDAO;
import dao.WishlistDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.nio.file.Path;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import model.Account;
import model.CustomerAddress;
import org.json.JSONArray;
import org.json.JSONObject;
import utils.GoshipService;
import utils.UploadStorage;

@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
@WebServlet(name = "CustomerAccountServlet", urlPatterns = {
    "/account", "/account/profile", "/account/addresses", "/account/address/save",
    "/account/address/default", "/account/address/delete", "/account/password",
    "/account/reviews", "/wishlist", "/wishlist/toggle"
})
public class CustomerAccountServlet extends HttpServlet {

    private final AccountDAO accountDAO = new AccountDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ProfileDAO profileDAO = new ProfileDAO();
    private final WishlistDAO wishlistDAO = new WishlistDAO();
    private final GoshipService goshipService = new GoshipService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Account account = currentAccount(request);
        if ("/account".equals(request.getServletPath())) {
            response.sendRedirect(request.getContextPath() + "/account/profile");
            return;
        }
        prepare(request, account);

        String path = request.getServletPath();
        if ("/account/addresses".equals(path)) {
            request.setAttribute("activeAccountTab", "addresses");
            request.setAttribute("addresses", profileDAO.findAddresses(account.getAccountID()));
            request.setAttribute("goshipCities", goshipCities());
        } else if ("/account/password".equals(path)) {
            request.setAttribute("activeAccountTab", "password");
        } else if ("/account/reviews".equals(path)) {
            request.setAttribute("activeAccountTab", "reviews");
            request.setAttribute("reviews", profileDAO.findReviewHistory(account.getAccountID()));
        } else if ("/wishlist".equals(path)) {
            request.setAttribute("activeAccountTab", "wishlist");
            request.setAttribute("wishlistProducts", wishlistDAO.findWishlistProducts(account.getAccountID()));
        } else {
            request.setAttribute("activeAccountTab", "profile");
        }

        request.getRequestDispatcher("/jsp/client/account/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Account account = currentAccount(request);
        String path = request.getServletPath();

        if ("/account/profile".equals(path)) {
            updateProfile(request, response, account);
            return;
        }
        if ("/account/password".equals(path)) {
            changePassword(request, response, account);
            return;
        }
        if ("/account/address/save".equals(path)) {
            saveAddress(request, response, account);
            return;
        }
        if ("/account/address/default".equals(path)) {
            profileDAO.setDefaultAddress(account.getAccountID(), parseInt(request.getParameter("addressID"), 0));
            flash(request, "accountMessage", "Đã đặt địa chỉ mặc định.");
            response.sendRedirect(request.getContextPath() + "/account/addresses");
            return;
        }
        if ("/account/address/delete".equals(path)) {
            profileDAO.deleteAddress(account.getAccountID(), parseInt(request.getParameter("addressID"), 0));
            flash(request, "accountMessage", "Đã xóa địa chỉ giao hàng.");
            response.sendRedirect(request.getContextPath() + "/account/addresses");
            return;
        }
        if ("/wishlist/toggle".equals(path)) {
            toggleWishlist(request, response, account);
            return;
        }

        response.sendRedirect(request.getContextPath() + "/account/profile");
    }

    private void updateProfile(HttpServletRequest request, HttpServletResponse response, Account account)
            throws IOException, ServletException {
        String fullName = trim(request.getParameter("fullName"));
        String username = trim(request.getParameter("username"));
        String phone = trim(request.getParameter("phone"));
        String gender = trim(request.getParameter("gender"));
        LocalDate dateOfBirth = parseDate(request.getParameter("dateOfBirth"));
        List<String> errors = new ArrayList<>();
        if (fullName.isEmpty()) {
            errors.add("Họ và tên không được để trống.");
        } else if (!fullName.matches("[\\p{L}\\s]+")) {
            errors.add("Họ và tên không được chứa số hoặc ký tự đặc biệt.");
        } else if (fullName.length() > 100) {
            errors.add("Họ và tên không được vượt quá 100 ký tự.");
        }
        if (username.isEmpty()) {
            errors.add("Username không được để trống.");
        } else if (!username.matches("[A-Za-z0-9]+")) {
            errors.add("Username không được chứa ký tự đặc biệt.");
        } else if (accountDAO.usernameExistsForOther(username, account.getAccountID())) {
            errors.add("Username này đã được sử dụng.");
        }
        if (!phone.isEmpty() && !phone.matches("0\\d{9,10}")) {
            errors.add("Số điện thoại phải bắt đầu bằng 0 và có 10-11 chữ số.");
        }
        if (request.getParameter("dateOfBirth") != null && !request.getParameter("dateOfBirth").trim().isEmpty()
                && dateOfBirth == null) {
            errors.add("Ngày sinh không hợp lệ.");
        }
        if (!gender.isEmpty() && !"Nam".equals(gender) && !"Nữ".equals(gender) && !"Khác".equals(gender)) {
            errors.add("Giới tính không hợp lệ.");
        }
        if (!errors.isEmpty()) {
            showErrors(request, response, account, "profile", errors);
            return;
        }
        String avatarUrl;
        try {
            avatarUrl = uploadAvatar(request, account.getAccountID());
        } catch (IOException | ServletException ex) {
            errors.add(ex.getMessage() == null ? "Không tải được ảnh đại diện." : ex.getMessage());
            showErrors(request, response, account, "profile", errors);
            return;
        }
        profileDAO.updateBasicInfo(account.getAccountID(), fullName, phone, username, dateOfBirth, gender, avatarUrl);
        request.getSession().setAttribute("account", accountDAO.findById(account.getAccountID()));
        flash(request, "accountMessage", "Đã cập nhật thông tin cá nhân.");
        response.sendRedirect(request.getContextPath() + "/account/profile");
    }

    private String uploadAvatar(HttpServletRequest request, int accountID) throws IOException, ServletException {
        Part part = request.getPart("avatar");
        if (part == null || part.getSize() == 0 || part.getSubmittedFileName() == null) {
            return null;
        }
        String submittedName = Path.of(part.getSubmittedFileName()).getFileName().toString();
        String extension = "";
        int dotIndex = submittedName.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = submittedName.substring(dotIndex).toLowerCase(Locale.ROOT);
        }
        if (!extension.matches("\\.(jpg|jpeg|png|gif|webp)")) {
            throw new IOException("Ảnh đại diện chỉ hỗ trợ JPG, PNG, GIF hoặc WEBP.");
        }
        String fileName = "avatar-" + accountID + "-" + System.currentTimeMillis() + extension;
        UploadStorage.save(part, getServletContext(), "avatars", fileName);
        return "avatars/" + fileName;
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
            showErrors(request, response, account, "password", errors);
            return;
        }
        flash(request, "accountMessage", "Đã đổi mật khẩu thành công.");
        response.sendRedirect(request.getContextPath() + "/account/password");
    }

    private void saveAddress(HttpServletRequest request, HttpServletResponse response, Account account)
            throws IOException, ServletException {
        CustomerAddress address = new CustomerAddress();
        address.setAddressID(parseInt(request.getParameter("addressID"), 0));
        address.setAccountID(account.getAccountID());
        address.setReceiverName(trim(request.getParameter("receiverName")));
        address.setReceiverPhone(trim(request.getParameter("receiverPhone")));
        String receiverEmail = trim(request.getParameter("receiverEmail"));
        address.setReceiverEmail(receiverEmail.isEmpty() ? trim(account.getEmail()) : receiverEmail);
        address.setProvinceCode(trim(request.getParameter("provinceCode")));
        address.setProvinceName(trim(request.getParameter("provinceName")));
        address.setDistrictCode(trim(request.getParameter("districtCode")));
        address.setDistrictName(trim(request.getParameter("districtName")));
        address.setWardCode(trim(request.getParameter("wardCode")));
        address.setWardName(trim(request.getParameter("wardName")));
        address.setAddressLine(trim(request.getParameter("addressLine")));
        address.setDefaultAddress(request.getParameter("isDefault") != null);

        List<String> errors = validateAddress(address);
        if (!errors.isEmpty()) {
            request.setAttribute("addressForm", address);
            request.setAttribute("addresses", profileDAO.findAddresses(account.getAccountID()));
            request.setAttribute("goshipCities", goshipCities());
            request.setAttribute("openAddressModal", true);
            showErrors(request, response, account, "addresses", errors);
            return;
        }

        profileDAO.saveAddress(address);
        flash(request, "accountMessage", address.getAddressID() > 0 ? "Đã cập nhật địa chỉ." : "Đã thêm địa chỉ mới.");
        response.sendRedirect(request.getContextPath() + "/account/addresses");
    }

    private void toggleWishlist(HttpServletRequest request, HttpServletResponse response, Account account)
            throws IOException {
        int productID = parseInt(request.getParameter("productID"), 0);
        if (productID <= 0) {
            productID = parseInt(request.getParameter("id"), 0);
        }
        if (productID <= 0) {
            productID = parseInt(request.getParameter("productId"), 0);
        }
        if (productID <= 0) {
            productID = productIDFromReturnUrl(request);
        }
        boolean jsonRequest = isJsonRequest(request);
        if (productID > 0) {
            try {
                boolean added = wishlistDAO.toggle(account.getAccountID(), productID);
                if (jsonRequest) {
                    writeJson(response, true, added, added ? "Đã thêm vào yêu thích." : "Đã bỏ khỏi yêu thích.");
                    return;
                }
                flash(request, "wishlistMessage", added ? "Đã thêm vào danh sách yêu thích." : "Đã bỏ khỏi danh sách yêu thích.");
            } catch (RuntimeException ex) {
                if (jsonRequest) {
                    writeJson(response, false, false, ex.getMessage());
                    return;
                }
                flash(request, "wishlistError", ex.getMessage());
            }
        } else if (jsonRequest) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJson(response, false, false, "Không tìm thấy sản phẩm cần cập nhật.");
            return;
        }
        response.sendRedirect(safeReturnUrl(request));
    }

    private boolean isJsonRequest(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        String accept = request.getHeader("Accept");
        return "XMLHttpRequest".equalsIgnoreCase(requestedWith)
                || (accept != null && accept.toLowerCase().contains("application/json"));
    }

    private void writeJson(HttpServletResponse response, boolean success, boolean wishlisted, String message)
            throws IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(new JSONObject()
                .put("success", success)
                .put("wishlisted", wishlisted)
                .put("message", message)
                .toString());
    }

    private void prepare(HttpServletRequest request, Account account) {
        request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());
        request.setAttribute("profileAccount", accountDAO.findById(account.getAccountID()));
        moveFlash(request, "accountMessage");
        moveFlash(request, "accountError");
        moveFlash(request, "wishlistMessage");
        moveFlash(request, "wishlistError");
    }

    private void showErrors(HttpServletRequest request, HttpServletResponse response, Account account,
            String activeTab, List<String> errors) throws ServletException, IOException {
        prepare(request, account);
        request.setAttribute("activeAccountTab", activeTab);
        request.setAttribute("errors", errors);
        if ("addresses".equals(activeTab) && request.getAttribute("addresses") == null) {
            request.setAttribute("addresses", profileDAO.findAddresses(account.getAccountID()));
        }
        if ("addresses".equals(activeTab) && request.getAttribute("goshipCities") == null) {
            request.setAttribute("goshipCities", goshipCities());
        }
        request.getRequestDispatcher("/jsp/client/account/index.jsp").forward(request, response);
    }

    private List<Map<String, String>> goshipCities() {
        List<Map<String, String>> cities = new ArrayList<>();
        JSONArray data = goshipService.cities();
        for (int i = 0; i < data.length(); i++) {
            JSONObject item = data.optJSONObject(i);
            if (item == null) {
                continue;
            }
            String id = item.optString("id", "");
            String name = item.optString("name", "");
            if (id.isEmpty() || name.isEmpty()) {
                continue;
            }
            Map<String, String> city = new LinkedHashMap<>();
            city.put("id", id);
            city.put("name", name);
            cities.add(city);
        }
        return cities;
    }

    private List<String> validateAddress(CustomerAddress address) {
        List<String> errors = new ArrayList<>();
        if (address.getReceiverName().length() < 2 || address.getReceiverName().length() > 100) {
            errors.add("Tên người nhận phải có từ 2 đến 100 ký tự.");
        }
        if (!address.getReceiverPhone().matches("0\\d{9,10}")) {
            errors.add("Số điện thoại phải bắt đầu bằng 0 và có 10-11 chữ số.");
        }
        if (!address.getReceiverEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            errors.add("Email nhận hàng không hợp lệ.");
        }
        if (address.getProvinceName().isEmpty() || address.getDistrictName().isEmpty() || address.getWardName().isEmpty()) {
            errors.add("Vui lòng nhập đầy đủ tỉnh/thành phố, quận/huyện và phường/xã.");
        }
        if (address.getAddressLine().length() < 5 || address.getAddressLine().length() > 255) {
            errors.add("Địa chỉ cụ thể phải có từ 5 đến 255 ký tự.");
        }
        return errors;
    }

    private Account currentAccount(HttpServletRequest request) {
        return (Account) request.getSession().getAttribute("account");
    }

    private void flash(HttpServletRequest request, String name, String message) {
        request.getSession().setAttribute(name, message);
    }

    private void moveFlash(HttpServletRequest request, String name) {
        Object value = request.getSession().getAttribute(name);
        if (value != null) {
            request.setAttribute(name, value);
            request.getSession().removeAttribute(name);
        }
    }

    private String safeReturnUrl(HttpServletRequest request) {
        String returnUrl = trim(request.getParameter("returnUrl"));
        String contextPath = request.getContextPath();
        if (returnUrl.startsWith(contextPath + "/") && !returnUrl.startsWith(contextPath + "/admin")) {
            return returnUrl;
        }
        String referer = request.getHeader("Referer");
        if (referer != null && referer.contains(contextPath) && !referer.contains(contextPath + "/admin")) {
            return referer;
        }
        return contextPath + "/products";
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return value == null || value.trim().isEmpty() ? defaultValue : Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private int productIDFromReturnUrl(HttpServletRequest request) {
        String returnUrl = trim(request.getParameter("returnUrl"));
        int productID = productIDFromUrl(returnUrl);
        if (productID > 0) {
            return productID;
        }
        return productIDFromUrl(trim(request.getHeader("Referer")));
    }

    private int productIDFromUrl(String returnUrl) {
        int queryIndex = returnUrl.indexOf('?');
        if (queryIndex < 0 || !returnUrl.contains("/product-detail")) {
            return 0;
        }
        String query = returnUrl.substring(queryIndex + 1);
        for (String part : query.split("&")) {
            int equalsIndex = part.indexOf('=');
            if (equalsIndex <= 0) {
                continue;
            }
            String key = URLDecoder.decode(part.substring(0, equalsIndex), StandardCharsets.UTF_8);
            if ("id".equals(key)) {
                return parseInt(URLDecoder.decode(part.substring(equalsIndex + 1), StandardCharsets.UTF_8), 0);
            }
        }
        return 0;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private LocalDate parseDate(String value) {
        String safe = trim(value);
        if (safe.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(safe);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
