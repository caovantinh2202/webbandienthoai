package controller;

import dao.AdminCatalogDAO;
import dao.AdminInventoryDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import model.Account;

@WebServlet(name = "AdminInventoryServlet", urlPatterns = {
    "/admin/suppliers", "/admin/suppliers/new", "/admin/suppliers/edit", "/admin/suppliers/save", "/admin/suppliers/delete",
    "/admin/imports", "/admin/imports/new", "/admin/imports/edit", "/admin/imports/save", "/admin/imports/detail",
    "/admin/imports/add-detail", "/admin/imports/delete-detail", "/admin/imports/complete", "/admin/imports/cancel",
    "/admin/inventory-transactions"
})
public class AdminInventoryServlet extends AdminServletSupport {

    private final AdminInventoryDAO inventoryDAO = new AdminInventoryDAO();
    private final AdminCatalogDAO catalogDAO = new AdminCatalogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!requireRoles(request, response, "Admin")) {
            return;
        }
        String path = request.getServletPath();
        switch (path) {
            case "/admin/suppliers":
            case "/admin/suppliers/new":
            case "/admin/suppliers/edit":
                response.sendRedirect(request.getContextPath() + "/admin/imports");
                break;
            case "/admin/imports":
                showImports(request, response);
                break;
            case "/admin/imports/new":
            case "/admin/imports/edit":
                response.sendRedirect(request.getContextPath() + "/admin/imports");
                break;
            case "/admin/imports/detail":
                showImportDetail(request, response);
                break;
            case "/admin/inventory-transactions":
                showTransactions(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/imports");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!requireRoles(request, response, "Admin")) {
            return;
        }
        Account account = currentAccount(request);
        String path = request.getServletPath();
        switch (path) {
            case "/admin/suppliers/save":
            case "/admin/suppliers/delete":
                response.sendRedirect(request.getContextPath() + "/admin/imports");
                break;
            case "/admin/imports/save":
                response.sendRedirect(request.getContextPath() + "/admin/imports");
                break;
            case "/admin/imports/add-detail":
                try {
                    int variantID = addImportDetail(request, account);
                    flashSuccess(request, "Đã nhập thêm tồn kho.");
                    response.sendRedirect(request.getContextPath() + "/admin/imports/detail?id=" + variantID);
                } catch (AdminValidationException ex) {
                    flashErrors(request, ex.getErrors());
                    response.sendRedirect(request.getContextPath() + "/admin/imports/detail?id=" + parseInt(request.getParameter("variantID"), 0));
                } catch (RuntimeException ex) {
                    flashError(request, friendlyDataError(ex, "Không nhập được tồn kho."));
                    response.sendRedirect(request.getContextPath() + "/admin/imports/detail?id=" + parseInt(request.getParameter("variantID"), 0));
                }
                break;
            case "/admin/imports/delete-detail":
            case "/admin/imports/complete":
            case "/admin/imports/cancel":
                response.sendRedirect(request.getContextPath() + "/admin/imports");
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/imports");
                break;
        }
    }

    private void showSuppliers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/suppliers");
        request.setAttribute("summaryCards", inventoryDAO.supplierSummaryCards());
        request.setAttribute("pageData", inventoryDAO.listSuppliers(param(request, "keyword"), param(request, "status"),
                param(request, "sort"), param(request, "direction"), parseInt(request.getParameter("page"), 1)));
        request.getRequestDispatcher("/jsp/admin/inventory/suppliers.jsp").forward(request, response);
    }

    private void showSupplierForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setEdit(request, "supplier", inventoryDAO.findSupplier(parseInt(request.getParameter("id"), 0)));
        request.getRequestDispatcher("/jsp/admin/inventory/supplier-form.jsp").forward(request, response);
    }

    private void showImports(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/imports");
        request.setAttribute("summaryCards", inventoryDAO.inventoryStockSummaryCards());
        request.setAttribute("pageData", inventoryDAO.listInventoryVariants(param(request, "keyword"),
                parseNullableInt(request.getParameter("categoryID")), parseNullableInt(request.getParameter("brandID")),
                param(request, "stockStatus"), param(request, "sort"), param(request, "direction"),
                parseInt(request.getParameter("page"), 1)));
        request.setAttribute("categoryOptions", catalogDAO.listCategoryOptions());
        request.setAttribute("brandOptions", catalogDAO.listBrandOptions());
        request.getRequestDispatcher("/jsp/admin/inventory/imports.jsp").forward(request, response);
    }

    private void showImportForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("supplierOptions", inventoryDAO.listSupplierOptions());
        setEdit(request, "importReceipt", inventoryDAO.findImport(parseInt(request.getParameter("id"), 0)));
        request.getRequestDispatcher("/jsp/admin/inventory/import-form.jsp").forward(request, response);
    }

    private void showImportDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int variantID = parseInt(request.getParameter("id"), 0);
        Map<String, Object> variant = inventoryDAO.findInventoryVariant(variantID);
        if (variant.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/imports");
            return;
        }
        List<Map<String, Object>> history = inventoryDAO.listImportHistoryForVariant(variantID);
        int totalQuantity = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Map<String, Object> item : history) {
            Object quantity = item.get("QuantityChange");
            if (quantity instanceof Number) {
                totalQuantity += ((Number) quantity).intValue();
            }
            Object lineTotal = item.get("LineTotal");
            if (lineTotal instanceof BigDecimal) {
                totalAmount = totalAmount.add((BigDecimal) lineTotal);
            }
        }
        request.setAttribute("inventoryVariant", variant);
        request.setAttribute("importHistory", history);
        request.setAttribute("historyTotalQuantity", totalQuantity);
        request.setAttribute("historyTotalAmount", totalAmount);
        request.getRequestDispatcher("/jsp/admin/inventory/import-detail.jsp").forward(request, response);
    }

    private void showTransactions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/inventory-transactions");
        request.setAttribute("summaryCards", inventoryDAO.inventoryTransactionSummaryCards());
        request.setAttribute("pageData", inventoryDAO.listInventoryTransactions(param(request, "keyword"),
                parseNullableInt(request.getParameter("variantID")), param(request, "type"),
                param(request, "sort"), param(request, "direction"), parseInt(request.getParameter("page"), 1)));
        request.setAttribute("variantOptions", catalogDAO.listVariantOptions(null));
        request.getRequestDispatcher("/jsp/admin/inventory/transactions.jsp").forward(request, response);
    }

    private int addImportDetail(HttpServletRequest request, Account account) {
        int variantID = parseInt(request.getParameter("variantID"), 0);
        String profitMarginValue = param(request, "profitMargin");
        String quantityValue = param(request, "quantity");
        String unitCostValue = param(request, "unitCost");
        String manualSellingValue = param(request, "manualSellingPrice");
        boolean manualPrice = checkbox(request, "manualPrice");

        List<String> errors = new ArrayList<>();
        validatePositiveId(errors, variantID, "biến thể");
        int quantity = 0;
        if (quantityValue.isEmpty()) {
            errors.add("Số lượng nhập không được để trống.");
        } else {
            quantity = parseInt(quantityValue, -1);
            if (quantity <= 0) {
                errors.add("Số lượng nhập phải lớn hơn 0.");
            }
        }
        BigDecimal unitCost = parseDecimalForValidation(errors, unitCostValue, "Giá vốn", true);
        BigDecimal profitMargin = profitMarginValue.isEmpty() ? null
                : parseDecimalForValidation(errors, profitMarginValue, "Tỷ lệ lợi nhuận", false);
        BigDecimal manualSellingPrice = null;
        if (manualPrice) {
            manualSellingPrice = parseDecimalForValidation(errors, manualSellingValue, "Giá bán thủ công", true);
        }
        validateNonNegativeDecimal(errors, unitCost, "Giá vốn");
        validateNonNegativeDecimal(errors, profitMargin, "Tỷ lệ lợi nhuận");
        validateNonNegativeDecimal(errors, manualSellingPrice, "Giá bán thủ công");
        validateOrThrow(errors);

        inventoryDAO.importVariantStock(variantID, quantity, unitCost, profitMargin, manualSellingPrice,
                manualPrice, account.getAccountID());
        return variantID;
    }

    private void setEdit(HttpServletRequest request, String name, Map<String, Object> value) {
        if (value != null && !value.isEmpty()) {
            request.setAttribute(name, value);
        }
    }
}
