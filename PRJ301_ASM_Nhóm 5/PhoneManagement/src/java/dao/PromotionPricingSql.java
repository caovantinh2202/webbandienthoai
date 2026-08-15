package dao;

final class PromotionPricingSql {

    private PromotionPricingSql() {
    }

    static String effectivePrice(String variantAlias, String promotionAlias) {
        return "CAST(CASE "
                + "WHEN " + promotionAlias + ".PromotionID IS NULL THEN " + variantAlias + ".SellingPrice "
                + "WHEN " + promotionAlias + ".DiscountType = N'PERCENT' THEN "
                + "CASE WHEN " + variantAlias + ".SellingPrice - FLOOR(" + variantAlias + ".SellingPrice * "
                + promotionAlias + ".DiscountValue / 100) < 0 "
                + "THEN 0 ELSE " + variantAlias + ".SellingPrice - FLOOR(" + variantAlias + ".SellingPrice * "
                + promotionAlias + ".DiscountValue / 100) END "
                + "ELSE CASE WHEN " + variantAlias + ".SellingPrice - " + promotionAlias + ".DiscountValue < 0 "
                + "THEN 0 ELSE " + variantAlias + ".SellingPrice - " + promotionAlias + ".DiscountValue END "
                + "END AS DECIMAL(18,2))";
    }

    static String oldPrice(String variantAlias, String promotionAlias) {
        String effectivePrice = effectivePrice(variantAlias, promotionAlias);
        return "CAST(CASE WHEN " + promotionAlias + ".PromotionID IS NOT NULL AND "
                + effectivePrice + " < " + variantAlias + ".SellingPrice "
                + "THEN " + variantAlias + ".SellingPrice ELSE 0 END AS DECIMAL(18,2))";
    }

    static String activePromotionApply(String productAlias, String variantAlias, String promotionAlias) {
        return "OUTER APPLY ("
                + "    SELECT TOP 1 pr.PromotionID, pr.DiscountType, pr.DiscountValue "
                + "    FROM Promotions pr "
                + "    WHERE pr.IsDeleted = 0 AND pr.IsActive = 1 "
                + "    AND (pr.StartAt IS NULL OR pr.StartAt <= SYSDATETIME()) "
                + "    AND (pr.EndAt IS NULL OR pr.EndAt >= SYSDATETIME()) "
                + "    AND (pr.PromotionType = N'ALL' OR pr.VariantID = " + variantAlias + ".VariantID "
                + "        OR pr.ProductID = " + productAlias + ".ProductID "
                + "        OR pr.CategoryID = " + productAlias + ".CategoryID "
                + "        OR pr.BrandID = " + productAlias + ".BrandID) "
                + "    ORDER BY CASE "
                + "        WHEN pr.VariantID = " + variantAlias + ".VariantID THEN 0 "
                + "        WHEN pr.ProductID = " + productAlias + ".ProductID THEN 1 "
                + "        WHEN pr.CategoryID = " + productAlias + ".CategoryID THEN 2 "
                + "        WHEN pr.BrandID = " + productAlias + ".BrandID THEN 3 "
                + "        ELSE 4 END, pr.PromotionID DESC"
                + ") " + promotionAlias + " ";
    }

    static String cheapestVariantApply(String productAlias, String resultAlias) {
        String effectivePrice = effectivePrice("pricedVariant", "pricedPromotion");
        String oldPrice = oldPrice("pricedVariant", "pricedPromotion");
        return "OUTER APPLY ("
                + "    SELECT TOP 1 pricedVariant.VariantID, "
                + "        pricedVariant.SellingPrice AS OriginalPrice, "
                + "        " + effectivePrice + " AS Price, "
                + "        " + oldPrice + " AS OldPrice "
                + "    FROM ProductVariants pricedVariant "
                + activePromotionApply(productAlias, "pricedVariant", "pricedPromotion")
                + "    WHERE pricedVariant.ProductID = " + productAlias + ".ProductID "
                + "        AND pricedVariant.IsDeleted = 0 AND pricedVariant.IsActive = 1 "
                + "    ORDER BY " + effectivePrice + " ASC, pricedVariant.VariantID ASC"
                + ") " + resultAlias + " ";
    }
}
