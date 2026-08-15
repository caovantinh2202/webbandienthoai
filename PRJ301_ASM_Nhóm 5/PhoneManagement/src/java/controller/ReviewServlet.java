package controller;

import dao.CategoryDAO;
import dao.NotificationDAO;
import dao.OrderDAO;
import dao.ReviewDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import model.Account;
import model.OrderSummary;
import org.json.JSONObject;
import utils.UploadStorage;

@MultipartConfig(maxFileSize = 10 * 1024 * 1024, maxRequestSize = 60 * 1024 * 1024)
@WebServlet(name = "ReviewServlet", urlPatterns = {"/reviews/save", "/reviews/product/save", "/orders/review", "/orders/review/item"})
public class ReviewServlet extends HttpServlet {

    private static final int MAX_REVIEW_IMAGES = 5;
    private static final long MAX_REVIEW_IMAGE_SIZE = 2L * 1024L * 1024L;
    private static final String REVIEW_IMAGE_EXTENSION_PATTERN = "\\.(jpg|jpeg|png|gif|webp)";

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Account account = (Account) request.getSession().getAttribute("account");
        int orderID = parseInt(request.getParameter("orderID"), 0);
        if (!orderDAO.belongsToCustomer(orderID, account.getAccountID())) {
            response.sendRedirect(request.getContextPath() + "/orders");
            return;
        }
        OrderSummary order = orderDAO.findOrderDetail(orderID);
        if (order == null || !"Completed".equals(order.getOrderStatus())) {
            request.getSession().setAttribute("orderError", "Bạn chỉ có thể đánh giá khi đơn hàng đã hoàn thành.");
            response.sendRedirect(request.getContextPath() + "/orders/detail?id=" + orderID);
            return;
        }
        request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());
        request.setAttribute("order", order);
        moveFlash(request, "orderMessage");
        moveFlash(request, "orderError");

        if ("/orders/review/item".equals(request.getServletPath())) {
            int orderDetailID = parseInt(request.getParameter("orderDetailID"), 0);
            Map<String, Object> item = reviewDAO.findReviewableItemDetail(account.getAccountID(), orderID, orderDetailID);
            if (item.isEmpty()) {
                request.getSession().setAttribute("orderError", "Không tìm thấy sản phẩm cần đánh giá.");
                response.sendRedirect(request.getContextPath() + "/orders/review?orderID=" + orderID);
                return;
            }
            if (item.get("ReviewID") != null) {
                request.getSession().setAttribute("orderMessage", "Sản phẩm này đã được đánh giá. Bạn có thể mua lại sản phẩm trong giỏ hàng.");
                response.sendRedirect(request.getContextPath() + "/orders/review?orderID=" + orderID);
                return;
            }
            request.setAttribute("reviewItem", item);
            request.getRequestDispatcher("/jsp/client/order/review-form.jsp").forward(request, response);
            return;
        }

        request.setAttribute("reviewItems", reviewDAO.findReviewableItems(account.getAccountID(), orderID));
        request.getRequestDispatcher("/jsp/client/order/review-list.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Account account = (Account) request.getSession().getAttribute("account");
        if ("/reviews/product/save".equals(request.getServletPath())) {
            saveProductReview(request, response, account);
            return;
        }
        int orderID = parseInt(request.getParameter("orderID"), 0);
        int orderDetailID = parseInt(request.getParameter("orderDetailID"), 0);
        int rating = Math.max(1, Math.min(5, parseInt(request.getParameter("rating"), 5)));
        String comment = buildComment(trim(request.getParameter("title")), trim(request.getParameter("comment")));

        try {
            List<String> images = uploadReviewImages(request);
            int reviewID = reviewDAO.saveReview(account.getAccountID(), orderID, orderDetailID, rating, comment, images);
            notifyMarketersNewReview(reviewID);
            request.getSession().setAttribute("orderMessage", "Cảm ơn bạn đã đánh giá sản phẩm.");
        } catch (IllegalStateException ex) {
            request.getSession().setAttribute("orderError",
                    ex.getMessage() == null ? "Không thể lưu đánh giá." : ex.getMessage());
        } catch (RuntimeException | IOException | ServletException ex) {
            String message = ex.getMessage() == null ? "Không thể lưu đánh giá. Vui lòng kiểm tra lại ảnh tải lên." : ex.getMessage();
            request.getSession().setAttribute("orderError", message);
        }

        response.sendRedirect(request.getContextPath() + "/orders/review?orderID=" + orderID);
    }

    private void saveProductReview(HttpServletRequest request, HttpServletResponse response, Account account)
            throws IOException, ServletException {
        int productID = parseInt(request.getParameter("productID"), 0);
        int variantID = parseInt(request.getParameter("variantID"), 0);
        int rating = Math.max(1, Math.min(5, parseInt(request.getParameter("rating"), 5)));
        String comment = buildComment(trim(request.getParameter("title")), trim(request.getParameter("comment")));

        try {
            List<String> images = uploadReviewImages(request);
            int reviewID = reviewDAO.saveProductReview(account.getAccountID(), productID, variantID > 0 ? variantID : null,
                    rating, comment, images);
            notifyMarketersNewReview(reviewID);
            request.getSession().setAttribute("productReviewMessage", "Cảm ơn bạn đã đánh giá sản phẩm.");
        } catch (IllegalStateException ex) {
            request.getSession().setAttribute("productReviewError",
                    ex.getMessage() == null ? "Không thể lưu đánh giá." : ex.getMessage());
        } catch (RuntimeException | IOException | ServletException ex) {
            String message = ex.getMessage() == null ? "Không thể lưu đánh giá. Vui lòng kiểm tra lại ảnh tải lên." : ex.getMessage();
            request.getSession().setAttribute("productReviewError", message);
        }

        if (productID <= 0) {
            response.sendRedirect(request.getContextPath() + "/products");
            return;
        }
        String redirect = request.getContextPath() + "/product-detail?id=" + productID;
        if (variantID > 0) {
            redirect += "&variantID=" + variantID;
        }
        response.sendRedirect(redirect + "#reviews");
    }

    private void notifyMarketersNewReview(int reviewID) {
        if (reviewID <= 0) {
            return;
        }
        try {
            Map<String, Object> info = reviewDAO.findReviewNotificationInfo(reviewID);
            String customerName = stringValue(info.get("FullName"));
            String productName = stringValue(info.get("ProductName"));
            int rating = numberValue(info.get("Rating"), 5);
            for (Integer accountID : notificationDAO.notifyNewReview(reviewID, customerName, productName, rating)) {
                RealtimeEndpoint.sendToAccount(accountID, new JSONObject()
                        .put("type", "notification_new")
                        .put("notificationType", "REVIEW_NEW")
                        .put("title", "Đánh giá mới")
                        .put("linkUrl", "/admin/reviews/detail?id=" + reviewID));
            }
        } catch (RuntimeException ignored) {
        }
    }

    private List<String> uploadReviewImages(HttpServletRequest request) throws IOException, ServletException {
        List<Part> imageParts = new ArrayList<>();
        for (Part part : request.getParts()) {
            if (!"reviewImages".equals(part.getName()) || part.getSize() == 0 || part.getSubmittedFileName() == null) {
                continue;
            }
            imageParts.add(part);
        }
        if (imageParts.size() > MAX_REVIEW_IMAGES) {
            throw new IOException("Bạn chỉ được tải tối đa 5 ảnh cho mỗi đánh giá.");
        }
        for (Part part : imageParts) {
            validateReviewImage(part);
        }
        List<String> imageUrls = new ArrayList<>();
        for (Part part : imageParts) {
            imageUrls.add(uploadImage(part));
        }
        return imageUrls;
    }

    private void validateReviewImage(Part part) throws IOException {
        if (part.getSize() > MAX_REVIEW_IMAGE_SIZE) {
            throw new IOException("Mỗi ảnh đánh giá không được vượt quá 2MB.");
        }
        String submittedName = Path.of(part.getSubmittedFileName()).getFileName().toString();
        String extension = "";
        int dotIndex = submittedName.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = submittedName.substring(dotIndex).toLowerCase(Locale.ROOT);
        }
        String contentType = part.getContentType() == null ? "" : part.getContentType().toLowerCase(Locale.ROOT);
        if (!extension.matches(REVIEW_IMAGE_EXTENSION_PATTERN) || (!contentType.isEmpty() && !contentType.startsWith("image/"))) {
            throw new IOException("Ảnh đánh giá chỉ hỗ trợ JPG, PNG, GIF hoặc WEBP.");
        }
    }

    private String uploadImage(Part part) throws IOException {
        String submittedName = Path.of(part.getSubmittedFileName()).getFileName().toString();
        String extension = "";
        int dotIndex = submittedName.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = submittedName.substring(dotIndex).toLowerCase(Locale.ROOT);
        }
        if (!extension.matches(REVIEW_IMAGE_EXTENSION_PATTERN)) {
            throw new IOException("Ảnh đánh giá chỉ hỗ trợ JPG, PNG, GIF hoặc WEBP.");
        }
        String fileName = "review-" + System.currentTimeMillis() + "-" + UUID.randomUUID() + extension;
        UploadStorage.save(part, getServletContext(), "reviews", fileName);
        return "reviews/" + fileName;
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private String stringValue(Object value) {
        return value == null ? "" : value.toString().trim();
    }

    private int numberValue(Object value, int defaultValue) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return parseInt(value == null ? null : value.toString(), defaultValue);
    }

    private String buildComment(String title, String comment) {
        if (title.isEmpty()) {
            return comment;
        }
        if (comment.isEmpty()) {
            return title;
        }
        return title + "\n\n" + comment;
    }

    private void moveFlash(HttpServletRequest request, String name) {
        Object value = request.getSession().getAttribute(name);
        if (value != null) {
            request.setAttribute(name, value);
            request.getSession().removeAttribute(name);
        }
    }
}
