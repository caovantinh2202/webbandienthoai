package controller;

import dao.CategoryDAO;
import dao.ProductDAO;
import dao.ReviewDAO;
import dao.WishlistDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import model.Account;
import model.ProductDetail;
import model.ProductSummary;
import model.ProductVariant;

@WebServlet(name = "ProductDetailServlet", urlPatterns = {"/product-detail"})
public class ProductDetailServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final WishlistDAO wishlistDAO = new WishlistDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int productID = parseInt(request.getParameter("id"), 0);
        ProductDetail product = productDAO.findDetail(productID);
        if (product == null) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }
        Account account = request.getSession(false) == null ? null : (Account) request.getSession(false).getAttribute("account");
        if (account != null && account.isCustomer()) {
            product.setWishlisted(wishlistDAO.isWishlisted(account.getAccountID(), productID));
        }
        int selectedVariantID = resolveSelectedVariantID(product, parseInt(request.getParameter("variantID"), 0));
        List<ProductSummary> relatedProducts = productDAO.findRelatedProducts(productID, 8);
        if (account != null && account.isCustomer()) {
            wishlistDAO.markWishlisted(account.getAccountID(), relatedProducts);
        }

        List<Map<String, Object>> reviews = reviewDAO.findApprovedByProduct(productID);
        double averageRating = calculateAverageRating(reviews);

        request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());
        request.setAttribute("product", product);
        request.setAttribute("selectedVariantID", selectedVariantID);
        request.setAttribute("relatedProducts", relatedProducts);
        request.setAttribute("reviews", reviews);
        request.setAttribute("averageRating", averageRating);
        request.setAttribute("roundedRating", Math.round(averageRating));
        moveFlash(request, "productReviewMessage");
        moveFlash(request, "productReviewError");
        request.getRequestDispatcher("/jsp/client/product/detail.jsp").forward(request, response);
    }

    private int resolveSelectedVariantID(ProductDetail product, int requestedVariantID) {
        if (product == null || product.getVariants().isEmpty()) {
            return 0;
        }
        if (requestedVariantID > 0) {
            for (ProductVariant variant : product.getVariants()) {
                if (variant.getVariantID() == requestedVariantID) {
                    return requestedVariantID;
                }
            }
        }
        return product.getVariants().get(0).getVariantID();
    }

    private double calculateAverageRating(List<Map<String, Object>> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return 0;
        }
        int count = 0;
        int total = 0;
        for (Map<String, Object> review : reviews) {
            Object value = review.get("Rating");
            if (value instanceof Number) {
                total += ((Number) value).intValue();
                count++;
            }
        }
        return count == 0 ? 0 : (double) total / count;
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private void moveFlash(HttpServletRequest request, String name) {
        if (request.getSession(false) == null) {
            return;
        }
        Object value = request.getSession(false).getAttribute(name);
        if (value != null) {
            request.setAttribute(name, value);
            request.getSession(false).removeAttribute(name);
        }
    }
}
