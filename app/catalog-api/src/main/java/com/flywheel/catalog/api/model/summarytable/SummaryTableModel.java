package com.flywheel.catalog.api.model.summarytable;

import com.flywheel.commons.datatype.ComparisonType;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

/**
 * @author z.tariq
 */

public class SummaryTableModel {
    private static final Logger LOGGER = LoggerFactory.getLogger(SummaryTableModel.class);
    private String groupBy;

    public Long getSegmentationValueId() {
        return segmentationValueId;
    }

    public void setSegmentationValueId(Long segmentationValueId) {
        this.segmentationValueId = segmentationValueId;
    }

    private Long segmentationValueId;
    private Long businessUnitId;
    private String businessUnitName;

    public Long getBusinessUnitId() {
        return businessUnitId;
    }

    public void setBusinessUnitId(Long businessUnitId) {
        this.businessUnitId = businessUnitId;
    }

    public String getBusinessUnitName() {
        return businessUnitName;
    }

    public void setBusinessUnitName(String businessUnitName) {
        this.businessUnitName = businessUnitName;
    }



    private Double glanceViews;
    private Double conversionRate;
    private Double shippedCogs;
    private Double orderedRevenue;
    private Double orderedUnits;
    private Double averageSellingPrice;
    private Double clicks;
    private Double weightedRepOos;
    private Double lostOpportunity;
    private Double lbbLostOpportunity;
    private Double spSpend;
    private Double cpc;
    private Double shippedUnits;
    private Double shippedRevenue;
    private Double unitsInStock;
    private Double attributedSales14d;
    private Double attributedUnits14d;
    private Double salesPercent;
    private Double cpa;
    private Double weightedRepOosNumerator;
    private Double weightedRepOosDenominator;
    private Double attributedConversion;
    private Double totalOrderItems;
    private Double totalSessions;
    private Double totalPageviews;
    private Double buyBoxPercentage;
    private String asinTitle;

    public SummaryTableModel() {
    }

    public static SummaryTableModel build(ResultSet resultSet) {
        SummaryTableModel summary = new SummaryTableModel();
        try {
            if( doesColumnExist("totalorderitems", resultSet)) {
                summary.totalOrderItems = resultSet.getDouble("totalorderitems");
                summary.totalOrderItems = resultSet.wasNull() ? null : summary.totalOrderItems;
            }

            if( doesColumnExist("totalsessions", resultSet)) {
                summary.totalSessions = resultSet.getDouble("totalsessions");
                summary.totalSessions = resultSet.wasNull() ? null : summary.totalSessions;
            }

            if( doesColumnExist("totalpageviews", resultSet)) {
                summary.totalPageviews = resultSet.getDouble("totalpageviews");
                summary.totalPageviews = resultSet.wasNull() ? null : summary.totalPageviews;
            }

            if( doesColumnExist("buyboxpercentage", resultSet)) {
                summary.buyBoxPercentage = resultSet.getDouble("buyboxpercentage");
                summary.buyBoxPercentage = resultSet.wasNull() ? null : summary.buyBoxPercentage;
            }

            if( doesColumnExist("s_orderedrevenue", resultSet)) {
                summary.orderedRevenue = resultSet.getDouble("s_orderedrevenue");
                summary.orderedRevenue = resultSet.wasNull() ? null : summary.orderedRevenue;
            }

            if( doesColumnExist("s_orderedunits", resultSet)) {

                summary.orderedUnits = resultSet.getDouble("s_orderedunits");
                summary.orderedUnits = resultSet.wasNull() ? null : summary.orderedUnits;
            }

            if( doesColumnExist("s_shippedcogs", resultSet)) {

                summary.shippedCogs = resultSet.getDouble("s_shippedcogs");
                summary.shippedCogs = resultSet.wasNull() ? null : summary.shippedCogs;
            }

            if( doesColumnExist("s_shippedUnits", resultSet)) {

                summary.shippedUnits = resultSet.getDouble("s_shippedUnits");
                summary.shippedUnits = resultSet.wasNull() ? null : summary.shippedUnits;
            }

            if( doesColumnExist("s_shippedrevenue", resultSet)) {

                summary.shippedRevenue = resultSet.getDouble("s_shippedrevenue");
                summary.shippedRevenue = resultSet.wasNull() ? null : summary.shippedRevenue;
            }

            if( doesColumnExist("asp", resultSet)) {

                summary.averageSellingPrice = resultSet.getDouble("asp");
                summary.averageSellingPrice = resultSet.wasNull() ? null : summary.averageSellingPrice;
            }

            if( doesColumnExist("s_unitsinstock", resultSet)) {

                summary.unitsInStock = resultSet.getDouble("s_unitsinstock");
                summary.unitsInStock = resultSet.wasNull() ? null : summary.unitsInStock;
            }
            if( doesColumnExist("s_attributedSales14d", resultSet)) {

                summary.attributedSales14d = resultSet.getDouble("s_attributedSales14d");
                summary.attributedSales14d = resultSet.wasNull() ? null : summary.attributedSales14d;
            }

            if( doesColumnExist("attributedUnits14d", resultSet)) {

                summary.attributedUnits14d = resultSet.getDouble("attributedUnits14d");
                summary.attributedUnits14d = resultSet.wasNull() ? null : summary.attributedUnits14d;
            }

            if( doesColumnExist("salesPercent", resultSet)) {

                summary.salesPercent = resultSet.getDouble("salesPercent");
                summary.salesPercent = resultSet.wasNull() ? null : summary.salesPercent;
            }

            if( doesColumnExist("clicks", resultSet)) {

                summary.clicks = resultSet.getDouble("clicks");
                summary.clicks = resultSet.wasNull() ? null : summary.clicks;
            }

            if( doesColumnExist("spend", resultSet)) {

                summary.spSpend = resultSet.getDouble("spend");
                summary.spSpend = resultSet.wasNull() ? null : summary.spSpend;
            }

            if( doesColumnExist("cpc", resultSet)) {

                summary.cpc = resultSet.getDouble("cpc");
                summary.cpc = resultSet.wasNull() ? null : summary.cpc;
            }

            if( doesColumnExist("cpa", resultSet)) {

                summary.cpa = resultSet.getDouble("cpa");
                summary.cpa = resultSet.wasNull() ? null : summary.cpa;
            }

            if( doesColumnExist("glanceViews", resultSet)) {

                summary.glanceViews = resultSet.getDouble("glanceViews");
                summary.glanceViews = resultSet.wasNull() ? null : summary.glanceViews;
            }
            if( doesColumnExist("lost_opportunity", resultSet)) {
                summary.lostOpportunity = resultSet.getDouble("lost_opportunity");
                summary.lostOpportunity = resultSet.wasNull() ? null : summary.lostOpportunity;
            }

            if( doesColumnExist("weighted_rep_oos", resultSet)) {
                summary.weightedRepOos = resultSet.getDouble("weighted_rep_oos");
                summary.weightedRepOos = resultSet.wasNull() ? null : summary.weightedRepOos;
            }

            if( doesColumnExist("lbb_lost_opportunity",resultSet)) {
                summary.lbbLostOpportunity = resultSet.getDouble("lbb_lost_opportunity");
                summary.lbbLostOpportunity = resultSet.wasNull() ? null : summary.lbbLostOpportunity;
            }

            if( doesColumnExist("conversionRate",resultSet)) {
                summary.conversionRate = resultSet.getDouble("conversionRate");
                summary.conversionRate = resultSet.wasNull() ? null : summary.conversionRate;
            }

            if( doesColumnExist("weighted_rep_oos_1",resultSet)) {
                summary.weightedRepOosNumerator = resultSet.getDouble("weighted_rep_oos_1");
                summary.weightedRepOosNumerator = resultSet.wasNull() ? null : summary.weightedRepOosNumerator;
            }

            if( doesColumnExist("weighted_rep_oos_2",resultSet)) {
                summary.weightedRepOosDenominator = resultSet.getDouble("weighted_rep_oos_2");
                summary.weightedRepOosDenominator = resultSet.wasNull() ? null : summary.weightedRepOosDenominator;
            }

            if( doesColumnExist("attributedconversion",resultSet)) {
                summary.attributedConversion = resultSet.getDouble("attributedconversion");
                summary.attributedConversion = resultSet.wasNull() ? null : summary.attributedConversion;
            }

            if( doesColumnExist("businessunit_bk",resultSet)) {
                summary.businessUnitId = resultSet.getLong("businessunit_bk");
                summary.businessUnitId = resultSet.wasNull() ? null : summary.businessUnitId;
            }

            if( doesColumnExist("businessunitname",resultSet)) {
                summary.businessUnitName = resultSet.getString("businessunitname");
                summary.businessUnitName = resultSet.wasNull() ? null : summary.businessUnitName;
            }

            if( doesColumnExist("asin_title",resultSet)) {
                summary.asinTitle = resultSet.getString("asin_title");
                summary.asinTitle = resultSet.wasNull() ? null : summary.asinTitle;
            }

            if( doesColumnExist("segmentation_value_id",resultSet)) {
                summary.segmentationValueId = resultSet.getLong("segmentation_value_id");
                summary.segmentationValueId = resultSet.wasNull() ? null : summary.segmentationValueId;
            }

            if(doesColumnExist("segmentation_value", resultSet)) {
                summary.groupBy = resultSet.getString("segmentation_value");
            } else if (doesColumnExist("profitability", resultSet)) {
                summary.groupBy = resultSet.getString("profitability");
            } else if (doesColumnExist("asin_bk", resultSet)) {
                summary.groupBy = resultSet.getString("asin_bk");
            } else if (doesColumnExist("businessunitname", resultSet)) {
                summary.groupBy = resultSet.getString("businessunitname");
            }  else {
                summary.groupBy = StringUtils.EMPTY;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return summary;
    }

    public static boolean doesColumnExist(String columnName, ResultSet rs){
        try {
            ResultSetMetaData meta = rs.getMetaData();
            int numCol = meta.getColumnCount();
            for (int i = 1; i <= numCol; i++) {
                if (meta.getColumnName(i).equalsIgnoreCase(columnName)) {
                    return true;
                }
            }
        }catch (SQLException e){
            LOGGER.info("SummaryTableModel doesColumnExist() Exception for Column " + columnName + ": "+ e.getMessage());
        }
        return false;
    }

    public Number getPropertyValue( String property) {
        if ( property == null) {
            return null;
        }
        Class<?> c = this.getClass();
        Field field = null;
        try {
            field = c.getDeclaredField(property);
            field.setAccessible(true);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        try {
            if (field != null) {
                return (Number) field.get(this);
            }
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Set<String> getNonComparisonProperties() {
        Set<String> nonComparisonProperties = new HashSet<String>();
        nonComparisonProperties.add("businessUnitId");
        nonComparisonProperties.add("segmentationValueId");
        nonComparisonProperties.add("businessUnitName");
        nonComparisonProperties.add("asinTitle");
        nonComparisonProperties.add("groupBy");
        nonComparisonProperties.add("LOGGER");
        return nonComparisonProperties;
    }

    public static Set<String> getComparisonProperties() {
        Set<String> properties = new HashSet<>();
        Set<String> nonComparisonProperties = getNonComparisonProperties();
        Field[] fields = SummaryTableModel.class.getDeclaredFields();
        for (Field f : fields) {
            if (!nonComparisonProperties.contains(f.getName())) {
                properties.add(f.getName());
            }
        }
        return properties;
    }

    public static BigDecimal getChange(
            ComparisonType periodComparison,
            SummaryTableModel model,
            SummaryTableModel lastModel,
            String property) {
        BigDecimal percentageDecimal = null;
        if(periodComparison.equals(ComparisonType.YOY) || periodComparison.equals(ComparisonType.POP)) {
            Double changeValue = model
                    .getYOYChange(lastModel, property);
            if (changeValue != null) {
                percentageDecimal =
                        new BigDecimal(changeValue).setScale(
                                2,
                                RoundingMode.HALF_UP);
            }
        } else if(periodComparison.equals(ComparisonType.IYA) || periodComparison.equals(ComparisonType.IPP)) {
            Double changeValue = model
                    .getIYAChange(lastModel, property);
            if (changeValue != null) {
                percentageDecimal =
                        new BigDecimal(changeValue).setScale(
                                2,
                                RoundingMode.HALF_UP);
            }
        }

        return percentageDecimal;
    }

    public Double getYOYChange(SummaryTableModel lastModel, String property) {
        Number currValue = this.getPropertyValue( property); // get curr value
        Number oldValue = lastModel.getPropertyValue(property); // get old value
        if (currValue == null || oldValue == null || oldValue.doubleValue() == 0) {
            return null;
        }
        return ((currValue.doubleValue() - oldValue.doubleValue())
                / oldValue.doubleValue()) *100;
    }

    public Double getIYAChange(SummaryTableModel lastModel, String property) {
        Number currValue = this.getPropertyValue( property); // get curr value
        Number oldValue = lastModel.getPropertyValue(property); // get old value
        if (currValue == null || oldValue == null || oldValue.doubleValue() == 0) {
            return null;
        }
        return (currValue.doubleValue() / oldValue.doubleValue()) *100 ;
    }

    public String getGroupBy() {
        return groupBy;
    }

    public void setGroupBy(String groupBy) {
        this.groupBy = groupBy;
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

    public Double getShippedCogs() {
        return shippedCogs;
    }

    public void setShippedCogs(Double shippedCogs) {
        this.shippedCogs = shippedCogs;
    }

    public Double getOrderedUnits() {
        return orderedUnits;
    }

    public void setOrderedUnits(Double orderedUnits) {
        this.orderedUnits = orderedUnits;
    }

    public Double getAverageSellingPrice() {
        return averageSellingPrice;
    }

    public void setAverageSellingPrice(Double averageSellingPrice) {
        this.averageSellingPrice = averageSellingPrice;
    }

    public Double getClicks() {
        return clicks;
    }

    public void setClicks(Double clicks) {
        this.clicks = clicks;
    }

    public Double getWeightedRepOos() {
        return weightedRepOos;
    }

    public void setWeightedRepOos(Double weightedRepOos) {
        this.weightedRepOos = weightedRepOos;
    }

    public Double getLbbLostOpportunity() {
        return lbbLostOpportunity;
    }

    public void setLbbLostOpportunity(Double lbbLostOpportunity) {
        this.lbbLostOpportunity = lbbLostOpportunity;
    }

    public Double getSpSpend() {
        return spSpend;
    }

    public void setSpSpend(Double spSpend) {
        this.spSpend = spSpend;
    }

    public Double getCpc() {
        return cpc;
    }

    public void setCpc(Double cpc) {
        this.cpc = cpc;
    }

    public Double getShippedUnits() {
        return shippedUnits;
    }

    public void setShippedUnits(Double shippedUnits) {
        this.shippedUnits = shippedUnits;
    }

    public Double getShippedRevenue() {
        return shippedRevenue;
    }

    public void setShippedRevenue(Double shippedRevenue) {
        this.shippedRevenue = shippedRevenue;
    }

    public Double getUnitsInStock() {
        return unitsInStock;
    }

    public void setUnitsInStock(Double unitsInStock) {
        this.unitsInStock = unitsInStock;
    }

    public Double getAttributedSales14d() {
        return attributedSales14d;
    }

    public void setAttributedSales14d(Double attributedSales14d) {
        this.attributedSales14d = attributedSales14d;
    }

    public Double getAttributedUnits14d() {
        return attributedUnits14d;
    }

    public void setAttributedUnits14d(Double attributedUnits14d) {
        this.attributedUnits14d = attributedUnits14d;
    }

    public Double getSalesPercent() {
        return salesPercent;
    }

    public void setSalesPercent(Double salesPercent) {
        this.salesPercent = salesPercent;
    }

    public Double getCpa() {
        return cpa;
    }

    public void setCpa(Double cpa) {
        this.cpa = cpa;
    }

    public Double getOrderedRevenue() {
        return orderedRevenue;
    }

    public void setOrderedRevenue(Double orderedRevenue) {
        this.orderedRevenue = orderedRevenue;
    }

    public Double getLostOpportunity() {
        return lostOpportunity;
    }

    public void setLostOpportunity(Double lostOpportunity) {
        this.lostOpportunity = lostOpportunity;
    }

    public Double getWeightedRepOosNumerator() {
        return weightedRepOosNumerator;
    }

    public void setWeightedRepOosNumerator(Double weightedRepOosNumerator) {
        this.weightedRepOosNumerator = weightedRepOosNumerator;
    }

    public Double getWeightedRepOosDenominator() {
        return weightedRepOosDenominator;
    }

    public void setWeightedRepOosDenominator(Double weightedRepOosDenominator) {
        this.weightedRepOosDenominator = weightedRepOosDenominator;
    }

    public Double getAttributedConversion() {
        return attributedConversion;
    }

    public void setAttributedConversion(Double attributedConversion) {
        this.attributedConversion = attributedConversion;
    }

    public Double getTotalOrderItems() {
        return totalOrderItems;
    }

    public void setTotalOrderItems(Double totalOrderItems) {
        this.totalOrderItems = totalOrderItems;
    }

    public Double getTotalSessions() {
        return totalSessions;
    }

    public void setTotalSessions(Double totalSessions) {
        this.totalSessions = totalSessions;
    }

    public Double getTotalPageviews() {
        return totalPageviews;
    }

    public void setTotalPageviews(Double totalPageviews) {
        this.totalPageviews = totalPageviews;
    }

    public Double getBuyBoxPercentage() {
        return buyBoxPercentage;
    }

    public void setBuyBoxPercentage(Double buyBoxPercentage) {
        this.buyBoxPercentage = buyBoxPercentage;
    }

    public String getAsinTitle() {
        return asinTitle;
    }

    public void setAsinTitle(String asinTitle) {
        this.asinTitle = asinTitle;
    }

    public boolean correlatesWith(SummaryTableModel lastModel) {

        if(lastModel == null){
            return false;
        }else{
            boolean segmentationEquality = false;
            boolean buEquality = businessUnitId == null
                    || businessUnitId.equals(lastModel.businessUnitId);

            if(segmentationValueId != null){
                segmentationEquality =
                        segmentationValueId.equals(lastModel.segmentationValueId);
            }else if(groupBy != null){
                segmentationEquality =
                        groupBy.equals(lastModel.groupBy);
            }
            return segmentationEquality && buEquality;
        }
    }
}
