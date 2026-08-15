package controller;

import dao.AdminCatalogDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import model.Account;
import utils.TextUtil;
import utils.UploadStorage;

@WebServlet(name = "AdminCatalogServlet", urlPatterns = {
    "/admin/categories", "/admin/categories/new", "/admin/categories/edit", "/admin/categories/save", "/admin/categories/delete",
    "/admin/brands", "/admin/brands/new", "/admin/brands/edit", "/admin/brands/save", "/admin/brands/delete",
    "/admin/products", "/admin/products/new", "/admin/products/edit", "/admin/products/save", "/admin/products/delete",
    "/admin/product-config", "/admin/product-config/attribute/new", "/admin/product-config/attribute/edit",
    "/admin/product-config/values", "/admin/product-config/categories",
    "/admin/attributes", "/admin/attributes/new", "/admin/attributes/edit", "/admin/attributes/save", "/admin/attributes/delete",
    "/admin/attribute-values", "/admin/attribute-values/new", "/admin/attribute-values/edit", "/admin/attribute-values/save", "/admin/attribute-values/delete",
    "/admin/category-attributes", "/admin/category-attributes/new", "/admin/category-attributes/save", "/admin/category-attributes/delete",
    "/admin/variants", "/admin/variants/new", "/admin/variants/edit", "/admin/variants/save", "/admin/variants/generate", "/admin/variants/quick-save", "/admin/variants/delete",
    "/admin/product-images", "/admin/product-images/new", "/admin/product-images/edit", "/admin/product-images/save", "/admin/product-images/delete",
    "/admin/specifications", "/admin/specifications/new", "/admin/specifications/edit", "/admin/specifications/save", "/admin/specifications/delete"
})
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 10 * 1024 * 1024)
public class AdminCatalogServlet extends AdminServletSupport {

    private final AdminCatalogDAO catalogDAO = new AdminCatalogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!requireRoles(request, response, "Admin")) {
            return;
        }
        String path = request.getServletPath();
        switch (path) {
            case "/admin/categories":
                showCategories(request, response);
                break;
            case "/admin/categories/new":
            case "/admin/categories/edit":
                showCategoryForm(request, response);
                break;
            case "/admin/brands":
                showBrands(request, response);
                break;
            case "/admin/brands/new":
            case "/admin/brands/edit":
                showBrandForm(request, response);
                break;
            case "/admin/products":
                showProducts(request, response);
                break;
            case "/admin/products/new":
            case "/admin/products/edit":
                showProductForm(request, response);
                break;
            case "/admin/product-config":
                showProductConfig(request, response);
                break;
            case "/admin/product-config/attribute/new":
            case "/admin/product-config/attribute/edit":
                showProductConfigAttributeForm(request, response);
                break;
            case "/admin/product-config/values":
                showProductConfigValues(request, response);
                break;
            case "/admin/product-config/categories":
                showProductConfigCategories(request, response);
                break;
            case "/admin/attributes":
                showAttributes(request, response);
                break;
            case "/admin/attributes/new":
            case "/admin/attributes/edit":
                showAttributeForm(request, response);
                break;
            case "/admin/attribute-values":
                showAttributeValues(request, response);
                break;
            case "/admin/attribute-values/new":
            case "/admin/attribute-values/edit":
                showAttributeValueForm(request, response);
                break;
            case "/admin/category-attributes":
                showCategoryAttributes(request, response);
                break;
            case "/admin/category-attributes/new":
                showCategoryAttributeForm(request, response);
                break;
            case "/admin/variants":
                showVariants(request, response);
                break;
            case "/admin/variants/new":
            case "/admin/variants/edit":
                showVariantForm(request, response);
                break;
            case "/admin/product-images":
                showImages(request, response);
                break;
            case "/admin/product-images/new":
            case "/admin/product-images/edit":
                showImageForm(request, response);
                break;
            case "/admin/specifications":
                showSpecifications(request, response);
                break;
            case "/admin/specifications/new":
            case "/admin/specifications/edit":
                showSpecificationForm(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/products");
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
        String fallbackRedirect = redirectBack(request, "/admin/products");
        try {
            switch (path) {
            case "/admin/categories/save":
                saveCategory(request, account);
                flashSuccess(request, "Đã lưu danh mục.");
                response.sendRedirect(request.getContextPath() + "/admin/categories");
                break;
            case "/admin/categories/delete":
                catalogDAO.softDeleteCategory(parseInt(request.getParameter("id"), 0), account.getAccountID());
                response.sendRedirect(redirectBack(request, "/admin/categories"));
                break;
            case "/admin/brands/save":
                saveBrand(request, account);
                flashSuccess(request, "Đã lưu hãng sản xuất.");
                response.sendRedirect(request.getContextPath() + "/admin/brands");
                break;
            case "/admin/brands/delete":
                catalogDAO.softDeleteBrand(parseInt(request.getParameter("id"), 0), account.getAccountID());
                response.sendRedirect(redirectBack(request, "/admin/brands"));
                break;
            case "/admin/products/save":
                int productID = saveProduct(request, account);
                flashSuccess(request, "Đã lưu sản phẩm.");
                response.sendRedirect(productSaveRedirect(request, productID));
                break;
            case "/admin/products/delete":
                catalogDAO.softDeleteProduct(parseInt(request.getParameter("id"), 0), account.getAccountID());
                response.sendRedirect(redirectBack(request, "/admin/products"));
                break;
            case "/admin/attributes/save":
                saveAttribute(request, account);
                flashSuccess(request, "Đã lưu thuộc tính.");
                response.sendRedirect(catalogSaveRedirect(request, "/admin/attributes"));
                break;
            case "/admin/attributes/delete":
                catalogDAO.softDeleteAttribute(parseInt(request.getParameter("id"), 0), account.getAccountID());
                response.sendRedirect("config".equals(param(request, "returnTo"))
                        ? catalogSaveRedirect(request, "/admin/attributes")
                        : redirectBack(request, "/admin/attributes"));
                break;
            case "/admin/attribute-values/save":
                saveAttributeValue(request, account);
                flashSuccess(request, "Đã lưu giá trị thuộc tính.");
                response.sendRedirect(catalogSaveRedirect(request, "/admin/attribute-values"));
                break;
            case "/admin/attribute-values/delete":
                catalogDAO.softDeleteAttributeValue(parseInt(request.getParameter("id"), 0), account.getAccountID());
                response.sendRedirect("config".equals(param(request, "returnTo"))
                        ? catalogSaveRedirect(request, "/admin/attribute-values")
                        : redirectBack(request, "/admin/attribute-values"));
                break;
            case "/admin/category-attributes/save":
                saveCategoryAttribute(request);
                flashSuccess(request, "Đã lưu cấu hình thuộc tính.");
                response.sendRedirect(catalogSaveRedirect(request, "/admin/category-attributes"));
                break;
            case "/admin/category-attributes/delete":
                catalogDAO.deleteCategoryAttribute(parseInt(request.getParameter("id"), 0));
                response.sendRedirect("config".equals(param(request, "returnTo"))
                        ? catalogSaveRedirect(request, "/admin/category-attributes")
                        : redirectBack(request, "/admin/category-attributes"));
                break;
            case "/admin/variants/save":
                saveVariant(request, account);
                flashSuccess(request, "Đã lưu biến thể.");
                response.sendRedirect(catalogSaveRedirect(request, "/admin/variants"));
                break;
            case "/admin/variants/generate":
                generateVariants(request, account);
                flashSuccess(request, "Đã tạo các biến thể hợp lệ.");
                response.sendRedirect(catalogSaveRedirect(request, "/admin/variants"));
                break;
            case "/admin/variants/quick-save":
                saveVariantQuick(request, account);
                flashSuccess(request, "Đã cập nhật nhanh biến thể.");
                response.sendRedirect(catalogSaveRedirect(request, "/admin/variants"));
                break;
            case "/admin/variants/delete":
                catalogDAO.softDeleteVariant(parseInt(request.getParameter("id"), 0), account.getAccountID());
                response.sendRedirect(redirectBack(request, "/admin/variants"));
                break;
            case "/admin/product-images/save":
                saveImage(request, account);
                flashSuccess(request, "Đã lưu ảnh sản phẩm.");
                response.sendRedirect(catalogSaveRedirect(request, "/admin/product-images"));
                break;
            case "/admin/product-images/delete":
                catalogDAO.softDeleteImage(parseInt(request.getParameter("id"), 0), account.getAccountID());
                response.sendRedirect(redirectBack(request, "/admin/product-images"));
                break;
            case "/admin/specifications/save":
                saveSpecification(request);
                flashSuccess(request, "Đã lưu thông số kỹ thuật.");
                response.sendRedirect(catalogSaveRedirect(request, "/admin/specifications"));
                break;
            case "/admin/specifications/delete":
                catalogDAO.deleteSpecification(parseInt(request.getParameter("id"), 0));
                response.sendRedirect(redirectBack(request, "/admin/specifications"));
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/products");
                break;
            }
        } catch (AdminValidationException ex) {
            flashErrors(request, ex.getErrors());
            response.sendRedirect(fallbackRedirect);
        } catch (ServletException ex) {
            flashError(request, "Không đọc được dữ liệu upload.");
            response.sendRedirect(fallbackRedirect);
        } catch (IOException | RuntimeException ex) {
            flashError(request, friendlyDataError(ex, ex.getMessage() == null ? "Không lưu được dữ liệu cửa hàng." : ex.getMessage()));
            response.sendRedirect(fallbackRedirect);
        }
    }

    private void showCategories(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/categories");
        request.setAttribute("summaryCards", catalogDAO.categorySummaryCards());
        request.setAttribute("pageData", catalogDAO.listCategories(param(request, "keyword"), param(request, "status"),
                param(request, "sort"), param(request, "direction"), parseInt(request.getParameter("page"), 1)));
        request.getRequestDispatcher("/jsp/admin/catalog/categories.jsp").forward(request, response);
    }

    private void showCategoryForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("categoryOptions", catalogDAO.listCategoryOptions());
        setEdit(request, "category", catalogDAO.findCategory(parseInt(request.getParameter("id"), 0)));
        request.getRequestDispatcher("/jsp/admin/catalog/category-form.jsp").forward(request, response);
    }

    private void showBrands(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/brands");
        request.setAttribute("summaryCards", catalogDAO.brandSummaryCards());
        request.setAttribute("pageData", catalogDAO.listBrands(param(request, "keyword"), param(request, "status"),
                param(request, "sort"), param(request, "direction"), parseInt(request.getParameter("page"), 1)));
        request.getRequestDispatcher("/jsp/admin/catalog/brands.jsp").forward(request, response);
    }

    private void showBrandForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setEdit(request, "brand", catalogDAO.findBrand(parseInt(request.getParameter("id"), 0)));
        request.getRequestDispatcher("/jsp/admin/catalog/brand-form.jsp").forward(request, response);
    }

    private void showProducts(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/products");
        request.setAttribute("summaryCards", catalogDAO.productSummaryCards());
        request.setAttribute("pageData", catalogDAO.listProducts(param(request, "keyword"),
                parseNullableInt(request.getParameter("categoryID")), parseNullableInt(request.getParameter("brandID")),
                param(request, "stockFilter"), param(request, "status"), param(request, "sort"), param(request, "direction"),
                parseInt(request.getParameter("page"), 1)));
        request.setAttribute("categoryOptions", catalogDAO.listCategoryOptions());
        request.setAttribute("brandOptions", catalogDAO.listBrandOptions());
        request.getRequestDispatcher("/jsp/admin/catalog/products.jsp").forward(request, response);
    }

    private void showProductForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int productID = parseInt(request.getParameter("id"), 0);
        Map<String, Object> product = catalogDAO.findProduct(productID);
        request.setAttribute("categoryOptions", catalogDAO.listCategoryOptions());
        request.setAttribute("brandOptions", catalogDAO.listBrandOptions());
        request.setAttribute("activeProductTab", param(request, "tab").isEmpty() ? "info" : param(request, "tab"));
        request.setAttribute("attributeGroups", new ArrayList<Map<String, Object>>());
        setEdit(request, "product", product);
        if (!product.isEmpty()) {
            request.setAttribute("attributeGroups",
                    groupAttributeValues(catalogDAO.listAttributesWithValuesForCategory(numberValue(product.get("CategoryID")))));
            request.setAttribute("productVariants", catalogDAO.listVariantsForProduct(productID));
            request.setAttribute("variantAttributeSelections", catalogDAO.listVariantAttributeSelectionsForProduct(productID));
            request.setAttribute("productImages", catalogDAO.listImagesForProduct(productID));
            request.setAttribute("productSpecifications", catalogDAO.listSpecificationsForProduct(productID));
            request.setAttribute("variantOptions", catalogDAO.listVariantOptions(productID));
            request.setAttribute("productCompletion", catalogDAO.productCompletion(productID));
        }
        request.getRequestDispatcher("/jsp/admin/catalog/product-form.jsp").forward(request, response);
    }

    private void showProductConfig(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/product-config");
        request.setAttribute("summaryCards", catalogDAO.productConfigSummaryCards());
        request.setAttribute("pageData", catalogDAO.listAttributesForConfig(param(request, "keyword"),
                param(request, "status"), param(request, "sort"), param(request, "direction"),
                parseInt(request.getParameter("page"), 1)));
        request.setAttribute("attributesMissingValues", catalogDAO.attributesMissingValues());
        request.getRequestDispatcher("/jsp/admin/catalog/product-config.jsp").forward(request, response);
    }

    private void showProductConfigAttributeForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setEdit(request, "attribute", catalogDAO.findAttribute(parseInt(request.getParameter("id"), 0)));
        request.getRequestDispatcher("/jsp/admin/catalog/product-config-attribute-form.jsp").forward(request, response);
    }

    private void showProductConfigValues(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int attributeID = parseInt(request.getParameter("attributeID"), 0);
        Map<String, Object> attribute = catalogDAO.findAttributeConfig(attributeID);
        if (attribute.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/product-config");
            return;
        }
        request.setAttribute("attribute", attribute);
        request.setAttribute("attributeValues", catalogDAO.listAttributeValuesByAttribute(attributeID));
        request.getRequestDispatcher("/jsp/admin/catalog/product-config-values.jsp").forward(request, response);
    }

    private void showProductConfigCategories(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int attributeID = parseInt(request.getParameter("attributeID"), 0);
        Map<String, Object> attribute = catalogDAO.findAttributeConfig(attributeID);
        if (attribute.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/product-config");
            return;
        }
        request.setAttribute("attribute", attribute);
        request.setAttribute("categoryOptions", catalogDAO.listCategoryOptions());
        request.setAttribute("categoryAssignments", catalogDAO.listCategoryAttributesByAttribute(attributeID));
        request.getRequestDispatcher("/jsp/admin/catalog/product-config-categories.jsp").forward(request, response);
    }

    private void showAttributes(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/attributes");
        request.setAttribute("summaryCards", catalogDAO.attributeSummaryCards());
        request.setAttribute("pageData", catalogDAO.listAttributes(param(request, "keyword"), param(request, "status"),
                param(request, "sort"), param(request, "direction"), parseInt(request.getParameter("page"), 1)));
        request.getRequestDispatcher("/jsp/admin/catalog/attributes.jsp").forward(request, response);
    }

    private void showAttributeForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setEdit(request, "attribute", catalogDAO.findAttribute(parseInt(request.getParameter("id"), 0)));
        request.getRequestDispatcher("/jsp/admin/catalog/attribute-form.jsp").forward(request, response);
    }

    private void showAttributeValues(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/attribute-values");
        request.setAttribute("summaryCards", catalogDAO.attributeValueSummaryCards());
        request.setAttribute("pageData", catalogDAO.listAttributeValues(param(request, "keyword"),
                parseNullableInt(request.getParameter("attributeID")), param(request, "status"),
                param(request, "sort"), param(request, "direction"), parseInt(request.getParameter("page"), 1)));
        request.setAttribute("attributeOptions", catalogDAO.listAttributeOptions());
        request.getRequestDispatcher("/jsp/admin/catalog/attribute-values.jsp").forward(request, response);
    }

    private void showAttributeValueForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("attributeOptions", catalogDAO.listAttributeOptions());
        setEdit(request, "attributeValue", catalogDAO.findAttributeValue(parseInt(request.getParameter("id"), 0)));
        request.getRequestDispatcher("/jsp/admin/catalog/attribute-value-form.jsp").forward(request, response);
    }

    private void showCategoryAttributes(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/category-attributes");
        request.setAttribute("summaryCards", catalogDAO.categoryAttributeSummaryCards());
        request.setAttribute("pageData", catalogDAO.listCategoryAttributes(parseNullableInt(request.getParameter("categoryID")),
                param(request, "keyword"), param(request, "sort"), param(request, "direction"),
                parseInt(request.getParameter("page"), 1)));
        request.setAttribute("categoryOptions", catalogDAO.listCategoryOptions());
        request.setAttribute("attributeOptions", catalogDAO.listAttributeOptions());
        request.getRequestDispatcher("/jsp/admin/catalog/category-attributes.jsp").forward(request, response);
    }

    private void showCategoryAttributeForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("categoryOptions", catalogDAO.listCategoryOptions());
        request.setAttribute("attributeOptions", catalogDAO.listAttributeOptions());
        request.getRequestDispatcher("/jsp/admin/catalog/category-attribute-form.jsp").forward(request, response);
    }

    private void showVariants(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/variants");
        request.setAttribute("summaryCards", catalogDAO.variantSummaryCards());
        request.setAttribute("pageData", catalogDAO.listVariants(param(request, "keyword"),
                parseNullableInt(request.getParameter("productID")), param(request, "status"), param(request, "stockFilter"),
                param(request, "sort"), param(request, "direction"), parseInt(request.getParameter("page"), 1)));
        request.setAttribute("productOptions", catalogDAO.listProductOptions());
        request.getRequestDispatcher("/jsp/admin/catalog/variants.jsp").forward(request, response);
    }

    private void showVariantForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("productOptions", catalogDAO.listProductOptions());
        int id = parseInt(request.getParameter("id"), 0);
        Map<String, Object> variant = catalogDAO.findVariantAdmin(id);
        setEdit(request, "variant", variant);
        int productID = numberValue(variant.get("ProductID"));
        if (productID <= 0) {
            productID = parseInt(request.getParameter("productID"), 0);
        }
        Map<String, Object> product = productID > 0 ? catalogDAO.findProduct(productID) : new LinkedHashMap<>();
        request.setAttribute("attributeGroups", product.isEmpty()
                ? groupAttributeValues(catalogDAO.listAttributesWithValues())
                : groupAttributeValues(catalogDAO.listAttributesWithValuesForCategory(numberValue(product.get("CategoryID")))));
        request.setAttribute("variantAttributeValues", id > 0 ? catalogDAO.findVariantAttributeValues(id) : new LinkedHashMap<>());
        request.getRequestDispatcher("/jsp/admin/catalog/variant-form.jsp").forward(request, response);
    }

    private void showImages(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/product-images");
        request.setAttribute("summaryCards", catalogDAO.imageSummaryCards());
        Integer productID = parseNullableInt(request.getParameter("productID"));
        request.setAttribute("pageData", catalogDAO.listImages(param(request, "keyword"), productID,
                param(request, "status"), param(request, "sort"), param(request, "direction"),
                parseInt(request.getParameter("page"), 1)));
        request.setAttribute("productOptions", catalogDAO.listProductOptions());
        request.getRequestDispatcher("/jsp/admin/catalog/product-images.jsp").forward(request, response);
    }

    private void showImageForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Map<String, Object> image = catalogDAO.findImage(parseInt(request.getParameter("id"), 0));
        Integer productID = parseNullableInt(request.getParameter("productID"));
        if (productID == null && image.get("ProductID") instanceof Number) {
            productID = ((Number) image.get("ProductID")).intValue();
        }
        request.setAttribute("productOptions", catalogDAO.listProductOptions());
        request.setAttribute("variantOptions", catalogDAO.listVariantOptions(productID));
        request.setAttribute("selectedProductID", productID);
        setEdit(request, "image", image);
        request.getRequestDispatcher("/jsp/admin/catalog/product-image-form.jsp").forward(request, response);
    }

    private void showSpecifications(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/specifications");
        request.setAttribute("summaryCards", catalogDAO.specificationSummaryCards());
        request.setAttribute("pageData", catalogDAO.listSpecifications(param(request, "keyword"),
                parseNullableInt(request.getParameter("productID")), param(request, "sort"), param(request, "direction"),
                parseInt(request.getParameter("page"), 1)));
        request.setAttribute("productOptions", catalogDAO.listProductOptions());
        request.getRequestDispatcher("/jsp/admin/catalog/specifications.jsp").forward(request, response);
    }

    private void showSpecificationForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setAttribute("productOptions", catalogDAO.listProductOptions());
        setEdit(request, "specification", catalogDAO.findSpecification(parseInt(request.getParameter("id"), 0)));
        request.getRequestDispatcher("/jsp/admin/catalog/specification-form.jsp").forward(request, response);
    }

    private void saveCategory(HttpServletRequest request, Account account) {
        int id = parseInt(request.getParameter("id"), 0);
        Integer parentID = parseNullableInt(request.getParameter("parentCategoryID"));
        String name = param(request, "categoryName");
        String slug = param(request, "slug");
        slug = slug.isEmpty() ? TextUtil.slugify(name) : slug;
        slug = slug == null ? "" : slug;
        int displayOrder = parseInt(request.getParameter("displayOrder"), 0);

        List<String> errors = new ArrayList<>();
        validateRequired(errors, name, "Tên danh mục");
        validateMaxLength(errors, name, 100, "Tên danh mục");
        validateMaxLength(errors, slug, 150, "Slug");
        validateMaxLength(errors, param(request, "description"), 500, "Mô tả");
        validateMaxLength(errors, param(request, "imageUrl"), 500, "Ảnh danh mục");
        validateNonNegative(errors, displayOrder, "Thứ tự hiển thị");
        if (id > 0 && parentID != null && parentID == id) {
            errors.add("Danh mục cha không được trùng với chính danh mục đang sửa.");
        }
        if (!slug.isEmpty() && catalogDAO.categorySlugExists(slug, id)) {
            errors.add("Slug danh mục đã tồn tại.");
        }
        validateOrThrow(errors);

        catalogDAO.saveCategory(id, parentID,
                name, slug, param(request, "description"),
                param(request, "imageUrl"), displayOrder,
                checkbox(request, "active"), account.getAccountID());
    }

    private void saveBrand(HttpServletRequest request, Account account) {
        int id = parseInt(request.getParameter("id"), 0);
        String name = param(request, "brandName");
        List<String> errors = new ArrayList<>();
        validateRequired(errors, name, "Tên hãng");
        validateMaxLength(errors, name, 100, "Tên hãng");
        validateMaxLength(errors, param(request, "logoUrl"), 500, "Logo");
        validateMaxLength(errors, param(request, "description"), 500, "Mô tả");
        if (!name.isEmpty() && catalogDAO.brandNameExists(name, id)) {
            errors.add("Tên hãng đã tồn tại.");
        }
        validateOrThrow(errors);

        catalogDAO.saveBrand(id, name,
                param(request, "logoUrl"), param(request, "description"), checkbox(request, "active"),
                account.getAccountID());
    }

    private int saveProduct(HttpServletRequest request, Account account) {
        int id = parseInt(request.getParameter("id"), 0);
        Integer brandID = parseNullableInt(request.getParameter("brandID"));
        int categoryID = parseInt(request.getParameter("categoryID"), 0);
        String name = param(request, "productName");
        String slug = param(request, "slug");
        slug = slug.isEmpty() ? TextUtil.slugify(name) : slug;
        slug = slug == null ? "" : slug;
        String warrantyParam = request.getParameter("warrantyMonths");
        int warrantyMonths;
        if (warrantyParam == null || warrantyParam.trim().isEmpty()) {
            warrantyMonths = id > 0 ? numberValue(catalogDAO.findProduct(id).get("WarrantyMonths")) : 12;
        } else {
            warrantyMonths = parseInt(warrantyParam, 0);
        }

        List<String> errors = new ArrayList<>();
        validateRequired(errors, name, "Tên sản phẩm");
        validateMaxLength(errors, name, 150, "Tên sản phẩm");
        validatePositiveId(errors, categoryID, "danh mục");
        validateMaxLength(errors, slug, 200, "Slug");
        validateMaxLength(errors, param(request, "shortDescription"), 500, "Mô tả ngắn");
        validateNonNegative(errors, warrantyMonths, "Thời gian bảo hành");
        if (!slug.isEmpty() && catalogDAO.productSlugExists(slug, id)) {
            errors.add("Slug sản phẩm đã tồn tại.");
        }
        validateOrThrow(errors);

        return catalogDAO.saveProduct(id, brandID,
                categoryID, name, slug,
                param(request, "shortDescription"), param(request, "description"),
                warrantyMonths, checkbox(request, "active"), account.getAccountID());
    }

    private void saveAttribute(HttpServletRequest request, Account account) {
        int id = parseInt(request.getParameter("id"), 0);
        String name = param(request, "attributeName");
        List<String> errors = new ArrayList<>();
        validateRequired(errors, name, "Tên thuộc tính");
        validateMaxLength(errors, name, 100, "Tên thuộc tính");
        validateMaxLength(errors, param(request, "description"), 255, "Mô tả");
        if (!name.isEmpty() && catalogDAO.attributeNameExists(name, id)) {
            errors.add("Tên thuộc tính đã tồn tại.");
        }
        validateOrThrow(errors);

        catalogDAO.saveAttribute(id, name, param(request, "description"), checkbox(request, "active"), account.getAccountID());
    }

    private void saveAttributeValue(HttpServletRequest request, Account account) {
        int id = parseInt(request.getParameter("id"), 0);
        int attributeID = parseInt(request.getParameter("attributeID"), 0);
        String valueName = param(request, "valueName");
        int displayOrder = parseInt(request.getParameter("displayOrder"), 0);

        List<String> errors = new ArrayList<>();
        validatePositiveId(errors, attributeID, "thuộc tính");
        validateRequired(errors, valueName, "Giá trị thuộc tính");
        validateMaxLength(errors, valueName, 100, "Giá trị thuộc tính");
        validateNonNegative(errors, displayOrder, "Thứ tự hiển thị");
        if (catalogDAO.attributeValueExists(attributeID, valueName, id)) {
            errors.add("Giá trị này đã tồn tại trong thuộc tính đã chọn.");
        }
        validateOrThrow(errors);

        catalogDAO.saveAttributeValue(id, attributeID, valueName, displayOrder, checkbox(request, "active"), account.getAccountID());
    }

    private void saveCategoryAttribute(HttpServletRequest request) {
        int categoryID = parseInt(request.getParameter("categoryID"), 0);
        int attributeID = parseInt(request.getParameter("attributeID"), 0);
        int displayOrder = parseInt(request.getParameter("displayOrder"), 0);

        List<String> errors = new ArrayList<>();
        validatePositiveId(errors, categoryID, "danh mục");
        validatePositiveId(errors, attributeID, "thuộc tính");
        validateNonNegative(errors, displayOrder, "Thứ tự hiển thị");
        validateOrThrow(errors);

        catalogDAO.saveCategoryAttribute(categoryID, attributeID, checkbox(request, "required"), displayOrder);
    }

    private void saveVariant(HttpServletRequest request, Account account) {
        Map<Integer, Integer> attributeValues = parseAttributeValues(request, "attribute_");
        int id = parseInt(request.getParameter("id"), 0);
        int productID = parseInt(request.getParameter("productID"), 0);
        String sku = param(request, "sku");
        String variantName = param(request, "variantName");
        int reorderLevel = parseInt(request.getParameter("reorderLevel"), 0);
        List<String> errors = new ArrayList<>();
        BigDecimal costPrice = parseDecimalForValidation(errors, request.getParameter("costPrice"), "Giá vốn", false);
        BigDecimal profitMargin = parseDecimalForValidation(errors, request.getParameter("profitMarginTarget"), "Tỷ lệ lợi nhuận", false);
        BigDecimal sellingPrice = parseDecimalForValidation(errors, request.getParameter("sellingPrice"), "Giá bán", false);

        validatePositiveId(errors, productID, "sản phẩm");
        validateRequired(errors, sku, "SKU");
        validateMaxLength(errors, sku, 100, "SKU");
        validateRequired(errors, variantName, "Tên biến thể");
        validateMaxLength(errors, variantName, 150, "Tên biến thể");
        validateNonNegative(errors, reorderLevel, "Mức cảnh báo tồn kho");
        validateNonNegativeDecimal(errors, costPrice, "Giá vốn");
        validateNonNegativeDecimal(errors, profitMargin, "Tỷ lệ lợi nhuận");
        validateNonNegativeDecimal(errors, sellingPrice, "Giá bán");
        if (!sku.isEmpty() && catalogDAO.variantSkuExists(sku, id)) {
            errors.add("SKU đã tồn tại.");
        }
        validateOrThrow(errors);

        catalogDAO.saveVariant(id, productID,
                sku, variantName, costPrice,
                profitMargin, sellingPrice, checkbox(request, "priceManual"),
                reorderLevel, checkbox(request, "active"), attributeValues,
                account.getAccountID());
    }

    private Map<Integer, Integer> parseAttributeValues(HttpServletRequest request, String prefix) {
        Map<Integer, Integer> attributeValues = new LinkedHashMap<>();
        for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(prefix)) {
                int attributeID = parseInt(key.substring(prefix.length()), 0);
                int valueID = entry.getValue().length > 0 ? parseInt(entry.getValue()[0], 0) : 0;
                if (attributeID > 0 && valueID > 0) {
                    attributeValues.put(attributeID, valueID);
                }
            }
        }
        return attributeValues;
    }

    @SuppressWarnings("unchecked")
    private void generateVariants(HttpServletRequest request, Account account) {
        int productID = parseInt(request.getParameter("productID"), 0);
        Set<Integer> selectedValueIDs = new HashSet<>();
        for (Map.Entry<String, String[]> entry : request.getParameterMap().entrySet()) {
            if (!entry.getKey().startsWith("matrix_attribute_")) {
                continue;
            }
            for (String value : entry.getValue()) {
                int valueID = parseInt(value, 0);
                if (valueID > 0) {
                    selectedValueIDs.add(valueID);
                }
            }
        }
        List<String> errors = new ArrayList<>();
        validatePositiveId(errors, productID, "sản phẩm");
        if (selectedValueIDs.isEmpty()) {
            errors.add("Vui lòng chọn ít nhất một giá trị thuộc tính để tạo biến thể.");
        }

        Map<String, Object> product = catalogDAO.findProduct(productID);
        if (product.isEmpty()) {
            errors.add("Sản phẩm không hợp lệ hoặc đã bị xóa.");
        }
        validateOrThrow(errors);

        List<List<Map<String, Object>>> selectedGroups = new ArrayList<>();
        for (Map<String, Object> group : groupAttributeValues(
                catalogDAO.listAttributesWithValuesForCategory(numberValue(product.get("CategoryID"))))) {
            List<Map<String, Object>> values = (List<Map<String, Object>>) group.get("values");
            List<Map<String, Object>> selectedValues = new ArrayList<>();
            for (Map<String, Object> value : values) {
                Object valueID = value.get("AttributeValueID");
                if (valueID instanceof Number && selectedValueIDs.contains(((Number) valueID).intValue())) {
                    selectedValues.add(value);
                }
            }
            if (!selectedValues.isEmpty()) {
                selectedGroups.add(selectedValues);
            }
        }
        if (selectedGroups.isEmpty()) {
            List<String> groupErrors = new ArrayList<>();
            groupErrors.add("Các giá trị thuộc tính được chọn không hợp lệ.");
            validateOrThrow(groupErrors);
        }

        List<Map<String, Object>> drafts = new ArrayList<>();
        buildVariantDrafts(selectedGroups, 0, new LinkedHashMap<>(), new ArrayList<>(),
                normalizeSkuPart(param(request, "skuPrefix")), drafts);
        catalogDAO.createVariantDrafts(productID, drafts, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, false, 0, checkbox(request, "active"), account.getAccountID());
    }

    private void buildVariantDrafts(List<List<Map<String, Object>>> selectedGroups, int index,
            Map<Integer, Integer> attributeValues, List<String> nameParts, String skuPrefix,
            List<Map<String, Object>> drafts) {
        if (index >= selectedGroups.size()) {
            String variantName = String.join(" - ", nameParts);
            String skuSuffix = normalizeSkuPart(variantName);
            String sku = skuPrefix.isEmpty() ? skuSuffix : skuPrefix + (skuSuffix.isEmpty() ? "" : "-" + skuSuffix);
            if (sku.length() > 100) {
                sku = sku.substring(0, 100);
            }
            Map<String, Object> draft = new LinkedHashMap<>();
            draft.put("sku", sku);
            draft.put("variantName", variantName);
            draft.put("attributeValues", new LinkedHashMap<>(attributeValues));
            drafts.add(draft);
            return;
        }
        for (Map<String, Object> value : selectedGroups.get(index)) {
            Object attributeIDValue = value.get("AttributeID");
            Object attributeValueIDValue = value.get("AttributeValueID");
            if (!(attributeIDValue instanceof Number) || !(attributeValueIDValue instanceof Number)) {
                continue;
            }
            int attributeID = ((Number) attributeIDValue).intValue();
            int attributeValueID = ((Number) attributeValueIDValue).intValue();
            attributeValues.put(attributeID, attributeValueID);
            nameParts.add(String.valueOf(value.get("ValueName")));
            buildVariantDrafts(selectedGroups, index + 1, attributeValues, nameParts, skuPrefix, drafts);
            nameParts.remove(nameParts.size() - 1);
            attributeValues.remove(attributeID);
        }
    }

    private String normalizeSkuPart(String value) {
        String slug = TextUtil.slugify(value);
        return slug == null ? "" : slug.toUpperCase(Locale.ROOT);
    }

    private void saveVariantQuick(HttpServletRequest request, Account account) {
        int id = parseInt(request.getParameter("id"), 0);
        int productID = parseInt(request.getParameter("productID"), 0);
        String sku = param(request, "sku");
        String variantName = param(request, "variantName");

        List<String> errors = new ArrayList<>();
        validatePositiveId(errors, id, "biến thể");
        validatePositiveId(errors, productID, "sản phẩm");
        validateRequired(errors, sku, "SKU");
        validateMaxLength(errors, sku, 100, "SKU");
        validateRequired(errors, variantName, "Tên biến thể");
        validateMaxLength(errors, variantName, 150, "Tên biến thể");
        if (!sku.isEmpty() && catalogDAO.variantSkuExists(sku, id)) {
            errors.add("SKU đã tồn tại.");
        }
        validateOrThrow(errors);

        catalogDAO.updateVariantQuick(id,
                productID, sku,
                variantName, checkbox(request, "active"), parseAttributeValues(request, "attribute_"),
                account.getAccountID());
    }

    private void saveImage(HttpServletRequest request, Account account) throws IOException, ServletException {
        List<Part> uploadParts = new ArrayList<>();
        for (Part part : request.getParts()) {
            if (part != null && part.getSize() > 0
                    && ("imageFile".equals(part.getName()) || "imageFiles".equals(part.getName()))) {
                uploadParts.add(part);
            }
        }
        int id = parseInt(request.getParameter("id"), 0);
        int productID = parseInt(request.getParameter("productID"), 0);
        Integer variantID = parseNullableInt(request.getParameter("variantID"));
        int displayOrder = parseInt(request.getParameter("displayOrder"), 0);
        boolean mainRequested = checkbox(request, "main");
        boolean active = checkbox(request, "active");
        String altText = param(request, "altText");
        String currentImage = param(request, "currentImageUrl");

        List<String> errors = new ArrayList<>();
        validatePositiveId(errors, productID, "sản phẩm");
        validateNonNegative(errors, displayOrder, "Thứ tự hiển thị");
        validateMaxLength(errors, altText, 255, "Mô tả ảnh");
        validateMaxLength(errors, currentImage, 500, "Đường dẫn ảnh");
        if (uploadParts.isEmpty() && currentImage.isEmpty()) {
            errors.add("Vui lòng chọn ảnh sản phẩm.");
        }
        validateOrThrow(errors);

        if (!uploadParts.isEmpty()) {
            for (int i = 0; i < uploadParts.size(); i++) {
                String uploadedImage = uploadImage(uploadParts.get(i));
                if (uploadedImage.isEmpty()) {
                    continue;
                }
                int imageID = uploadParts.size() == 1 ? id : 0;
                catalogDAO.saveImage(imageID, productID, variantID, uploadedImage, altText,
                        displayOrder + i, mainRequested && i == 0, active, account.getAccountID());
            }
            return;
        }
        catalogDAO.saveImage(id, productID, variantID, currentImage, altText,
                displayOrder, mainRequested, active, account.getAccountID());
    }

    private void saveSpecification(HttpServletRequest request) {
        int id = parseInt(request.getParameter("id"), 0);
        int productID = parseInt(request.getParameter("productID"), 0);
        String group = param(request, "specGroup");
        String name = param(request, "specName");
        String value = param(request, "specValue");
        int displayOrder = parseInt(request.getParameter("displayOrder"), 0);

        List<String> errors = new ArrayList<>();
        validatePositiveId(errors, productID, "sản phẩm");
        validateMaxLength(errors, group, 100, "Nhóm thông số");
        validateRequired(errors, name, "Tên thông số");
        validateMaxLength(errors, name, 100, "Tên thông số");
        validateRequired(errors, value, "Giá trị thông số");
        validateMaxLength(errors, value, 1000, "Giá trị thông số");
        validateNonNegative(errors, displayOrder, "Thứ tự hiển thị");
        validateOrThrow(errors);

        catalogDAO.saveSpecification(id, productID, group, name, value, displayOrder);
    }

    private String uploadImage(Part part) throws IOException {
        if (part == null || part.getSize() == 0 || part.getSubmittedFileName() == null) {
            return "";
        }
        String submittedName = Path.of(part.getSubmittedFileName()).getFileName().toString();
        String extension = "";
        int dotIndex = submittedName.lastIndexOf('.');
        if (dotIndex >= 0) {
            extension = submittedName.substring(dotIndex).toLowerCase(Locale.ROOT);
        }
        if (!extension.matches("\\.(jpg|jpeg|png|gif|webp)")) {
            throw new IOException("Định dạng ảnh không hợp lệ.");
        }
        String fileName = "product-" + UUID.randomUUID() + extension;
        UploadStorage.save(part, getServletContext(), "uploads", fileName);
        return "uploads/" + fileName;
    }

    private List<Map<String, Object>> groupAttributeValues(List<Map<String, Object>> rows) {
        Map<Integer, Map<String, Object>> groups = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            Object idValue = row.get("AttributeID");
            if (!(idValue instanceof Number)) {
                continue;
            }
            int attributeID = ((Number) idValue).intValue();
            Map<String, Object> group = groups.computeIfAbsent(attributeID, key -> {
                Map<String, Object> created = new LinkedHashMap<>();
                created.put("AttributeID", attributeID);
                created.put("AttributeName", row.get("AttributeName"));
                created.put("values", new ArrayList<Map<String, Object>>());
                return created;
            });
            if (row.get("AttributeValueID") != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> values = (List<Map<String, Object>>) group.get("values");
                values.add(row);
            }
        }
        return new ArrayList<>(groups.values());
    }

    private int numberValue(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    private void setEdit(HttpServletRequest request, String name, Map<String, Object> value) {
        if (value != null && !value.isEmpty()) {
            request.setAttribute(name, value);
        }
    }

    private String productSaveRedirect(HttpServletRequest request, int productID) {
        String returnTo = param(request, "returnTo");
        if ("product".equals(returnTo) || productID > 0) {
            String tab = param(request, "tab");
            if (tab.isEmpty()) {
                tab = "info";
            }
            return request.getContextPath() + "/admin/products/edit?id=" + productID + "&tab=" + tab;
        }
        return request.getContextPath() + "/admin/products";
    }

    private String catalogSaveRedirect(HttpServletRequest request, String fallbackPath) {
        String returnTo = param(request, "returnTo");
        String tab = param(request, "tab");
        if (tab.isEmpty()) {
            tab = "info";
        }
        if ("product".equals(returnTo)) {
            int productID = parseInt(request.getParameter("productID"), 0);
            if (productID <= 0) {
                productID = parseInt(request.getParameter("id"), 0);
            }
            if (productID > 0) {
                return request.getContextPath() + "/admin/products/edit?id=" + productID + "&tab=" + tab;
            }
        }
        if ("config".equals(returnTo)) {
            String view = param(request, "view");
            int attributeID = parseInt(request.getParameter("attributeID"), 0);
            if ("values".equals(view) && attributeID > 0) {
                return request.getContextPath() + "/admin/product-config/values?attributeID=" + attributeID;
            }
            if ("categories".equals(view) && attributeID > 0) {
                return request.getContextPath() + "/admin/product-config/categories?attributeID=" + attributeID;
            }
            return request.getContextPath() + "/admin/product-config";
        }
        return request.getContextPath() + fallbackPath;
    }
}
