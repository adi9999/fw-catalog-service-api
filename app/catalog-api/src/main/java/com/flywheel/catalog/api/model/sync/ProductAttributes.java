package com.flywheel.catalog.api.model.sync;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Optional;


public enum ProductAttributes {

    PRODUCT_TITLE(OperationLevel.PRODUCT, "PRODUCT_TITLE"),

    THUMBNAIL(OperationLevel.PRODUCT, "PRODUCT_THUMBNAIL"),

    URL(OperationLevel.PRODUCT, "PRODUCT_URL"),

    CATEGORY_LEVEL_1(OperationLevel.SEGMENT, "CC fwcustomasinmetadata1"),

    CATEGORY_LEVEL_2(OperationLevel.SEGMENT, "CC fwcustomasinmetadata2"),

    CATEGORY_LEVEL_3(OperationLevel.SEGMENT, "CC fwcustomasinmetadata3"),

    BRAND(OperationLevel.SEGMENT, "CC DEFAULT BRAND SEGMENT"),

    MANUFACTURER(OperationLevel.SEGMENT, "CC DEFAULT MANUFACTURER SEGMENT"),

    ALL_SEGMENTATIONS(OperationLevel.SEGMENT, null);

    private final OperationLevel operationLevel;

    private final String name;


    ProductAttributes(OperationLevel operationLevel, String name) {
        this.operationLevel = operationLevel;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public OperationLevel getOperationLevel() {
        return operationLevel;
    }

    public static ProductAttributes FromString(String productAttribute) {
        return Optional.ofNullable(productAttribute).flatMap(product -> Arrays.stream(ProductAttributes.values())
                .filter(thisAttribute -> productAttribute.equalsIgnoreCase(thisAttribute.toString()))
                .findFirst()).orElse(ALL_SEGMENTATIONS);
    }

    public enum OperationLevel {
        PRODUCT,
        SEGMENT;
    }
}
