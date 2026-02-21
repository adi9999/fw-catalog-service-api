package com.flywheel.catalog.api.model.scratchpad;


import com.flywheel.commons.datatype.ComparisonType;
import com.flywheel.commons.datatype.PeriodComparisonEnum;

import java.util.Set;

public class SummaryChangeModel {

    private Double changeValue;

    private String colorCode;

    private static final Set<String> reversedProperties =
            Set.of("SPSPEND", "CPC", "CPA","WEIGHTEDREPOOS","LOSTOPPORTUNITY","LBBLOSTOPPORTUNITY");
    private static final Set<String> neutralProperties =
            Set.of("SALESPERCENT");
    private static final String RED = "red";
    private static final String GREEN = "green";
    private static final String BLACK = "black";

    public SummaryChangeModel(
            Double changeValue,
            ComparisonType periodComparison,
            String property) {
        this.changeValue = changeValue;
        if(periodComparison.equals(ComparisonType.IYA) || periodComparison.equals(ComparisonType.IPP))
            allocateColor(property, changeValue, 100);
        else
            allocateColor(property,changeValue,0);
    }

    private void allocateColor(String property, Double changeValue, int baseValue) {
        if(neutralProperties.contains(property.toUpperCase()))
        {
            colorCode = BLACK;
        }
        else {
            if (reversedProperties.contains(property.toUpperCase())) {
                if (changeValue > baseValue) {
                    colorCode = RED;
                } else {
                    colorCode = GREEN;
                }
            } else {
                if (changeValue < baseValue) {
                    colorCode = RED;
                } else {
                    colorCode = GREEN;
                }
            }
        }
    }

    public Double getChangeValue() {
        return changeValue;
    }

    public void setChangeValue(Double changeValue) {
        this.changeValue = changeValue;
    }

    public String getColorCode() {
        return colorCode;
    }

    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
    }
}
