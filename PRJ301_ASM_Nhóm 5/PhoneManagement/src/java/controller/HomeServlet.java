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
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Account;
import model.ProductSummary;

@WebServlet(name = "HomeServlet", urlPatterns = {"/home"})
public class HomeServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ClientMarketingDAO marketingDAO = new ClientMarketingDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final WishlistDAO wishlistDAO = new WishlistDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());

        List<ProductSummary> newArrivalProducts = productDAO.findNewArrivals(8);
        List<ProductSummary> bestSellerProducts = productDAO.findBestSelling(6);
        List<ProductSummary> saleProducts = productDAO.findSaleProducts(8);
        List<ProductSummary> randomProducts = productDAO.findRandomProducts(16);
        List<ProductSummary> allHomeProducts = mixedHomeProducts(8, saleProducts, bestSellerProducts,
                newArrivalProducts, randomProducts);

        Account account = request.getSession(false) == null ? null : (Account) request.getSession(false).getAttribute("account");
        if (account != null && account.isCustomer()) {
            markWishlisted(account, newArrivalProducts, bestSellerProducts, saleProducts, allHomeProducts);
        }

        request.setAttribute("heroBanners", marketingDAO.findActiveBanners("HOME_TOP", 5));
        request.setAttribute("offerBanners", marketingDAO.findActiveBanners("HOME_OFFER", 2));
        request.setAttribute("middleBanners", marketingDAO.findActiveBanners("HOME_MIDDLE", 2));
        request.setAttribute("allHomeProducts", allHomeProducts);
        request.setAttribute("newArrivalProducts", newArrivalProducts);
        request.setAttribute("bestSellerProducts", bestSellerProducts);
        request.setAttribute("saleProducts", saleProducts);
        request.getRequestDispatcher("/jsp/client/home/index.jsp").forward(request, response);
    }

    @SafeVarargs
    private final void markWishlisted(Account account, List<ProductSummary>... productGroups) {
        for (List<ProductSummary> products : productGroups) {
            wishlistDAO.markWishlisted(account.getAccountID(), products);
        }
    }

    @SafeVarargs
    private final List<ProductSummary> mixedHomeProducts(int limit, List<ProductSummary>... productGroups) {
        Map<Integer, ProductSummary> uniqueProducts = new LinkedHashMap<>();
        for (List<ProductSummary> products : productGroups) {
            int addedFromGroup = 0;
            for (ProductSummary product : products) {
                if (uniqueProducts.putIfAbsent(product.getProductID(), product) == null) {
                    addedFromGroup++;
                }
                if (addedFromGroup >= 2 && uniqueProducts.size() < limit) {
                    break;
                }
                if (uniqueProducts.size() >= limit) {
                    break;
                }
            }
            if (uniqueProducts.size() >= limit) {
                break;
            }
        }
        for (List<ProductSummary> products : productGroups) {
            for (ProductSummary product : products) {
                if (uniqueProducts.size() >= limit) {
                    break;
                }
                uniqueProducts.putIfAbsent(product.getProductID(), product);
            }
        }
        List<ProductSummary> result = new ArrayList<>(uniqueProducts.values());
        Collections.shuffle(result);
        return result.size() > limit ? new ArrayList<>(result.subList(0, limit)) : result;
    }
}
