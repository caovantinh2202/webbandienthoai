package controller;

import dao.CategoryDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import utils.IntegrationConfig;

@WebServlet(name = "ContactServlet", urlPatterns = {"/contact"})
public class ContactServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String shopName = configOrDefault("shop.name", "Aura Mobile");
        String shopAddress = configOrDefault("shop.address",
                "Đại học FPT, Khu Công nghệ cao Hòa Lạc, Thạch Thất, Hà Nội");
        String shopPhone = configOrDefault("shop.phone", "0123 456 789");
        String shopEmail = configOrDefault("shop.email", "support@phonestore.local");
        String shopHours = configOrDefault("shop.hours", "08:00 - 21:00, Thứ 2 - Chủ nhật");
        String mapQuery = URLEncoder.encode(shopAddress, StandardCharsets.UTF_8);
        String mapsApiKey = IntegrationConfig.get("maps.embedApiKey");
        String mapEmbedUrl = mapsApiKey.isEmpty()
                ? "https://www.google.com/maps?q=" + mapQuery + "&output=embed"
                : "https://www.google.com/maps/embed/v1/place?key="
                        + URLEncoder.encode(mapsApiKey, StandardCharsets.UTF_8) + "&q=" + mapQuery;

        request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());
        request.setAttribute("shopName", shopName);
        request.setAttribute("shopAddress", shopAddress);
        request.setAttribute("shopPhone", shopPhone);
        request.setAttribute("shopEmail", shopEmail);
        request.setAttribute("shopHours", shopHours);
        request.setAttribute("mapEmbedUrl", mapEmbedUrl);
        request.setAttribute("mapDirectionsUrl", "https://www.google.com/maps/dir/?api=1&destination=" + mapQuery);
        request.getRequestDispatcher("/jsp/client/contact/index.jsp").forward(request, response);
    }

    private String configOrDefault(String key, String defaultValue) {
        String value = IntegrationConfig.get(key);
        return value.isEmpty() ? defaultValue : value;
    }
}
