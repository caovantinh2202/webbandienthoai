package filter;

import dao.CartDAO;
import dao.ProductDAO;
import dao.WishlistDAO;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import model.Account;
import model.CartView;

public class ClientContextFilter implements Filter {

    private final CartDAO cartDAO = new CartDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final WishlistDAO wishlistDAO = new WishlistDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String path = httpRequest.getServletPath();
        if (!path.startsWith("/assets") && !path.startsWith("/WEB-INF")) {
            httpRequest.setAttribute("cartItemCount", 0);
            httpRequest.setAttribute("cartTotalAmount", BigDecimal.ZERO);
            httpRequest.setAttribute("wishlistCount", 0);
            if (!path.startsWith("/admin") && !path.startsWith("/jsp/admin") && !path.startsWith("/support-chat")) {
                try {
                    httpRequest.setAttribute("navCategoryBrandMap", productDAO.findActiveBrandsGroupedByCategory());
                } catch (RuntimeException ignored) {
                    httpRequest.setAttribute("navCategoryBrandMap", java.util.Collections.emptyMap());
                }
            }
            Account account = httpRequest.getSession(false) == null
                    ? null
                    : (Account) httpRequest.getSession(false).getAttribute("account");
            if (account != null && account.isCustomer()) {
                try {
                    CartView cart = cartDAO.getCart(account.getAccountID());
                    httpRequest.setAttribute("cartItemCount", cart.getTotalQuantity());
                    httpRequest.setAttribute("cartTotalAmount", cart.getSubtotal());
                    httpRequest.setAttribute("wishlistCount", wishlistDAO.count(account.getAccountID()));
                } catch (RuntimeException ignored) {
                    httpRequest.setAttribute("cartItemCount", 0);
                    httpRequest.setAttribute("cartTotalAmount", BigDecimal.ZERO);
                    httpRequest.setAttribute("wishlistCount", 0);
                }
            }
        }
        chain.doFilter(request, response);
    }
}
