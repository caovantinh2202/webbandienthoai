package utils;

import dao.AccountDAO;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Account;

public final class RememberMeUtil {

    public static final String COOKIE_NAME = "PHONE_REMEMBER";
    private static final int CUSTOMER_MAX_AGE_SECONDS = 24 * 60 * 60;
    private static final String SIGNING_SECRET = "PhoneManagement_PRJ301_RememberMe_v1";

    private RememberMeUtil() {
    }

    public static void remember(HttpServletRequest request, HttpServletResponse response,
            Account account, String passwordHash) {
        if (account == null || !account.isCustomer() || credentialSeed(account, passwordHash).isEmpty()) {
            clear(request, response);
            return;
        }

        String value = account.getAccountID() + ":" + buildSignature(account, passwordHash);
        Cookie cookie = new Cookie(COOKIE_NAME, value);
        cookie.setPath(cookiePath(request));
        cookie.setMaxAge(CUSTOMER_MAX_AGE_SECONDS);
        cookie.setHttpOnly(true);
        cookie.setSecure(request.isSecure());
        response.addCookie(cookie);
    }

    public static Account restoreRememberedAccount(HttpServletRequest request,
            HttpServletResponse response, AccountDAO accountDAO) {
        Cookie cookie = findCookie(request, COOKIE_NAME);
        if (cookie == null || cookie.getValue() == null || cookie.getValue().isEmpty()) {
            return null;
        }

        String[] parts = cookie.getValue().split(":", 2);
        if (parts.length != 2) {
            clear(request, response);
            return null;
        }

        int accountID;
        try {
            accountID = Integer.parseInt(parts[0]);
        } catch (NumberFormatException ex) {
            clear(request, response);
            return null;
        }

        Account account = accountDAO.findById(accountID);
        String passwordHash = accountDAO.findPasswordHashById(accountID);
        if (account == null || account.isDeleted()
                || !account.isActive() || account.isLocked()) {
            clear(request, response);
            return null;
        }
        if (!account.isCustomer() || credentialSeed(account, passwordHash).isEmpty()) {
            clear(request, response);
            return null;
        }

        String expectedSignature = buildSignature(account, passwordHash);
        if (!constantTimeEquals(expectedSignature, parts[1])) {
            clear(request, response);
            return null;
        }

        accountDAO.updateLastLogin(accountID);
        return account;
    }

    public static void clear(HttpServletRequest request, HttpServletResponse response) {
        Cookie cookie = new Cookie(COOKIE_NAME, "");
        cookie.setPath(cookiePath(request));
        cookie.setMaxAge(0);
        cookie.setHttpOnly(true);
        cookie.setSecure(request.isSecure());
        response.addCookie(cookie);
    }

    private static Cookie findCookie(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie;
            }
        }
        return null;
    }

    private static String buildSignature(Account account, String passwordHash) {
        return PasswordUtil.sha256(account.getAccountID() + ":" + credentialSeed(account, passwordHash) + ":" + SIGNING_SECRET);
    }

    private static String credentialSeed(Account account, String passwordHash) {
        if (passwordHash != null && !passwordHash.trim().isEmpty()) {
            return "PASSWORD:" + passwordHash.trim();
        }
        if (account != null && account.getGoogleID() != null && !account.getGoogleID().trim().isEmpty()) {
            return "GOOGLE:" + account.getGoogleID().trim() + ":" + account.getEmail();
        }
        return "";
    }

    private static boolean constantTimeEquals(String first, String second) {
        if (first == null || second == null) {
            return false;
        }
        int diff = first.length() ^ second.length();
        int maxLength = Math.max(first.length(), second.length());
        for (int i = 0; i < maxLength; i++) {
            char left = i < first.length() ? first.charAt(i) : 0;
            char right = i < second.length() ? second.charAt(i) : 0;
            diff |= left ^ right;
        }
        return diff == 0;
    }

    private static String cookiePath(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        return contextPath == null || contextPath.isEmpty() ? "/" : contextPath;
    }
}
