package controller;

import dao.CategoryDAO;
import dao.ProductDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import model.ProductDetail;
import model.ProductSpecification;

@WebServlet(name = "CompareServlet", urlPatterns = {"/compare"})
public class CompareServlet extends HttpServlet {

    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<ProductDetail> products = new ArrayList<>();
        for (Integer productID : parseProductIDs(request.getParameter("ids"))) {
            ProductDetail product = productDAO.findDetail(productID);
            if (product != null) {
                products.add(product);
            }
        }

        request.setAttribute("navCategories", categoryDAO.findActiveWithProductCount());
        request.setAttribute("compareProducts", products);
        request.setAttribute("specRows", buildSpecRows(products));
        request.getRequestDispatcher("/jsp/client/compare/index.jsp").forward(request, response);
    }

    private Set<Integer> parseProductIDs(String rawIds) {
        Set<Integer> ids = new LinkedHashSet<>();
        if (rawIds == null || rawIds.trim().isEmpty()) {
            return ids;
        }
        for (String part : rawIds.split(",")) {
            if (ids.size() >= 3) {
                break;
            }
            int id = parseInt(part, 0);
            if (id > 0) {
                ids.add(id);
            }
        }
        return ids;
    }

    private List<Map<String, Object>> buildSpecRows(List<ProductDetail> products) {
        LinkedHashMap<String, List<String>> rows = new LinkedHashMap<>();
        addRow(rows, "Thương hiệu", products, product -> valueOrDash(product.getBrandName()));
        addRow(rows, "Danh mục", products, product -> valueOrDash(product.getCategoryName()));
        addRow(rows, "Còn lại", products, product -> product.getTotalStock() + " sản phẩm");
        addRow(rows, "Đã bán", products, product -> String.valueOf(product.getSoldQuantity()));

        LinkedHashSet<String> specNames = new LinkedHashSet<>();
        for (ProductDetail product : products) {
            for (ProductSpecification spec : product.getSpecifications()) {
                specNames.add(spec.getSpecName());
            }
        }
        for (String specName : specNames) {
            addRow(rows, specName, products, product -> findSpecValue(product, specName));
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, List<String>> entry : rows.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", entry.getKey());
            row.put("values", entry.getValue());
            result.add(row);
        }
        return result;
    }

    private void addRow(LinkedHashMap<String, List<String>> rows, String name, List<ProductDetail> products,
            ProductValueReader reader) {
        List<String> values = new ArrayList<>();
        for (ProductDetail product : products) {
            values.add(reader.read(product));
        }
        rows.put(name, values);
    }

    private String findSpecValue(ProductDetail product, String specName) {
        for (ProductSpecification spec : product.getSpecifications()) {
            if (specName.equals(spec.getSpecName())) {
                return valueOrDash(spec.getSpecValue());
            }
        }
        return "-";
    }

    private String valueOrDash(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value.trim();
    }

    private int parseInt(String value, int defaultValue) {
        try {
            return value == null ? defaultValue : Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private interface ProductValueReader {
        String read(ProductDetail product);
    }
}
