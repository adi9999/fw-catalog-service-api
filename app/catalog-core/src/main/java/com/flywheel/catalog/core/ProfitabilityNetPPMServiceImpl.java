package com.flywheel.catalog.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmModel;
import com.flywheel.catalog.api.model.profitability.ProfitabilityNetPpmTotalModel;
import com.flywheel.catalog.api.repository.ProfitabilityNetPPMRepository;
import com.flywheel.catalog.api.service.ProfitabilityNetPPMService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.ProfitabilityNetPPMFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.util.FlywheelUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.stereotype.Service;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;
import static java.util.Comparator.comparing;

@Service
public class ProfitabilityNetPPMServiceImpl extends AbstractRetailDates implements ProfitabilityNetPPMService {

    @Value("${lambda.export.profitability.netppm}")
    private String exportLambdaNetPPM;

    @Autowired
    private ProfitabilityNetPPMRepository repository;


    @Override
    public String generateExportByFilter(ProfitabilityNetPPMFilter filter) {

        ObjectMapper objectMapper = new ObjectMapper();
        String filterJson = "";
        try {
            filterJson = objectMapper.writeValueAsString(filter);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        String fileUrl = invokingExportLambda(filterJson);
        return fileUrl.replace("\"", "");
    }

    //we have tested export in a wrapper function and also we do not need to mock commons
    // function and create thread in unit tests so no need to consider this for coverage
    public String invokingExportLambda(String requestPayload) {

        String resultFileUrl;
        ByteBuffer result = invokeLambda(exportLambdaNetPPM, requestPayload);

        CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
        try {
            resultFileUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8);
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
            throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
                    FlywheelErrorMessages.TECHNICAL_EXCEPTION);
        }
        return resultFileUrl;
    }

        @Override
    public PaginationList<ProfitabilityNetPpmModel> findAll(ProfitabilityNetPPMFilter filter) {

        List<ProfitabilityNetPpmModel> result =  repository.findAll(filter);
        List<ProfitabilityNetPpmModel> paginatedResult = paginateResults(result,
                filter.getPagingAttributes().getPage(),
                filter.getPagingAttributes().getPageSize(),
                filter.getPagingAttributes().getOrderAttribute(),
                filter.getPagingAttributes().getOrderAscending());

        return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(),
                filter.getPagingAttributes().getPageSize(), (long) result.size(),
                filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending(),
                paginatedResult);

    }

    @Override
    public ProfitabilityNetPpmTotalModel getTotalRowData(ProfitabilityNetPPMFilter filter) {

        //final String tempTableName = repository.generateTempTable(filter);
        var model= repository.getTotalRowData(filter);
        //repository.dropTempTable(tempTableName);
        return model;
    }

    private List<ProfitabilityNetPpmModel> paginateResults(List<ProfitabilityNetPpmModel> resultsAsin, Integer page, Integer pageSize, String orderAttribute, Boolean orderAscending) {

        if(!orderAttribute.isEmpty()) {
            switch (orderAttribute) {
                case "asin":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getAsin, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getAsin, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "brand":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getBrand, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getBrand, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "productTitle":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getProductTitle, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getProductTitle, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "subcategory":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getSubcategory, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getSubcategory, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "segment":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getSegment, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getSegment, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "averageSalePrice":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getAverageSalePrice, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getAverageSalePrice, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "cost":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getCost, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getCost, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "ppu":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getPpu, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getPpu, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "base":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getBase, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getBase, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "freight":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getFreight, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getFreight, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "da":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getDa, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getDa, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;
                case "net_ppu":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getNet_ppu, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getNet_ppu, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;
                    
                case "net_ppm":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getNet_ppm, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getNet_ppm, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;
                case "vcAccount":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getVcAccount, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getVcAccount, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;
                case "netPpuGrossProfit":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getNetPpuGrossProfit, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getNetPpuGrossProfit, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;
                case "shippedUnits":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getShippedUnits, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getShippedUnits, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;
                case "netPpmAmz":
                    if (!orderAscending) {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getNetPpmAmz, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(resultsAsin, comparing(ProfitabilityNetPpmModel::getNetPpmAmz, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;
            }
        }

        int from = page == 1 ? 0 : (page - 1) * pageSize;
        int to = resultsAsin.size() < pageSize ? resultsAsin.size() : page == 1 ? pageSize : Math.min(page * pageSize, resultsAsin.size());

        return resultsAsin.subList(from , to);
    }
}
