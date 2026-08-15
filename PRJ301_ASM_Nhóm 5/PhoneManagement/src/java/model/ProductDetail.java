package model;

import java.util.ArrayList;
import java.util.List;

public class ProductDetail extends ProductSummary {

    private String shortDescription;
    private String description;
    private int warrantyMonths;
    private final List<String> images = new ArrayList<>();
    private final List<ProductVariant> variants = new ArrayList<>();
    private final List<ProductSpecification> specifications = new ArrayList<>();

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getWarrantyMonths() {
        return warrantyMonths;
    }

    public void setWarrantyMonths(int warrantyMonths) {
        this.warrantyMonths = warrantyMonths;
    }

    public List<String> getImages() {
        return images;
    }

    public List<ProductVariant> getVariants() {
        return variants;
    }

    public List<ProductSpecification> getSpecifications() {
        return specifications;
    }
}
