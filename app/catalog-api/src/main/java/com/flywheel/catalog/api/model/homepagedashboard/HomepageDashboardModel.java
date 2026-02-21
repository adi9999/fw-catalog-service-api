package com.flywheel.catalog.api.model.homepagedashboard;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class HomepageDashboardModel {

    private Double cutRate = null;
    private Double wos = null;
    private Double glanceViews = null;
    private Double conversionRate = null;
    private Double orderedRevenue = null;
    private Double orderedProductSales = null;
    private Double conversion = null;
    private Double buyBoxPercentage = null;
    private Double pageViews = null;
    private HomepageDashboardChangeMetric glanceViewsChange = new HomepageDashboardChangeMetric();
    private HomepageDashboardChangeMetric conversionRateChange = new HomepageDashboardChangeMetric();
    private HomepageDashboardChangeMetric orderedRevenueChange = new HomepageDashboardChangeMetric();
    private HomepageDashboardChangeMetric orderedProductSalesChange = new HomepageDashboardChangeMetric();
    private HomepageDashboardChangeMetric conversionChange = new HomepageDashboardChangeMetric();
    private HomepageDashboardChangeMetric pageViewsChange = new HomepageDashboardChangeMetric();
    private static final String RED = "red";
    private static final String GREEN = "green";
    private static final String BLACK = "black";

    public HomepageDashboardModel() { }

    private HomepageDashboardModel(Map<String, Object> row) {
        this.cutRate = getDoubleValue(row.get("cut_rate"));
        this.wos = getDoubleValue(row.get("wos"));
        this.glanceViews = getDoubleValue(row.get("glanceviews"));
        this.conversionRate = getDoubleValue(row.get("conversion_rate"));
        this.orderedRevenue = getDoubleValue(row.get("orderedrevenue"));
        this.orderedProductSales = getDoubleValue(row.get("ordered_product_sales"));
        this.conversion = getDoubleValue(row.get("conversion"));
        this.buyBoxPercentage = getDoubleValue(row.get("buy_box_percentage"));
        this.pageViews = getDoubleValue(row.get("total_pageviews"));

        this.glanceViewsChange.setPreviousMonth(getDoubleValue(row.get("pm_glanceviews")));
        this.glanceViewsChange.setLastYear(getDoubleValue(row.get("ly_glanceviews")));
        this.glanceViewsChange.setLatestMonth(getDoubleValue(row.get("lm_glanceviews")));

        this.conversionChange.setPreviousMonth(getDoubleValue(row.get("pm_conversion")));
        this.conversionChange.setLastYear(getDoubleValue(row.get("ly_conversion")));
        this.conversionChange.setLatestMonth(getDoubleValue(row.get("lm_conversion")));

        this.orderedRevenueChange.setPreviousMonth(getDoubleValue(row.get("pm_orderedrevenue")));
        this.orderedRevenueChange.setLastYear(getDoubleValue(row.get("ly_orderedrevenue")));
        this.orderedRevenueChange.setLatestMonth(getDoubleValue(row.get("lm_orderedrevenue")));

        this.orderedProductSalesChange.setPreviousMonth(getDoubleValue(row.get("pm_ordered_product_sales")));
        this.orderedProductSalesChange.setLastYear(getDoubleValue(row.get("ly_ordered_product_sales")));
        this.orderedProductSalesChange.setLatestMonth(getDoubleValue(row.get("lm_ordered_product_sales")));

        this.conversionRateChange.setPreviousMonth(getDoubleValue(row.get("pm_conversion_rate")));
        this.conversionRateChange.setLastYear(getDoubleValue(row.get("ly_conversion_rate")));
        this.conversionRateChange.setLatestMonth(getDoubleValue(row.get("lm_conversion_rate")));

        this.pageViewsChange.setPreviousMonth(getDoubleValue(row.get("pm_total_pageviews")));
        this.pageViewsChange.setLastYear(getDoubleValue(row.get("ly_total_pageviews")));
        this.pageViewsChange.setLatestMonth(getDoubleValue(row.get("lm_total_pageviews")));
    }

    private Double getDoubleValue(Object value) {
        return value == null ? null :
                value instanceof BigDecimal ? ((BigDecimal) value).doubleValue() :
                value instanceof Long ? ((Long) value).doubleValue() : null;
    }


    public static HomepageDashboardModel build(Map<String, Object> row) {
        return new HomepageDashboardModel(row);
    }

    public Map<String, String> getPropertyNames() {
        Map<String, String> result = new HashMap<>();
        Field[] fields = this.getClass().getDeclaredFields();
        for (Field field : fields) {
            String name = field.getName();
            String changeProp = name + "Change";
            try {
                this.getClass().getDeclaredField(changeProp);
                result.put(name, changeProp);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return result;
    }

    public Map<String, Object> getChangeMetrics() {
        Map<String, Object> change = new HashMap<>();
        Map<String, String> metrics = getPropertyNames();

        for (Map.Entry<String, String> metric : metrics.entrySet()) {
            String currentPropertyName = metric.getKey();
            String changePropertyName = metric.getValue();
            change.put(currentPropertyName, calculateChangeMetric(currentPropertyName, changePropertyName));
        }
        return change;
    }

    public Map<String, Object> calculateChangeMetric(String currentPropName, String changePropName) {
        HomepageDashboardChangeMetric changeValues = this.getField(changePropName, HomepageDashboardChangeMetric.class);
        Number currentValue = this.getField(currentPropName, Number.class);
        Number prevMonthValue = changeValues.getPreviousMonth();
        Number lastYearValue = changeValues.getLastYear();
        Number latestMonthValue = changeValues.getLatestMonth();

        if ((currentValue == null || lastYearValue == null) && (prevMonthValue == null || latestMonthValue == null)) {
            return Collections.emptyMap();
        }

        Double prevMonthPercentChange = 0.0;
        String prevMonthColor = "";
        Double lastYearPercentChange = 0.0;
        String lastYearColor = "";

        if (isNotNullOrZero(prevMonthValue) && isNotNullOrZero(latestMonthValue)) {
            prevMonthPercentChange = getPercentageChange(latestMonthValue, prevMonthValue);
            prevMonthColor = getColorCode(latestMonthValue.doubleValue(), prevMonthValue.doubleValue());
        }

        if (isNotNullOrZero(currentValue) && isNotNullOrZero(lastYearValue)) {
            lastYearPercentChange = getPercentageChange(currentValue, lastYearValue);
            lastYearColor = getColorCode(currentValue.doubleValue(), lastYearValue.doubleValue());
        }

        return Map.of(
                "lastYearPercentChange", lastYearPercentChange,
                "lastYearColor", lastYearColor,
                "prevMonthPercentChange", prevMonthPercentChange,
                "prevMonthColor", prevMonthColor
        );
    }

    private static boolean isNotNullOrZero(Number prevMonthValue) {
        return prevMonthValue != null && prevMonthValue.doubleValue() != 0;
    }


    private static double getPercentageChange(Number currentValue, Number previousValue) {
        return ((currentValue.doubleValue() / previousValue.doubleValue()) - 1) * 100;
    }


    private static String getColorCode(Double currentValue, Double previousValue) {
        if (currentValue.equals(previousValue)) {
            return BLACK;
        }
        return currentValue > previousValue ? GREEN : RED;
    }

    public <T> T getField(String fieldName, Class<T> fieldType) {
        try {
            Field field = getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(this);
            return fieldType.cast(value);
        } catch (NoSuchFieldException | IllegalAccessException | ClassCastException e) {
            return null;
        }
    }

    public Double getCutRate() {
        return cutRate;
    }

    public void setCutRate(Double cutRate) {
        this.cutRate = cutRate;
    }

    public Double getWos() {
        return wos;
    }

    public void setWos(Double wos) {
        this.wos = wos;
    }

    public Double getGlanceViews() {
        return glanceViews;
    }

    public void setGlanceViews(Double glanceViews) {
        this.glanceViews = glanceViews;
    }

    public Double getConversionRate() {
        return conversionRate;
    }

    public void setConversionRate(Double conversionRate) {
        this.conversionRate = conversionRate;
    }

    public Double getOrderedRevenue() {
        return orderedRevenue;
    }

    public void setOrderedRevenue(Double orderedRevenue) {
        this.orderedRevenue = orderedRevenue;
    }

    public Double getOrderedProductSales() {
        return orderedProductSales;
    }

    public void setOrderedProductSales(Double orderedProductSales) {
        this.orderedProductSales = orderedProductSales;
    }

    public Double getConversion() {
        return conversion;
    }

    public void setConversion(Double conversion) {
        this.conversion = conversion;
    }

    public Double getBuyBoxPercentage() {
        return buyBoxPercentage;
    }

    public void setBuyBoxPercentage(Double buyBoxPercentage) {
        this.buyBoxPercentage = buyBoxPercentage;
    }

    public Double getPageViews() {
        return pageViews;
    }

    public void setPageViews(Double pageViews) {
        this.pageViews = pageViews;
    }
}
