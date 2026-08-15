package controller;

import dao.ShippingDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import model.Account;
import org.json.JSONArray;
import org.json.JSONObject;
import utils.GoshipService;

@WebServlet(name = "GoshipServlet", urlPatterns = {"/goship/rates", "/goship/webhook", "/goship/cities", "/goship/districts", "/goship/wards"})
public class GoshipServlet extends HttpServlet {

    private final GoshipService goshipService = new GoshipService();
    private final ShippingDAO shippingDAO = new ShippingDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        String path = request.getServletPath();
        JSONArray data;
        if ("/goship/districts".equals(path)) {
            data = goshipService.districts(trim(request.getParameter("cityId")));
        } else if ("/goship/wards".equals(path)) {
            data = goshipService.wards(trim(request.getParameter("districtId")));
        } else {
            data = goshipService.cities();
        }
        response.getWriter().write(new JSONObject().put("success", true).put("data", data).toString());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        if ("/goship/webhook".equals(request.getServletPath())) {
            handleWebhook(request, response);
            return;
        }
        handleRates(request, response);
    }

    private void handleRates(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Account account = request.getSession(false) == null
                ? null
                : (Account) request.getSession(false).getAttribute("account");
        if (account == null || !account.isCustomer()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(new JSONObject()
                    .put("success", false)
                    .put("message", "Vui lòng đăng nhập tài khoản khách hàng để tính phí giao hàng.")
                    .toString());
            return;
        }

        String provinceName = trim(request.getParameter("provinceName"));
        String districtName = trim(request.getParameter("districtName"));
        String wardName = trim(request.getParameter("wardName"));
        String provinceCode = trim(request.getParameter("provinceCode"));
        String districtCode = trim(request.getParameter("districtCode"));
        String wardCode = trim(request.getParameter("wardCode"));
        String addressLine = trim(request.getParameter("addressLine"));
        BigDecimal codAmount = parseMoney(request.getParameter("codAmount"));

        java.util.List<GoshipService.GoshipRate> rates = goshipService.quoteOptionsByCodes(provinceCode, districtCode,
                wardCode, provinceName, districtName, wardName, addressLine, codAmount, codAmount);
        GoshipService.GoshipRate rate = rates.get(0);
        JSONArray rateItems = new JSONArray();
        for (GoshipService.GoshipRate item : rates) {
            rateItems.put(new JSONObject()
                    .put("rateID", item.getRateID())
                    .put("fallback", item.isFallback())
                    .put("carrierName", item.getCarrierName())
                    .put("carrierShortName", item.getCarrierShortName())
                    .put("serviceName", item.getServiceName())
                    .put("expected", item.getExpected())
                    .put("shippingFee", item.getTotalFee()));
        }
        JSONObject json = new JSONObject()
                .put("success", true)
                .put("fallback", rate.isFallback())
                .put("rateID", rate.getRateID())
                .put("carrierName", rate.getCarrierName())
                .put("carrierShortName", rate.getCarrierShortName())
                .put("serviceName", rate.getServiceName())
                .put("expected", rate.getExpected())
                .put("shippingFee", rate.getTotalFee())
                .put("rates", rateItems);
        response.getWriter().write(json.toString());
    }

    private void handleWebhook(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String rawBody = readBody(request);
        if (!goshipService.verifyWebhook(request, rawBody)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write(new JSONObject().put("success", false).put("message", "Chữ ký không hợp lệ").toString());
            return;
        }
        boolean updated = shippingDAO.updateFromWebhook(rawBody);
        response.getWriter().write(new JSONObject().put("success", updated).toString());
    }

    private String readBody(HttpServletRequest request) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }

    private BigDecimal parseMoney(String value) {
        try {
            return new BigDecimal(value == null || value.trim().isEmpty() ? "0" : value.trim());
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
