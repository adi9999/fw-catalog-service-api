package com.flywheel.catalog.resource.model.salescorrelationmodel;

import java.math.BigDecimal;

public class ProductResourceModel {
    private String product;
    private String image;
    private Boolean isPriority;
    private String profitablilty;
    private BigDecimal sales;
    private Double salesPercentChange;
    private BigDecimal orderedRevenues;
    private Double orderedRevenuesPercentChange;
    private BigDecimal adSpend;
    private String mostImpactedBy;
    private String productTitle;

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
