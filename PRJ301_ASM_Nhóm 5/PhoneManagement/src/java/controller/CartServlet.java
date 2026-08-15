package controller;

import dao.CartDAO;
import dao.CategoryDAO;
import dao.OrderDAO;
import dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import model.Account;
import model.CartItem;
import model.CartView;
import model.OrderItem;
import model.OrderSummary;
import model.ProductVariant;

@WebServlet(name = "CartServlet", urlPatterns = {"/cart"})
public class CartServlet extends HttpServlet {

    private final CartDAO cartDAO = new CartDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Account account = (Account) request.getSession().getAttribute("account");
        request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());
        request.setAttribute("cart", cartDAO.getCart(account.getAccountID()));
        Object selectedCartItemID = request.getSession().getAttribute("selectedCartItemID");
        if (selectedCartItemID != null) {
            request.setAttribute("selectedCartItemID", selectedCartItemID);
            request.getSession().removeAttribute("selectedCartItemID");
        }
        Object selectedCartItemIDsCsv = request.getSession().getAttribute("selectedCartItemIDsCsv");
        if (selectedCartItemIDsCsv != null) {
            request.setAttribute("selectedCartItemIDsCsv", selectedCartItemIDsCsv);
            request.getSession().removeAttribute("selectedCartItemIDsCsv");
        }
        moveFlash(request, "cartMessage");
        moveFlash(request, "cartError");
        request.getRequestDispatcher("/jsp/client/cart/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Account account = (Account) request.getSession().getAttribute("account");
        String action = request.getParameter("action");

        if ("add".equals(action)) {
            boolean buyNow = "true".equalsIgnoreCase(request.getParameter("buyNow"));
            boolean buyAgain = "true".equalsIgnoreCase(request.getParameter("buyAgain"));
            boolean ajax = isAjax(request) && !buyNow && !buyAgain;
            if (account == null || !account.isCustomer()) {
                if (ajax) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    writeCartJson(response, false, "Vui lòng đăng nhập để thêm sản phẩm vào giỏ hàng.", 0, BigDecimal.ZERO);
                    return;
                }
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            int variantID = parseInt(request.getParameter("variantID"), 0);
            int quantity = Math.max(1, parseInt(request.getParameter("quantity"), 1));
            try {
                ProductVariant variant = productDAO.findVariant(variantID);
                if (variant == null || variant.getStock() <= 0) {
                    if (ajax) {
                        writeCurrentCartJson(response, account.getAccountID(), false, "Sản phẩm này hiện đã hết hàng.");
                        return;
                    }
                    request.getSession().setAttribute("cartError", "Sản phẩm này hiện đã hết hàng.");
                } else if (cartDAO.getVariantQuantity(account.getAccountID(), variantID) + quantity > variant.getStock()) {
                    if (ajax) {
                        writeCurrentCartJson(response, account.getAccountID(), false, "Số lượng trong giỏ vượt quá tồn kho hiện có.");
                        return;
                    }
                    request.getSession().setAttribute("cartError", "Số lượng trong giỏ vượt quá tồn kho hiện có.");
                } else {
                    cartDAO.addItem(account.getAccountID(), variantID, quantity);
                    if (buyAgain) {
                        Integer cartItemID = cartDAO.findCartItemID(account.getAccountID(), variantID);
                        if (cartItemID != null) {
                            request.getSession().setAttribute("selectedCartItemID", cartItemID);
                        }
                    }
                    if (ajax) {
                        writeCurrentCartJson(response, account.getAccountID(), true, "Đã thêm sản phẩm vào giỏ hàng.");
                        return;
                    }
                    request.getSession().setAttribute("cartMessage",
                            buyAgain ? "Đã thêm lại sản phẩm vào giỏ hàng." : (buyNow ? "Sản phẩm đã sẵn sàng để thanh toán." : "Đã thêm sản phẩm vào giỏ hàng."));
                }
            } catch (RuntimeException ex) {
                log("Cannot add cart item for account " + account.getAccountID() + ", variant " + variantID, ex);
                if (ajax) {
                    response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                    try {
                        writeCurrentCartJson(response, account.getAccountID(), false,
                                "Không thêm được sản phẩm vào giỏ hàng. Vui lòng thử lại.");
                    } catch (RuntimeException cartEx) {
                        writeCartJson(response, false, "Không thêm được sản phẩm vào giỏ hàng. Vui lòng thử lại.",
                                0, BigDecimal.ZERO);
                    }
                    return;
                }
                request.getSession().setAttribute("cartError", "Không thêm được sản phẩm vào giỏ hàng. Vui lòng thử lại.");
            }
            response.sendRedirect(request.getContextPath() + (buyNow ? "/checkout" : "/cart"));
            return;
        }

        if ("buyAgainOrder".equals(action)) {
            if (account == null || !account.isCustomer()) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            int orderID = parseInt(request.getParameter("orderID"), 0);
            if (!orderDAO.belongsToCustomer(orderID, account.getAccountID())) {
                request.getSession().setAttribute("cartError", "Không tìm thấy đơn hàng cần mua lại.");
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }
            try {
                OrderSummary order = orderDAO.findOrderDetail(orderID);
                if (order == null || order.getItems().isEmpty()) {
                    request.getSession().setAttribute("cartError", "Đơn hàng này không có sản phẩm để mua lại.");
                } else {
                    String stockError = validateBuyAgainItems(account.getAccountID(), order.getItems());
                    if (stockError != null) {
                        request.getSession().setAttribute("cartError", stockError);
                    } else {
                        List<Integer> selectedCartItemIDs = new ArrayList<>();
                        for (OrderItem item : order.getItems()) {
                            cartDAO.addItem(account.getAccountID(), item.getVariantID(), item.getQuantity());
                            Integer cartItemID = cartDAO.findCartItemID(account.getAccountID(), item.getVariantID());
                            if (cartItemID != null) {
                                selectedCartItemIDs.add(cartItemID);
                            }
                        }
                        request.getSession().setAttribute("selectedCartItemIDsCsv", toSelectionCsv(selectedCartItemIDs));
                        request.getSession().setAttribute("cartMessage", "Đã thêm lại sản phẩm của đơn hàng vào giỏ hàng.");
                    }
                }
            } catch (RuntimeException ex) {
                log("Cannot buy again order " + orderID + " for account " + account.getAccountID(), ex);
                request.getSession().setAttribute("cartError", "Không thêm lại được sản phẩm vào giỏ hàng. Vui lòng thử lại.");
            }
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        if ("update".equals(action)) {
            int cartItemID = parseInt(request.getParameter("cartItemID"), 0);
            int quantity = Math.max(1, parseInt(request.getParameter("quantity"), 1));
            int stock = cartDAO.getCartItemStock(account.getAccountID(), cartItemID);
            cartDAO.updateQuantity(account.getAccountID(), cartItemID, quantity);
            String message = stock > 0 && quantity > stock
                    ? "Số lượng đã được giảm về mức tồn kho hiện có."
                    : "Đã cập nhật giỏ hàng.";
            if (isAjax(request)) {
                writeCartItemUpdateJson(response, account.getAccountID(), cartItemID, message);
                return;
            }
            if (stock > 0 && quantity > stock) {
                request.getSession().setAttribute("cartError", "Số lượng đã được giảm về mức tồn kho hiện có.");
            } else {
                request.getSession().setAttribute("cartMessage", "Đã cập nhật giỏ hàng.");
            }
        } else if ("remove".equals(action)) {
            int cartItemID = parseInt(request.getParameter("cartItemID"), 0);
            cartDAO.removeItem(account.getAccountID(), cartItemID);
            request.getSession().setAttribute("cartMessage", "Đã xóa sản phẩm khỏi giỏ hàng.");
        }

        response.sendRedirect(request.getContextPath() + "/cart");
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private boolean isAjax(HttpServletRequest request) {
        return "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"));
    }

    private String validateBuyAgainItems(int accountID, List<OrderItem> items) {
        for (OrderItem item : items) {
            ProductVariant variant = productDAO.findVariant(item.getVariantID());
            if (variant == null || variant.getStock() <= 0) {
                return "Sản phẩm \"" + item.getProductName() + "\" hiện đã hết hàng.";
            }
            int requestedQuantity = Math.max(1, item.getQuantity());
            int currentQuantity = cartDAO.getVariantQuantity(accountID, item.getVariantID());
            if (currentQuantity + requestedQuantity > variant.getStock()) {
                return "Số lượng mua lại của \"" + item.getProductName() + "\" vượt quá tồn kho hiện có.";
            }
        }
        return null;
    }

    private String toSelectionCsv(List<Integer> ids) {
        StringBuilder builder = new StringBuilder(",");
        for (Integer id : ids) {
            if (id != null) {
                builder.append(id).append(',');
            }
        }
        return builder.toString();
    }

    private void writeCurrentCartJson(HttpServletResponse response, int accountID, boolean success, String message)
            throws IOException {
        CartView cart = cartDAO.getCart(accountID);
        writeCartJson(response, success, message, cart.getTotalQuantity(), cart.getSubtotal());
    }

    private void writeCartJson(HttpServletResponse response, boolean success, String message,
            int itemCount, BigDecimal totalAmount) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{"
                + "\"success\":" + success
                + ",\"message\":\"" + jsonEscape(message) + "\""
                + ",\"cartItemCount\":" + itemCount
                + ",\"cartTotalAmount\":" + (totalAmount == null ? "0" : totalAmount.toPlainString())
                + "}");
    }

    private void writeCartItemUpdateJson(HttpServletResponse response, int accountID, int cartItemID, String message)
            throws IOException {
        CartView cart = cartDAO.getCart(accountID);
        CartItem updatedItem = null;
        for (CartItem item : cart.getItems()) {
            if (item.getCartItemID() == cartItemID) {
                updatedItem = item;
                break;
            }
        }
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{"
                + "\"success\":" + (updatedItem != null)
                + ",\"message\":\"" + jsonEscape(message) + "\""
                + ",\"cartItemCount\":" + cart.getTotalQuantity()
                + ",\"cartTotalAmount\":" + cart.getSubtotal().toPlainString()
                + ",\"cartItemID\":" + cartItemID
                + ",\"quantity\":" + (updatedItem == null ? 0 : updatedItem.getQuantity())
                + ",\"lineTotal\":" + (updatedItem == null ? "0" : updatedItem.getLineTotal().toPlainString())
                + ",\"originalLineTotal\":" + (updatedItem == null ? "0" : updatedItem.getOriginalLineTotal().toPlainString())
                + ",\"promotionSavings\":" + (updatedItem == null ? "0" : updatedItem.getPromotionSavings().toPlainString())
                + "}");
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

    private void moveFlash(HttpServletRequest request, String name) {
        Object value = request.getSession().getAttribute(name);
        if (value != null) {
            request.setAttribute(name, value);
            request.getSession().removeAttribute(name);
        }
    }
}
