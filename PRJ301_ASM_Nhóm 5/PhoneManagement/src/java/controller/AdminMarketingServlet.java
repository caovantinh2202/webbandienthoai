package controller;

import dao.AdminCatalogDAO;
import dao.AdminMarketingDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import model.Account;
import model.AdminPage;
import utils.UploadStorage;

@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 8 * 1024 * 1024)
@WebServlet(name = "AdminMarketingServlet", urlPatterns = {
    "/admin/banners", "/admin/banners/new", "/admin/banners/edit", "/admin/banners/save", "/admin/banners/delete",
    "/admin/promotions", "/admin/promotions/new", "/admin/promotions/edit", "/admin/promotions/save", "/admin/promotions/delete",
    "/admin/vouchers", "/admin/vouchers/new", "/admin/vouchers/edit", "/admin/vouchers/save", "/admin/vouchers/delete",
    "/admin/reviews", "/admin/reviews/detail", "/admin/reviews/update", "/admin/reviews/delete", "/admin/reviews/toggle",
    "/admin/review-images/delete", "/admin/review-images/toggle"
})
public class AdminMarketingServlet extends AdminServletSupport {

    private final AdminMarketingDAO marketingDAO = new AdminMarketingDAO();
    private final AdminCatalogDAO catalogDAO = new AdminCatalogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!requireRoles(request, response, "Marketer")) {
            return;
        }
        switch (request.getServletPath()) {
            case "/admin/banners":
                showBanners(request, response);
                break;
            case "/admin/banners/new":
            case "/admin/banners/edit":
                showBannerForm(request, response);
                break;
            case "/admin/promotions":
                showPromotions(request, response);
                break;
            case "/admin/promotions/new":
            case "/admin/promotions/edit":
                showPromotionForm(request, response);
                break;
            case "/admin/vouchers":
                showVouchers(request, response);
                break;
            case "/admin/vouchers/new":
            case "/admin/vouchers/edit":
                showVoucherForm(request, response);
                break;
            case "/admin/reviews":
                showReviews(request, response);
                break;
            case "/admin/reviews/detail":
                showReviewDetail(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/banners");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!requireRoles(request, response, "Marketer")) {
            return;
        }
        request.setCharacterEncoding("UTF-8");
        Account account = currentAccount(request);
        switch (request.getServletPath()) {
            case "/admin/banners/save":
                try {
                    saveBanner(request, account);
                    flashSuccess(request, "Đã lưu banner.");
                    response.sendRedirect(request.getContextPath() + "/admin/banners");
                } catch (AdminValidationException ex) {
                    flashErrors(request, ex.getErrors());
                    forwardBannerForm(request, response);
                } catch (ServletException ex) {
                    flashError(request, "Không đọc được file ảnh banner.");
                    forwardBannerForm(request, response);
                } catch (IOException | RuntimeException ex) {
                    flashError(request, friendlyDataError(ex, ex.getMessage() == null ? "Không lưu được banner." : ex.getMessage()));
                    forwardBannerForm(request, response);
                }
                break;
            case "/admin/banners/delete":
                marketingDAO.softDeleteBanner(parseInt(request.getParameter("id"), 0), account.getAccountID());
                response.sendRedirect(redirectBack(request, "/admin/banners"));
                break;
            case "/admin/promotions/save":
                try {
                    savePromotion(request, account);
                    flashSuccess(request, "Đã lưu khuyến mãi.");
                    response.sendRedirect(request.getContextPath() + "/admin/promotions");
                } catch (AdminValidationException ex) {
                    flashErrors(request, ex.getErrors());
                    forwardPromotionForm(request, response);
                } catch (RuntimeException ex) {
                    flashError(request, friendlyDataError(ex, ex.getMessage() == null ? "Không lưu được khuyến mãi." : ex.getMessage()));
                    forwardPromotionForm(request, response);
                }
                break;
            case "/admin/promotions/delete":
                marketingDAO.softDeletePromotion(parseInt(request.getParameter("id"), 0), account.getAccountID());
                response.sendRedirect(redirectBack(request, "/admin/promotions"));
                break;
            case "/admin/vouchers/save":
                try {
                    saveVoucher(request, account);
                    flashSuccess(request, "Đã lưu voucher.");
                    response.sendRedirect(request.getContextPath() + "/admin/vouchers");
                } catch (AdminValidationException ex) {
                    flashErrors(request, ex.getErrors());
                    forwardVoucherForm(request, response);
                } catch (RuntimeException ex) {
                    flashError(request, friendlyDataError(ex, ex.getMessage() == null ? "Không lưu được voucher." : ex.getMessage()));
                    forwardVoucherForm(request, response);
                }
                break;
            case "/admin/vouchers/delete":
                marketingDAO.softDeleteVoucher(parseInt(request.getParameter("id"), 0), account.getAccountID());
                response.sendRedirect(redirectBack(request, "/admin/vouchers"));
                break;
            case "/admin/reviews/update":
                marketingDAO.updateReviewStatus(parseInt(request.getParameter("id"), 0),
                        param(request, "status"), account.getAccountID());
                response.sendRedirect(redirectBack(request, "/admin/reviews"));
                break;
            case "/admin/reviews/delete":
                marketingDAO.softDeleteReview(parseInt(request.getParameter("id"), 0), account.getAccountID());
                response.sendRedirect(request.getContextPath() + "/admin/reviews");
                break;
            case "/admin/reviews/toggle":
                marketingDAO.toggleReviewVisibility(parseInt(request.getParameter("id"), 0),
                        checkbox(request, "hidden"), account.getAccountID());
                response.sendRedirect(redirectBack(request, "/admin/reviews"));
                break;
            case "/admin/review-images/delete":
                marketingDAO.softDeleteReviewImage(parseInt(request.getParameter("id"), 0), account.getAccountID());
                response.sendRedirect(redirectBack(request, "/admin/reviews"));
                break;
            case "/admin/review-images/toggle":
                marketingDAO.toggleReviewImageVisibility(parseInt(request.getParameter("id"), 0),
                        checkbox(request, "hidden"), account.getAccountID());
                response.sendRedirect(redirectBack(request, "/admin/reviews"));
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin/banners");
                break;
        }
    }

    private void showBanners(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/banners");
        request.setAttribute("summaryCards", marketingDAO.bannerSummaryCards());
        request.setAttribute("pageData", marketingDAO.listBanners(param(request, "keyword"), param(request, "status"),
                param(request, "position"), param(request, "sort"), param(request, "direction"),
                parseInt(request.getParameter("page"), 1)));
        request.getRequestDispatcher("/jsp/admin/marketing/banners.jsp").forward(request, response);
    }

    private void showBannerForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        prepareBannerForm(request);
        setEdit(request, "banner", marketingDAO.findBanner(parseInt(request.getParameter("id"), 0)));
        request.getRequestDispatcher("/jsp/admin/marketing/banner-form.jsp").forward(request, response);
    }

    private void showPromotions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/promotions");
        request.setAttribute("summaryCards", marketingDAO.promotionSummaryCards());
        request.setAttribute("pageData", marketingDAO.listPromotions(param(request, "keyword"), param(request, "status"),
                param(request, "type"), param(request, "sort"), param(request, "direction"),
                parseInt(request.getParameter("page"), 1)));
        request.getRequestDispatcher("/jsp/admin/marketing/promotions.jsp").forward(request, response);
    }

    private void showPromotionForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        preparePromotionForm(request);
        setEdit(request, "promotion", marketingDAO.findPromotion(parseInt(request.getParameter("id"), 0)));
        request.getRequestDispatcher("/jsp/admin/marketing/promotion-form.jsp").forward(request, response);
    }

    private void showVouchers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/vouchers");
        request.setAttribute("summaryCards", marketingDAO.voucherSummaryCards());
        request.setAttribute("pageData", marketingDAO.listVouchers(param(request, "keyword"), param(request, "status"),
                param(request, "discountType"), param(request, "sort"), param(request, "direction"),
                parseInt(request.getParameter("page"), 1)));
        request.getRequestDispatcher("/jsp/admin/marketing/vouchers.jsp").forward(request, response);
    }

    private void showVoucherForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int voucherID = parseInt(request.getParameter("id"), 0);
        prepareVoucherForm(request, voucherID, null);
        setEdit(request, "voucher", marketingDAO.findVoucher(voucherID));
        request.getRequestDispatcher("/jsp/admin/marketing/voucher-form.jsp").forward(request, response);
    }

    private void forwardBannerForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        prepareBannerForm(request);
        request.setAttribute("banner", bannerFormValues(request));
        request.getRequestDispatcher("/jsp/admin/marketing/banner-form.jsp").forward(request, response);
    }

    private void forwardPromotionForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        preparePromotionForm(request);
        request.setAttribute("promotion", promotionFormValues(request));
        request.getRequestDispatcher("/jsp/admin/marketing/promotion-form.jsp").forward(request, response);
    }

    private void forwardVoucherForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int voucherID = parseInt(request.getParameter("id"), 0);
        List<Integer> selectedCustomerIDs = parseSelectedIds(request.getParameterValues("customerIDs"));
        prepareVoucherForm(request, voucherID, selectedCustomerIDs);
        request.setAttribute("voucher", voucherFormValues(request));
        request.getRequestDispatcher("/jsp/admin/marketing/voucher-form.jsp").forward(request, response);
    }

    private void prepareBannerForm(HttpServletRequest request) {
        request.setAttribute("categoryOptions", catalogDAO.listCategoryOptions());
        request.setAttribute("brandOptions", catalogDAO.listBrandOptions());
        request.setAttribute("productOptions", catalogDAO.listProductNavigatorOptions());
        request.setAttribute("variantOptions", catalogDAO.listVariantNavigatorOptions());
    }

    private void preparePromotionForm(HttpServletRequest request) {
        request.setAttribute("productOptions", catalogDAO.listProductOptions());
        request.setAttribute("variantOptions", catalogDAO.listVariantOptions(null));
        request.setAttribute("categoryOptions", catalogDAO.listCategoryOptions());
        request.setAttribute("brandOptions", catalogDAO.listBrandOptions());
    }

    private void prepareVoucherForm(HttpServletRequest request, int voucherID, List<Integer> selectedCustomerIDs) {
        request.setAttribute("categoryOptions", catalogDAO.listCategoryOptions());
        request.setAttribute("brandOptions", catalogDAO.listBrandOptions());
        request.setAttribute("productOptions", catalogDAO.listProductOptions());
        request.setAttribute("variantOptions", catalogDAO.listVariantOptions(null));
        request.setAttribute("customerOptions", marketingDAO.listCustomerOptions());
        List<Integer> voucherCustomerIDs = selectedCustomerIDs != null
                ? selectedCustomerIDs
                : marketingDAO.findVoucherCustomerIDs(voucherID);
        request.setAttribute("voucherCustomerIDs", voucherCustomerIDs);
        request.setAttribute("voucherCustomerIDCsv", "," + String.join(",", voucherCustomerIDs.stream()
                .map(String::valueOf).toArray(String[]::new)) + ",");
    }

    private void showReviews(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setListMeta(request, "/admin/reviews");
        request.setAttribute("summaryCards", marketingDAO.reviewSummaryCards());
        AdminPage<Map<String, Object>> pageData = marketingDAO.listReviews(param(request, "keyword"), param(request, "status"),
                parseNullableInt(request.getParameter("rating")), param(request, "sort"), param(request, "direction"),
                parseInt(request.getParameter("page"), 1));
        request.setAttribute("pageData", pageData);
        request.getRequestDispatcher("/jsp/admin/marketing/reviews.jsp").forward(request, response);
    }

    private void showReviewDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int reviewID = parseInt(request.getParameter("id"), 0);
        Map<String, Object> review = marketingDAO.findReviewDetail(reviewID);
        if (review == null || review.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/reviews");
            return;
        }
        request.setAttribute("review", review);
        request.setAttribute("reviewImages", marketingDAO.findReviewImagesForAdmin(reviewID));
        request.getRequestDispatcher("/jsp/admin/marketing/review-detail.jsp").forward(request, response);
    }

    private Map<String, Object> bannerFormValues(HttpServletRequest request) {
        int id = parseInt(request.getParameter("id"), 0);
        Map<String, Object> values = new LinkedHashMap<>();
        if (id > 0) {
            values.putAll(marketingDAO.findBanner(id));
        }
        values.put("BannerID", id);
        values.put("Title", param(request, "title"));
        values.put("Subtitle", param(request, "subtitle"));
        values.put("ImageUrl", param(request, "currentImageUrl"));
        values.put("LinkUrl", param(request, "linkUrl"));
        values.put("Position", param(request, "position"));
        values.put("DisplayOrder", param(request, "displayOrder"));
        values.put("StartAt", param(request, "startAt"));
        values.put("EndAt", param(request, "endAt"));
        values.put("IsActive", checkbox(request, "active"));
        values.put("BannerScope", normalizeApplyScope(param(request, "bannerScope")));
        values.put("TargetCategoryID", parseNullableInt(request.getParameter("targetCategoryID")));
        values.put("TargetBrandID", parseNullableInt(request.getParameter("targetBrandID")));
        values.put("TargetProductID", parseNullableInt(request.getParameter("targetProductID")));
        values.put("TargetVariantID", parseNullableInt(request.getParameter("targetVariantID")));
        values.put("TargetVariantProductID", parseNullableInt(request.getParameter("targetVariantProductID")));
        return values;
    }

    private Map<String, Object> promotionFormValues(HttpServletRequest request) {
        int id = parseInt(request.getParameter("id"), 0);
        Map<String, Object> values = new LinkedHashMap<>();
        if (id > 0) {
            values.putAll(marketingDAO.findPromotion(id));
        }
        values.put("PromotionID", id);
        values.put("PromotionName", param(request, "promotionName"));
        values.put("Description", param(request, "description"));
        values.put("PromotionType", normalizeApplyScope(param(request, "promotionType")));
        values.put("DiscountType", normalizeDiscountType(param(request, "discountType")));
        values.put("DiscountValue", param(request, "discountValue"));
        values.put("ProductID", parseNullableInt(request.getParameter("productID")));
        values.put("VariantID", parseNullableInt(request.getParameter("variantID")));
        values.put("CategoryID", parseNullableInt(request.getParameter("categoryID")));
        values.put("BrandID", parseNullableInt(request.getParameter("brandID")));
        values.put("StartAt", param(request, "startAt"));
        values.put("EndAt", param(request, "endAt"));
        values.put("IsActive", checkbox(request, "active"));
        return values;
    }

    private Map<String, Object> voucherFormValues(HttpServletRequest request) {
        int id = parseInt(request.getParameter("id"), 0);
        Map<String, Object> values = new LinkedHashMap<>();
        if (id > 0) {
            values.putAll(marketingDAO.findVoucher(id));
        }
        values.put("VoucherID", id);
        values.put("VoucherCode", param(request, "voucherCode").toUpperCase(Locale.ROOT));
        values.put("VoucherName", param(request, "voucherName"));
        values.put("Description", param(request, "description"));
        values.put("DiscountType", normalizeVoucherDiscountType(param(request, "discountType")));
        values.put("DiscountValue", param(request, "discountValue"));
        values.put("MaxDiscountAmount", param(request, "maxDiscountAmount"));
        values.put("MinOrderAmount", param(request, "minOrderAmount"));
        values.put("UsageLimit", param(request, "usageLimit"));
        values.put("UsageLimitPerCustomer", param(request, "usageLimitPerCustomer"));
        values.putIfAbsent("UsedCount", 0);
        String applyScope = normalizeApplyScope(param(request, "applyScope"));
        values.put("ApplyScope", applyScope);
        values.put("ProductID", parseNullableInt(request.getParameter("productID")));
        values.put("VariantID", parseNullableInt(request.getParameter("variantID")));
        values.put("CategoryID", parseNullableInt(request.getParameter("categoryID")));
        values.put("BrandID", parseNullableInt(request.getParameter("brandID")));
        values.put("IsPrivate", checkbox(request, "privateVoucher"));
        values.put("StartAt", param(request, "startAt"));
        values.put("EndAt", param(request, "endAt"));
        values.put("IsActive", checkbox(request, "active"));
        return values;
    }

    private void saveBanner(HttpServletRequest request, Account account) throws IOException, ServletException {
        Part imagePart = request.getPart("imageFile");
        boolean hasUpload = imagePart != null && imagePart.getSize() > 0 && imagePart.getSubmittedFileName() != null;
        String currentImage = param(request, "currentImageUrl");
        String title = param(request, "title");
        String subtitle = param(request, "subtitle");
        String linkUrl = buildBannerLink(request);
        String position = normalizeBannerPosition(param(request, "position"));
        int displayOrder = parseInt(request.getParameter("displayOrder"), 0);

        List<String> errors = new ArrayList<>();
        validateRequired(errors, title, "Tiêu đề banner");
        validateMaxLength(errors, title, 150, "Tiêu đề banner");
        validateMaxLength(errors, subtitle, 255, "Phụ đề banner");
        validateMaxLength(errors, currentImage, 500, "Ảnh banner");
        validateMaxLength(errors, linkUrl, 500, "Liên kết banner");
        validateMaxLength(errors, position, 50, "Vị trí banner");
        if (!isValidBannerPosition(position)) {
            errors.add("Vị trí banner không hợp lệ.");
        }
        validateBannerScope(errors, request);
        validateNonNegative(errors, displayOrder, "Thứ tự hiển thị");
        int dateErrorCount = errors.size();
        LocalDateTime startAt = parseDateTimeForValidation(errors, param(request, "startAt"), "Ngày bắt đầu");
        LocalDateTime endAt = parseDateTimeForValidation(errors, param(request, "endAt"), "Ngày kết thúc");
        if (startAt != null && endAt != null && endAt.isBefore(startAt)) {
            errors.add("Ngày kết thúc phải sau ngày bắt đầu.");
        }
        if (checkbox(request, "active") && isValidBannerPosition(position) && errors.size() == dateErrorCount) {
            validateBannerSlotLimit(errors, position, parseInt(request.getParameter("id"), 0),
                    normalizeDateTime(param(request, "startAt"), null),
                    normalizeDateTime(param(request, "endAt"), null));
        }
        if (!hasUpload && currentImage.isEmpty()) {
            errors.add("Vui lòng chọn ảnh banner.");
        }
        validateOrThrow(errors);

        String uploadedImage = uploadImage(imagePart, "banners", "banner");
        String imageUrl = uploadedImage.isEmpty() ? currentImage : uploadedImage;
        marketingDAO.saveBanner(parseInt(request.getParameter("id"), 0), title,
                subtitle, imageUrl, linkUrl, position,
                displayOrder, normalizeDateTime(param(request, "startAt"), null),
                normalizeDateTime(param(request, "endAt"), null), checkbox(request, "active"), account.getAccountID());
    }

    private String normalizeBannerPosition(String position) {
        if (position == null || position.trim().isEmpty()) {
            return "HOME_TOP";
        }
        return position.trim().toUpperCase(Locale.ROOT);
    }

    private boolean isValidBannerPosition(String position) {
        return "HOME_TOP".equals(position)
                || "HOME_OFFER".equals(position)
                || "HOME_MIDDLE".equals(position)
                || "SHOP_TOP".equals(position);
    }

    private int bannerSlotLimit(String position) {
        if ("HOME_OFFER".equals(position) || "HOME_MIDDLE".equals(position)) {
            return 2;
        }
        if ("SHOP_TOP".equals(position)) {
            return 3;
        }
        return 5;
    }

    private String bannerPositionLabel(String position) {
        if ("HOME_OFFER".equals(position)) {
            return "Ưu đãi trang chủ";
        }
        if ("HOME_MIDDLE".equals(position)) {
            return "Giữa trang chủ";
        }
        if ("SHOP_TOP".equals(position)) {
            return "Đầu trang cửa hàng";
        }
        return "Đầu trang chủ";
    }

    private void validateBannerSlotLimit(List<String> errors, String position, int bannerID, String startAt, String endAt) {
        int limit = bannerSlotLimit(position);
        int existing = marketingDAO.countActiveBannersInSlot(position, startAt, endAt, bannerID);
        if (existing >= limit) {
            errors.add("Vị trí " + bannerPositionLabel(position)
                    + " chỉ được bật tối đa " + limit + " banner trong cùng khoảng thời gian.");
        }
    }

    private void savePromotion(HttpServletRequest request, Account account) {
        String type = param(request, "promotionType");
        String discountType = normalizeDiscountType(param(request, "discountType"));
        BigDecimal discountValue = BigDecimal.ZERO;
        List<String> errors = new ArrayList<>();
        try {
            discountValue = validateDiscountValue(discountType, request.getParameter("discountValue"));
        } catch (IllegalArgumentException ex) {
            errors.add(ex.getMessage());
        }
        Integer productID = "PRODUCT".equals(type) ? parseNullableInt(request.getParameter("productID")) : null;
        Integer variantID = "VARIANT".equals(type) ? parseNullableInt(request.getParameter("variantID")) : null;
        Integer categoryID = "CATEGORY".equals(type) ? parseNullableInt(request.getParameter("categoryID")) : null;
        Integer brandID = "BRAND".equals(type) ? parseNullableInt(request.getParameter("brandID")) : null;

        validateRequired(errors, param(request, "promotionName"), "Tên khuyến mãi");
        validateMaxLength(errors, param(request, "promotionName"), 150, "Tên khuyến mãi");
        validateMaxLength(errors, param(request, "description"), 1000, "Mô tả");
        if (!"ALL".equals(type) && !"PRODUCT".equals(type) && !"VARIANT".equals(type)
                && !"CATEGORY".equals(type) && !"BRAND".equals(type)) {
            errors.add("Loại khuyến mãi không hợp lệ.");
        }
        validateScopeTarget(errors, type, productID, variantID, categoryID, brandID, "khuyến mãi");
        LocalDateTime startAt = parseDateTimeForValidation(errors, param(request, "startAt"), "Ngày bắt đầu");
        LocalDateTime endAt = parseDateTimeForValidation(errors, param(request, "endAt"), "Ngày kết thúc");
        if (startAt != null && endAt != null && endAt.isBefore(startAt)) {
            errors.add("Ngày kết thúc phải sau ngày bắt đầu.");
        }
        validateOrThrow(errors);

        marketingDAO.savePromotion(parseInt(request.getParameter("id"), 0), param(request, "promotionName"),
                param(request, "description"), type, discountType, discountValue,
                productID, variantID, categoryID, brandID, normalizeDateTime(param(request, "startAt"), LocalDateTime.now()),
                normalizeDateTime(param(request, "endAt"), LocalDateTime.now().plusDays(30)),
                checkbox(request, "active"), account.getAccountID());
    }

    private void saveVoucher(HttpServletRequest request, Account account) {
        String discountType = normalizeVoucherDiscountType(param(request, "discountType"));
        BigDecimal discountValue = BigDecimal.ZERO;
        int id = parseInt(request.getParameter("id"), 0);
        String code = param(request, "voucherCode").toUpperCase(Locale.ROOT);
        String name = param(request, "voucherName");
        String description = param(request, "description");
        String applyScope = normalizeApplyScope(param(request, "applyScope"));
        Integer productID = "PRODUCT".equals(applyScope) ? parseNullableInt(request.getParameter("productID")) : null;
        Integer variantID = "VARIANT".equals(applyScope) ? parseNullableInt(request.getParameter("variantID")) : null;
        Integer categoryID = "CATEGORY".equals(applyScope) ? parseNullableInt(request.getParameter("categoryID")) : null;
        Integer brandID = "BRAND".equals(applyScope) ? parseNullableInt(request.getParameter("brandID")) : null;
        boolean privateVoucher = checkbox(request, "privateVoucher");
        List<Integer> customerIDs = parseSelectedIds(request.getParameterValues("customerIDs"));
        String maxDiscountRaw = request.getParameter("maxDiscountAmount");
        String minOrderRaw = request.getParameter("minOrderAmount");
        BigDecimal maxDiscountAmount = null;
        BigDecimal minOrderAmount;
        Integer usageLimit = parseNullableInt(request.getParameter("usageLimit"));
        Integer usageLimitPerCustomer = parseNullableInt(request.getParameter("usageLimitPerCustomer"));

        List<String> errors = new ArrayList<>();
        if (maxDiscountRaw != null && !maxDiscountRaw.trim().isEmpty()) {
            maxDiscountAmount = parseDecimalForValidation(errors, maxDiscountRaw, "Giảm tối đa", false);
        }
        if ("FREESHIP".equals(discountType)) {
            maxDiscountAmount = null;
        }
        minOrderAmount = parseDecimalForValidation(errors, minOrderRaw, "Giá trị đơn tối thiểu", false);
        try {
            discountValue = validateDiscountValue(discountType, request.getParameter("discountValue"));
        } catch (IllegalArgumentException ex) {
            errors.add(ex.getMessage());
        }
        validateRequired(errors, code, "Mã voucher");
        validateMaxLength(errors, code, 50, "Mã voucher");
        validateRequired(errors, name, "Tên voucher");
        validateMaxLength(errors, name, 150, "Tên voucher");
        validateMaxLength(errors, description, 1000, "Mô tả voucher");
        if (!code.isEmpty() && !code.matches("^[A-Z0-9_-]+$")) {
            errors.add("Mã voucher chỉ được chứa chữ in hoa, số, dấu gạch ngang hoặc gạch dưới.");
        }
        validateNonNegativeDecimal(errors, maxDiscountAmount, "Giảm tối đa");
        validateNonNegativeDecimal(errors, minOrderAmount, "Giá trị đơn tối thiểu");
        validateOptionalNonNegativeInt(errors, request.getParameter("usageLimit"), "Giới hạn lượt dùng");
        validateOptionalNonNegativeInt(errors, request.getParameter("usageLimitPerCustomer"), "Giới hạn mỗi khách");
        if (usageLimitPerCustomer == null || usageLimitPerCustomer <= 0) {
            errors.add("Số lần sử dụng tối đa mỗi khách phải lớn hơn 0.");
        }
        if (usageLimit != null && usageLimitPerCustomer != null && usageLimitPerCustomer > usageLimit) {
            errors.add("Số lần sử dụng mỗi khách không được lớn hơn tổng số lần sử dụng.");
        }
        validateScopeTarget(errors, applyScope, productID, variantID, categoryID, brandID, "voucher");
        if (privateVoucher && customerIDs.isEmpty()) {
            errors.add("Voucher riêng tư cần chọn ít nhất một khách hàng.");
        }
        LocalDateTime startAt = parseDateTimeForValidation(errors, param(request, "startAt"), "Ngày bắt đầu");
        LocalDateTime endAt = parseDateTimeForValidation(errors, param(request, "endAt"), "Ngày kết thúc");
        if (startAt != null && endAt != null && endAt.isBefore(startAt)) {
            errors.add("Ngày kết thúc phải sau ngày bắt đầu.");
        }
        if (!code.isEmpty() && marketingDAO.voucherCodeExists(code, id)) {
            errors.add("Mã voucher đã tồn tại.");
        }
        validateOrThrow(errors);

        marketingDAO.saveVoucher(id, code,
                param(request, "voucherName"), description, discountType, discountValue,
                maxDiscountAmount, minOrderAmount,
                usageLimit, usageLimitPerCustomer, applyScope, productID, variantID, categoryID, brandID,
                privateVoucher, customerIDs,
                normalizeDateTime(param(request, "startAt"), LocalDateTime.now()),
                normalizeDateTime(param(request, "endAt"), LocalDateTime.now().plusDays(30)),
                checkbox(request, "active"), account.getAccountID());
    }

    private void validateOptionalNonNegativeInt(List<String> errors, String rawValue, String label) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            return;
        }
        int value = parseInt(rawValue, -1);
        if (value < 0) {
            errors.add(label + " phải là số nguyên không âm.");
        }
    }

    private String normalizeDiscountType(String discountType) {
        return "AMOUNT".equalsIgnoreCase(discountType) ? "AMOUNT" : "PERCENT";
    }

    private String normalizeVoucherDiscountType(String discountType) {
        if ("FREESHIP".equalsIgnoreCase(discountType)) {
            return "FREESHIP";
        }
        return normalizeDiscountType(discountType);
    }

    private String normalizeApplyScope(String scope) {
        if ("CATEGORY".equalsIgnoreCase(scope)) {
            return "CATEGORY";
        }
        if ("BRAND".equalsIgnoreCase(scope)) {
            return "BRAND";
        }
        if ("PRODUCT".equalsIgnoreCase(scope)) {
            return "PRODUCT";
        }
        if ("VARIANT".equalsIgnoreCase(scope)) {
            return "VARIANT";
        }
        return "ALL";
    }

    private void validateScopeTarget(List<String> errors, String scope, Integer productID, Integer variantID,
            Integer categoryID, Integer brandID, String label) {
        if ("PRODUCT".equals(scope) && productID == null) {
            errors.add("Vui lòng chọn sản phẩm áp dụng cho " + label + ".");
        } else if ("VARIANT".equals(scope) && variantID == null) {
            errors.add("Vui lòng chọn biến thể áp dụng cho " + label + ".");
        } else if ("CATEGORY".equals(scope) && categoryID == null) {
            errors.add("Vui lòng chọn danh mục áp dụng cho " + label + ".");
        } else if ("BRAND".equals(scope) && brandID == null) {
            errors.add("Vui lòng chọn thương hiệu áp dụng cho " + label + ".");
        }
    }

    private void validateBannerScope(List<String> errors, HttpServletRequest request) {
        String scope = normalizeApplyScope(param(request, "bannerScope"));
        Integer productID = "PRODUCT".equals(scope) ? parseNullableInt(request.getParameter("targetProductID")) : null;
        Integer variantID = "VARIANT".equals(scope) ? parseNullableInt(request.getParameter("targetVariantID")) : null;
        Integer categoryID = "CATEGORY".equals(scope) ? parseNullableInt(request.getParameter("targetCategoryID")) : null;
        Integer brandID = "BRAND".equals(scope) ? parseNullableInt(request.getParameter("targetBrandID")) : null;
        validateScopeTarget(errors, scope, productID, variantID, categoryID, brandID, "banner");
        if ("VARIANT".equals(scope) && parseNullableInt(request.getParameter("targetVariantProductID")) == null) {
            errors.add("Biến thể banner cần có sản phẩm tương ứng.");
        }
    }

    private String buildBannerLink(HttpServletRequest request) {
        String scope = normalizeApplyScope(param(request, "bannerScope"));
        Integer productID = parseNullableInt(request.getParameter("targetProductID"));
        Integer variantID = parseNullableInt(request.getParameter("targetVariantID"));
        Integer categoryID = parseNullableInt(request.getParameter("targetCategoryID"));
        Integer brandID = parseNullableInt(request.getParameter("targetBrandID"));
        Integer variantProductID = parseNullableInt(request.getParameter("targetVariantProductID"));
        if ("CATEGORY".equals(scope) && categoryID != null) {
            return "/products?categoryID=" + categoryID;
        }
        if ("BRAND".equals(scope) && brandID != null) {
            return "/products?brandID=" + brandID;
        }
        if ("PRODUCT".equals(scope) && productID != null) {
            return "/product-detail?id=" + productID;
        }
        if ("VARIANT".equals(scope) && variantID != null && variantProductID != null) {
            return "/product-detail?id=" + variantProductID + "&variantID=" + variantID;
        }
        return "/products";
    }

    private List<Integer> parseSelectedIds(String[] values) {
        Set<Integer> uniqueIds = new LinkedHashSet<>();
        if (values != null) {
            for (String value : values) {
                int id = parseInt(value, 0);
                if (id > 0) {
                    uniqueIds.add(id);
                }
            }
        }
        return new ArrayList<>(uniqueIds);
    }

    private BigDecimal validateDiscountValue(String discountType, String rawValue) {
        if ("FREESHIP".equals(discountType)) {
            return BigDecimal.ZERO;
        }
        if (rawValue == null || rawValue.trim().isEmpty()) {
            throw new IllegalArgumentException("Vui lòng nhập giá trị giảm.");
        }
        BigDecimal value;
        try {
            value = new BigDecimal(rawValue.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Giá trị giảm phải là số hợp lệ.");
        }
        if ("PERCENT".equals(discountType)) {
            if (value.compareTo(BigDecimal.ONE) < 0 || value.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Phần trăm giảm phải từ 1 đến 100%.");
            }
        } else {
            if (value.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Số tiền giảm phải lớn hơn 0.");
            }
            if (value.stripTrailingZeros().scale() > 0) {
                throw new IllegalArgumentException("Số tiền giảm phải là số nguyên theo đơn vị đồng.");
            }
        }
        return value;
    }

    private String uploadImage(Part part, String folder, String prefix) throws IOException {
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
            throw new IOException("Ảnh chỉ hỗ trợ JPG, PNG, GIF hoặc WEBP.");
        }
        String fileName = prefix + "-" + System.currentTimeMillis() + "-" + Math.abs(submittedName.hashCode()) + extension;
        UploadStorage.save(part, getServletContext(), folder, fileName);
        return folder + "/" + fileName;
    }

    private String normalizeDateTime(String value, LocalDateTime fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback == null ? "" : fallback.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }
        return value.trim().replace('T', ' ');
    }

    private void setEdit(HttpServletRequest request, String name, Map<String, Object> value) {
        if (value != null && !value.isEmpty()) {
            request.setAttribute(name, value);
        }
    }
}
