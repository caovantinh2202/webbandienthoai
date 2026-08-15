package filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import model.Account;

public class AuthorizationFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);
        Account account = session == null ? null : (Account) session.getAttribute("account");

        if (account == null) {
            if (isJsonRequest(httpRequest)) {
                writeJson(httpResponse, HttpServletResponse.SC_UNAUTHORIZED,
                        "Vui lòng đăng nhập để tiếp tục.");
                return;
            }
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
            return;
        }

        String path = httpRequest.getServletPath();
        if (path.startsWith("/admin") || path.startsWith("/jsp/admin")) {
            if (account.isCustomer()) {
                if (isJsonRequest(httpRequest)) {
                    writeJson(httpResponse, HttpServletResponse.SC_FORBIDDEN,
                            "Tài khoản không có quyền truy cập chức năng này.");
                    return;
                }
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/access-denied");
                return;
            }
            if (path.startsWith("/admin") && !hasAdminPathAccess(account, path)) {
                if (isJsonRequest(httpRequest)) {
                    writeJson(httpResponse, HttpServletResponse.SC_FORBIDDEN,
                            "Tài khoản không có quyền truy cập chức năng này.");
                    return;
                }
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/access-denied");
                return;
            }
        }

        if (path.startsWith("/cart") || path.startsWith("/checkout") || path.startsWith("/order-success") || path.startsWith("/orders")
                || path.startsWith("/reviews") || path.startsWith("/account") || path.startsWith("/wishlist")
                || path.startsWith("/support-chat")) {
            if (!account.isCustomer()) {
                if (isJsonRequest(httpRequest)) {
                writeJson(httpResponse, HttpServletResponse.SC_FORBIDDEN,
                            "Vui lòng dùng tài khoản khách hàng để thực hiện thao tác này.");
                    return;
                }
                httpResponse.sendRedirect(httpRequest.getContextPath() + adminLandingPath(account));
                return;
            }
        }

        chain.doFilter(request, response);
    }

    private boolean isJsonRequest(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        String accept = request.getHeader("Accept");
        return "XMLHttpRequest".equalsIgnoreCase(requestedWith)
                || (accept != null && accept.toLowerCase().contains("application/json"));
    }

    private void writeJson(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"success\":false,\"message\":\"" + jsonEscape(message) + "\"}");
    }

    private boolean hasAdminPathAccess(Account account, String path) {
        String role = account.getRoleName();
        if (isAdminProfilePath(path)) {
            return isAny(role, "Admin", "Staff", "Marketer", "Shipper");
        }
        if (path.startsWith("/admin/dashboard")) {
            return isAny(role, "Admin", "Staff", "Marketer", "Shipper");
        }
        if (path.startsWith("/admin/realtime")) {
            return isAny(role, "Admin", "Staff", "Marketer", "Shipper");
        }
        if (path.startsWith("/admin/notifications")) {
            return isAny(role, "Admin", "Staff", "Marketer", "Shipper");
        }
        if (path.startsWith("/admin/internal-chat")) {
            return isAny(role, "Admin", "Staff", "Marketer");
        }
        if (path.startsWith("/admin/support-chat")) {
            return isAny(role, "Staff");
        }
        if (path.startsWith("/admin/chat")) {
            return isAny(role, "Admin", "Staff", "Marketer");
        }
        if (path.startsWith("/admin/reports")
                || path.startsWith("/admin/employees") || path.startsWith("/admin/activity-logs")) {
            return isAny(role, "Admin");
        }
        if (path.startsWith("/admin/customers")) {
            return isAny(role, "Admin");
        }
        if (path.startsWith("/admin/accounts/")) {
            return isAny(role, "Admin");
        }
        if (path.startsWith("/admin/orders")) {
            return isAny(role, "Admin", "Staff", "Shipper");
        }
        if (isCatalogPath(path)) {
            return isAny(role, "Admin");
        }
        if (isInventoryPath(path)) {
            return isAny(role, "Admin");
        }
        if (isMarketingPath(path)) {
            return isAny(role, "Marketer");
        }
        return isAny(role, "Admin");
    }

    private boolean isAdminProfilePath(String path) {
        return path.startsWith("/admin/profile");
    }

    private boolean isCatalogPath(String path) {
        return path.startsWith("/admin/categories")
                || path.startsWith("/admin/brands")
                || path.startsWith("/admin/products")
                || path.startsWith("/admin/attributes")
                || path.startsWith("/admin/attribute-values")
                || path.startsWith("/admin/category-attributes")
                || path.startsWith("/admin/variants")
                || path.startsWith("/admin/product-images")
                || path.startsWith("/admin/specifications");
    }

    private boolean isInventoryPath(String path) {
        return path.startsWith("/admin/suppliers")
                || path.startsWith("/admin/imports")
                || path.startsWith("/admin/inventory-transactions");
    }

    private boolean isMarketingPath(String path) {
        return path.startsWith("/admin/banners")
                || path.startsWith("/admin/promotions")
                || path.startsWith("/admin/vouchers")
                || path.startsWith("/admin/reviews")
                || path.startsWith("/admin/review-images");
    }

    private boolean isAny(String role, String... allowedRoles) {
        if (role == null) {
            return false;
        }
        for (String allowedRole : allowedRoles) {
            if (role.equalsIgnoreCase(allowedRole)) {
                return true;
            }
        }
        return false;
    }

    private String adminLandingPath(Account account) {
        return "/admin/dashboard";
    }

    private String jsonEscape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }
}
