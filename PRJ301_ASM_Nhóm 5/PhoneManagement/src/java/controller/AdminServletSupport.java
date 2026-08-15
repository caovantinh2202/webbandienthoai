package controller;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import model.Account;

abstract class AdminServletSupport extends HttpServlet {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^0\\d{9,10}$");

    protected Account currentAccount(HttpServletRequest request) {
        return (Account) request.getSession().getAttribute("account");
    }

    protected boolean requireRoles(HttpServletRequest request, HttpServletResponse response, String... roles)
            throws IOException {
        Account account = currentAccount(request);
        if (account == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (!hasAnyRole(account, roles)) {
            response.sendRedirect(request.getContextPath() + "/access-denied");
            return false;
        }
        return true;
    }

    protected boolean hasAnyRole(Account account, String... roles) {
        if (account == null || account.getRoleName() == null) {
            return false;
        }
        for (String role : roles) {
            if (account.getRoleName().equalsIgnoreCase(role)) {
                return true;
            }
        }
        return false;
    }

    protected void setListMeta(HttpServletRequest request, String path, String... excluded) {
        request.setAttribute("baseUrl", request.getContextPath() + path);
        request.setAttribute("baseQuery", buildQueryString(request, excluded));
    }

    protected String buildQueryString(HttpServletRequest request, String... excluded) {
        Set<String> ignored = new HashSet<>(Arrays.asList(excluded));
        ignored.add("page");
        StringBuilder query = new StringBuilder();
        for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
            String key = entry.getKey();
            if (ignored.contains(key)) {
                continue;
            }
            for (String value : entry.getValue()) {
                if (value == null || value.trim().isEmpty()) {
                    continue;
                }
                query.append('&')
                        .append(URLEncoder.encode(key, StandardCharsets.UTF_8))
                        .append('=')
                        .append(URLEncoder.encode(value, StandardCharsets.UTF_8));
            }
        }
        return query.toString();
    }

    protected int parseInt(String value, int defaultValue) {
        try {
            return value == null || value.trim().isEmpty() ? defaultValue : Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    protected Integer parseNullableInt(String value) {
        int parsed = parseInt(value, 0);
        return parsed > 0 ? parsed : null;
    }

    protected BigDecimal parseDecimal(String value) {
        try {
            return value == null || value.trim().isEmpty() ? BigDecimal.ZERO : new BigDecimal(value.trim());
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    protected boolean checkbox(HttpServletRequest request, String name) {
        return request.getParameter(name) != null;
    }

    protected String param(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    protected void flashSuccess(HttpServletRequest request, String message) {
        if (message != null && !message.trim().isEmpty()) {
            request.getSession().setAttribute("adminSuccess", message.trim());
        }
    }

    protected void flashError(HttpServletRequest request, String message) {
        if (message != null && !message.trim().isEmpty()) {
            request.getSession().setAttribute("adminError", message.trim());
        }
    }

    protected void flashErrors(HttpServletRequest request, List<String> errors) {
        if (errors != null && !errors.isEmpty()) {
            request.getSession().setAttribute("adminErrors", new ArrayList<>(errors));
            rememberAdminForm(request);
        }
    }

    private void rememberAdminForm(HttpServletRequest request) {
        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return;
        }
        Map<String, List<String>> values = new LinkedHashMap<>();
        for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
            String name = entry.getKey();
            String normalizedName = name == null ? "" : name.toLowerCase();
            if (normalizedName.contains("password") || normalizedName.contains("secret")
                    || normalizedName.contains("token")) {
                continue;
            }
            values.put(name, new ArrayList<>(Arrays.asList(entry.getValue())));
        }
        request.getSession().setAttribute("adminFormValues", values);
        request.getSession().setAttribute("adminFormAction", request.getRequestURI());
    }

    protected void validateRequired(List<String> errors, String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            errors.add(label + " không được để trống.");
        }
    }

    protected void validateMaxLength(List<String> errors, String value, int maxLength, String label) {
        if (value != null && value.trim().length() > maxLength) {
            errors.add(label + " không được vượt quá " + maxLength + " ký tự.");
        }
    }

    protected void validatePositiveId(List<String> errors, int value, String label) {
        if (value <= 0) {
            errors.add("Vui lòng chọn " + label + ".");
        }
    }

    protected void validateNonNegative(List<String> errors, int value, String label) {
        if (value < 0) {
            errors.add(label + " không được âm.");
        }
    }

    protected void validateEmail(List<String> errors, String value, String label) {
        if (value != null && !value.trim().isEmpty() && !EMAIL_PATTERN.matcher(value.trim()).matches()) {
            errors.add(label + " không đúng định dạng.");
        }
    }

    protected void validatePhone(List<String> errors, String value, String label) {
        if (value != null && !value.trim().isEmpty() && !PHONE_PATTERN.matcher(value.trim()).matches()) {
            errors.add(label + " phải bắt đầu bằng 0 và có 10-11 chữ số.");
        }
    }

    protected void validateDate(List<String> errors, String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            return;
        }
        try {
            LocalDate.parse(value.trim());
        } catch (DateTimeParseException ex) {
            errors.add(label + " không đúng định dạng ngày.");
        }
    }

    protected LocalDateTime parseDateTimeForValidation(List<String> errors, String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value.trim().replace(' ', 'T'));
        } catch (DateTimeParseException ex) {
            errors.add(label + " không đúng định dạng ngày giờ.");
            return null;
        }
    }

    protected BigDecimal parseDecimalForValidation(List<String> errors, String value, String label, boolean required) {
        if (value == null || value.trim().isEmpty()) {
            if (required) {
                errors.add(label + " không được để trống.");
            }
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value.trim());
        } catch (NumberFormatException ex) {
            errors.add(label + " phải là số hợp lệ.");
            return BigDecimal.ZERO;
        }
    }

    protected void validateNonNegativeDecimal(List<String> errors, BigDecimal value, String label) {
        if (value != null && value.compareTo(BigDecimal.ZERO) < 0) {
            errors.add(label + " không được âm.");
        }
    }

    protected void validateOrThrow(List<String> errors) {
        if (errors != null && !errors.isEmpty()) {
            throw new AdminValidationException(errors);
        }
    }

    protected String friendlyDataError(Throwable throwable, String fallback) {
        String message = throwable == null ? "" : errorMessageChain(throwable).toLowerCase();
        if (message.contains("duplicate") || message.contains("unique") || message.contains("uq_")
                || message.contains("ux_") || message.contains("cannot insert duplicate key")) {
            return "Dữ liệu đã tồn tại trong hệ thống. Vui lòng kiểm tra lại mã, slug, email hoặc tên đang nhập.";
        }
        if (message.contains("foreign key")) {
            return "Dữ liệu liên quan không hợp lệ hoặc đã bị xóa.";
        }
        if (message.contains("check constraint")) {
            return "Dữ liệu không đúng ràng buộc của hệ thống.";
        }
        return fallback;
    }

    private String errorMessageChain(Throwable throwable) {
        StringBuilder builder = new StringBuilder();
        Throwable current = throwable;
        while (current != null) {
            if (current.getMessage() != null) {
                builder.append(current.getMessage()).append(' ');
            }
            current = current.getCause();
        }
        return builder.toString();
    }

    protected String redirectBack(HttpServletRequest request, String fallbackPath) {
        String referer = request.getHeader("Referer");
        if (referer != null && referer.startsWith(request.getRequestURL().substring(0,
                request.getRequestURL().indexOf(request.getContextPath()) + request.getContextPath().length()))) {
            return referer;
        }
        return request.getContextPath() + fallbackPath;
    }

    protected static class AdminValidationException extends RuntimeException {

        private final List<String> errors;

        protected AdminValidationException(List<String> errors) {
            super(String.join(" ", errors));
            this.errors = Collections.unmodifiableList(new ArrayList<>(errors));
        }

        protected List<String> getErrors() {
            return errors;
        }
    }
}
