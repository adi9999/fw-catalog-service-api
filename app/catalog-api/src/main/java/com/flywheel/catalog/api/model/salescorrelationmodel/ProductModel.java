package com.flywheel.catalog.api.model.salescorrelationmodel;

import java.math.BigDecimal;

public class ProductModel {
    private String product;
    private String image;
    private Boolean isPriority;
    private String profitablilty;
    private BigDecimal sales;
    private Double salesPercentChange;
    private BigDecimal adSpend;
    private String mostImpactedBy;
    private String productTitle;
    private BigDecimal orderedRevenues;
    private Double orderedRevenuesPercentChange;

    public ProductModel(String product, String image, Boolean isPriority, String profitablilty, BigDecimal sales, Double salesPercentChange,
                        BigDecimal adSpend, String mostImpactedBy, String productTitle,BigDecimal orderedRevenues, Double orderedRevenuesPercentChange) {
        this.product = product;
        this.image = image;
        this.isPriority = isPriority;
        this.profitablilty = profitablilty;
        this.sales = sales;
        this.salesPercentChange = salesPercentChange;
        this.adSpend = adSpend;
        this.mostImpactedBy = mostImpactedBy;
        this.productTitle = productTitle;
        this.orderedRevenues = orderedRevenues;
        this.orderedRevenuesPercentChange = orderedRevenuesPercentChange;
    }

    public ProductModel() {

    }

    public String getProductTitle() {
        return productTitle;
    }

    public void setProductTitle(String productTitle) {
        this.productTitle = productTitle;
    }

    public String getProduct() {
        return product;
    }

    public void setProduct(String product) {
        this.product = product;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Boolean getPriority() {
        return isPriority;
    }

    public void setPriority(Boolean priority) {
        isPriority = priority;
    }

    public String getProfitablilty() {
        return profitablilty;
    }

    public void setProfitablilty(String profitablilty) {
        this.profitablilty = profitablilty;
    }

    public BigDecimal getSales() {
        return sales;
    }

    public void setSales(BigDecimal sales) {
        this.sales = sales;
    }

    public Double getSalesPercentChange() {
        return salesPercentChange;
    }

    public void setSalesPercentChange(Double salesPercentChange) {
        this.salesPercentChange = salesPercentChange;
    }

    public BigDecimal getAdSpend() {
        return adSpend;
    }

    public void setAdSpend(BigDecimal adSpend) {
        this.adSpend = adSpend;
    }

    public String getMostImpactedBy() {
        return mostImpactedBy;
    }

    public void setMostImpactedBy(String mostImpactedBy) {
        this.mostImpactedBy = mostImpactedBy;
    }

    public BigDecimal getOrderedRevenues() {
        return orderedRevenues;
    }

    public void setOrderedRevenues(BigDecimal orderedRevenues) {
        this.orderedRevenues = orderedRevenues;
    }

    public Double getOrderedRevenuesPercentChange() {
        return orderedRevenuesPercentChange;
    }

    public void setOrderedRevenuesPercentChange(Double orderedRevenuesPercentChange) {
        this.orderedRevenuesPercentChange = orderedRevenuesPercentChange;
    }
}
