package controller;

import dao.CategoryDAO;
import dao.ClientMarketingDAO;
import dao.ProductDAO;
import dao.WishlistDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import model.Account;
import model.ProductSummary;

@WebServlet(name = "ProductListServlet", urlPatterns = {"/products"})
public class ProductListServlet extends HttpServlet {

    private static final int PAGE_SIZE = 9;
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ClientMarketingDAO marketingDAO = new ClientMarketingDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final WishlistDAO wishlistDAO = new WishlistDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("keyword");
        Integer categoryID = parseInteger(request.getParameter("categoryID"));
        Integer brandID = parseInteger(request.getParameter("brandID"));
        BigDecimal minPrice = parseDecimal(request.getParameter("minPrice"));
        BigDecimal maxPrice = parseDecimal(request.getParameter("maxPrice"));
        String productType = normalizeProductType(request.getParameter("productType"));
        String sort = normalizeSort(request.getParameter("sort"));
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            BigDecimal temp = minPrice;
            minPrice = maxPrice;
            maxPrice = temp;
        }
        int page = Math.max(1, parseInteger(request.getParameter("page"), 1));
        int total = productDAO.countSearch(keyword, categoryID, brandID, minPrice, maxPrice, productType);
        int totalPages = Math.max(1, (int) Math.ceil(total * 1.0 / PAGE_SIZE));
        if (page > totalPages) {
            page = totalPages;
        }

        request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());
        request.setAttribute("categories", categoryDAO.findActiveWithProductCount());
        request.setAttribute("brands", productDAO.findActiveBrandsWithProductCount());
        List<ProductSummary> products = productDAO.search(keyword, categoryID, brandID, minPrice, maxPrice, productType, sort, page, PAGE_SIZE);
        List<ProductSummary> bestSellerProducts = productDAO.findBestSelling(3);
        Account account = request.getSession(false) == null ? null : (Account) request.getSession(false).getAttribute("account");
        if (account != null && account.isCustomer()) {
            wishlistDAO.markWishlisted(account.getAccountID(), products);
            wishlistDAO.markWishlisted(account.getAccountID(), bestSellerProducts);
        }
        request.setAttribute("products", products);
        request.setAttribute("bestSellerProducts", bestSellerProducts);
        request.setAttribute("shopTopBanners", marketingDAO.findActiveBanners("SHOP_TOP", 3));
        request.setAttribute("keyword", keyword == null ? "" : keyword.trim());
        request.setAttribute("categoryID", categoryID);
        request.setAttribute("brandID", brandID);
        request.setAttribute("minPrice", minPrice == null ? "" : minPrice.toPlainString());
        request.setAttribute("maxPrice", maxPrice == null ? "" : maxPrice.toPlainString());
        request.setAttribute("productType", productType == null ? "" : productType);
        request.setAttribute("sort", sort);
        request.setAttribute("queryWithoutPage", buildQueryWithoutPage(keyword, categoryID, brandID, minPrice, maxPrice, productType, sort, true));
        request.setAttribute("queryWithoutPageAndSort", buildQueryWithoutPage(keyword, categoryID, brandID, minPrice, maxPrice, productType, sort, false));
        request.setAttribute("page", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalProducts", total);
        request.getRequestDispatcher("/jsp/client/product/list.jsp").forward(request, response);
    }

    private Integer parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private int parseInteger(String value, int defaultValue) {
        Integer parsed = parseInteger(value);
        return parsed == null ? defaultValue : parsed;
    }

    private BigDecimal parseDecimal(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            BigDecimal parsed = new BigDecimal(value.trim().replace(",", ""));
            return parsed.compareTo(BigDecimal.ZERO) < 0 ? null : parsed;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String normalizeSort(String value) {
        if (value == null) {
            return "newest";
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if ("oldest".equals(normalized)
                || "name_asc".equals(normalized)
                || "name_desc".equals(normalized)
                || "price_asc".equals(normalized)
                || "price_desc".equals(normalized)
                || "bestselling".equals(normalized)) {
            return normalized;
        }
        return "newest";
    }

    private String normalizeProductType(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if ("new".equals(normalized) || "hot".equals(normalized) || "sale".equals(normalized)) {
            return normalized;
        }
        return null;
    }

    private String buildQueryWithoutPage(String keyword, Integer categoryID, Integer brandID,
            BigDecimal minPrice, BigDecimal maxPrice, String productType, String sort, boolean includeSort) {
        StringBuilder query = new StringBuilder();
        appendParam(query, "keyword", keyword == null ? "" : keyword.trim());
        appendParam(query, "categoryID", categoryID);
        appendParam(query, "brandID", brandID);
        appendParam(query, "minPrice", minPrice == null ? "" : minPrice.toPlainString());
        appendParam(query, "maxPrice", maxPrice == null ? "" : maxPrice.toPlainString());
        appendParam(query, "productType", productType);
        if (includeSort) {
            appendParam(query, "sort", sort);
        }
        return query.toString();
    }

    private void appendParam(StringBuilder query, String name, Object value) {
        if (value == null || value.toString().trim().isEmpty()) {
            return;
        }
        if (query.length() > 0) {
            query.append('&');
        }
        query.append(URLEncoder.encode(name, StandardCharsets.UTF_8));
        query.append('=');
        query.append(URLEncoder.encode(value.toString(), StandardCharsets.UTF_8));
    }
}
