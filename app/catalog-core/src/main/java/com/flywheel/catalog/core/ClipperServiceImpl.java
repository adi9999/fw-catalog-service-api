package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.clipper.*;
import com.flywheel.catalog.api.model.clipper.ClipperVariatedGraphModel;
import com.flywheel.catalog.api.repository.ClipperRepository;
import com.flywheel.catalog.api.service.ClipperService;
import com.flywheel.commons.datatype.PaginationList;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.ClipperFilter;
import com.flywheel.commons.io.IOUtility;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.util.FlywheelUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.time.format.DateTimeFormatter;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelAWSUtils.uploadFileToS3Bucket;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;
import static java.util.Comparator.comparing;

/**
 * @author nauzeb.akhtar
 */

@Service
public class ClipperServiceImpl implements ClipperService {

    private final static Logger LOGGER = LoggerFactory.getLogger(ClipperServiceImpl.class);

    @Autowired
    @Qualifier("MySqlTransactionHandler")
    private TransactionHandler transactionHandler;

    @Value("${lambda.export.automated.cases.clipper}")
    private String clipperAutomatedCasesExportLambda;

    @Autowired
    private ClipperRepository clipperRepository;

    @Value("${lambda.export.clipper}")
    private String exportLambda;

    @Value("${aws.s3.endpointUrl}")
    private String endpointUrl;

    @Value("${aws.s3.bucket.csvFiles}")
    private String bucketName;

    @Value("${lambda.import.automated.cases.clipper}")
    private String clipperAutomatedCasesImportLambda;

    /*@Override
    public ClipperTopGridModel getTopGridData(ClipperFilter filter) {
        return clipperRepository.getTopGridData(filter);
    }*/

    @Override
    public ClipperTimeGraphTopGridModel getTimeGraphTopGridData(ClipperFilter filter) {
        return clipperRepository.getTimeGraphTopGridData(filter);
    }

    @Override
    public Boolean create(ClipperAutomatedCaseModel content) {

         return transactionHandler.runInTransaction(() -> clipperRepository.createClipperCase(content.getAsinIds(),content.getCaseTypeIds(),content.getCadence(), content.getBusinessUnitId(),content.getUserId()));
    }

    @Override
    public List<String> getClientAccounts(Long businessUnitId) {
        return clipperRepository.getClientAccounts(businessUnitId);
    }

    public List<ClipperGraphModel> getClipperGraph(ClipperFilter filter) {
        return clipperRepository.getClipperGraph(filter);
    }

    @Override
    public List<ClipperTimeGraphModel> getClipperTimeGraph(ClipperFilter filter) {
        return clipperRepository.getClipperTimeGraph(filter);
    }

    public ClipperVariatedGraphAggregatedModel getClipperVariationGraph(ClipperFilter filter) {
        List<ClipperVariatedGraphModel> dataModels = clipperRepository.getClipperVariationGraph(filter);
        final ClipperVariatedGraphAggregatedModel clipperVariatedGraphAggregatedModel = new ClipperVariatedGraphAggregatedModel();

        clipperVariatedGraphAggregatedModel.setDateKeys(dataModels.stream().map(ClipperVariatedGraphModel::getDateKey).distinct()
                .sorted(Comparator.comparing(x -> LocalDate.parse(x, DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
                .collect(Collectors.toList()));

        final List<ClipperGroupByTypeModel> clipperGroupByTypeModel = new ArrayList<>();
        Map<String, List<ClipperVariatedGraphModel>> result = dataModels.stream().collect(
                Collectors.groupingBy(ClipperVariatedGraphModel::getBrand));

        //set null model for dates against which data is not available
        Iterator it1 = result.entrySet().iterator();
        while (it1.hasNext()) {
            Map.Entry item = (Map.Entry) it1.next();
            String brandName = (String) item.getKey();
            List<ClipperVariatedGraphModel> variatedGraphModelList = (List<ClipperVariatedGraphModel>) item.getValue();

            List<ClipperVariatedGraphModel> updatedModel = new ArrayList<>();
            Map<String,ClipperVariatedGraphModel> availableDates = new HashMap<>();
            variatedGraphModelList.stream().forEach(x -> {availableDates.put(x.getDateKey(), x);});

            for(String dateKey : clipperVariatedGraphAggregatedModel.getDateKeys()) {
                if(!availableDates.containsKey(dateKey)) {
                    ClipperVariatedGraphModel clipperVariatedGraphModel = new ClipperVariatedGraphModel(dateKey, brandName, null);
                    updatedModel.add(clipperVariatedGraphModel);
                }
            }

            updatedModel.addAll(availableDates.values().stream().collect(Collectors.toList()));
            updatedModel.sort(Comparator.comparing(ClipperVariatedGraphModel::getDateKey));
            result.put(brandName,updatedModel);
        }

        for (Map.Entry<String,List<ClipperVariatedGraphModel>> entry : result.entrySet()) {
            ClipperGroupByTypeModel model = new ClipperGroupByTypeModel(entry.getKey(), entry.getValue());
            clipperGroupByTypeModel.add(model);
        }

        clipperVariatedGraphAggregatedModel.setGraphData(clipperGroupByTypeModel);
        return clipperVariatedGraphAggregatedModel;
    }

    @Override
    public String createAutomatedCasesClipperExport(ClipperEditAutomatedCaseModel filter) {

        final ObjectMapper objectMapper = new ObjectMapper();

        String resultUrl;

        try {
            final String json = objectMapper.writeValueAsString(filter);
            final ByteBuffer result = invokingLambda(json);
            final CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
            resultUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8).replace("\"", StringUtils.EMPTY);
        } catch (JsonProcessingException | InterruptedException | ExecutionException e) {
            LOGGER.error(e.getMessage(), e);
            throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
                    FlywheelErrorMessages.TECHNICAL_EXCEPTION);
        }

        return resultUrl;
    }

    @Override
    public String importClipperAutomatedCases(InputStream inputStream, Long businessUnitId, Long userId) {
        File csvFile = null;
        String csvFileUrl = StringUtils.EMPTY;
        String resultFileUrl = StringUtils.EMPTY;
        String csvFileName = "clipper_automated_cases_" + new Date().getTime() + ".csv";

        csvFileName = String.format("%d_%d_%s", businessUnitId, userId, csvFileName);

        try {
            csvFile = new File(csvFileName);
            IOUtility.copyStreamToFile(inputStream, csvFile);

            String datePathKey = String.format("%d/%d/%d", LocalDate.now().getYear(),
                    LocalDate.now().getMonth().getValue(), LocalDate.now().getDayOfMonth());

            String folderStructure = String.format("/clipper-automated-cases/qa/import/%s", datePathKey);

            csvFileUrl = invokingLambda(csvFile, csvFileName, folderStructure);

            String requestPayload = String.format(
                    "{ \"userId\": %d, \"businessUnitId\": %d, \"fileName\": \"%s\", \"datePathKey\" : \"%s\" }",
                    userId, businessUnitId, csvFileName, datePathKey);
            try {
                resultFileUrl = invokingImportLambda(requestPayload);

            } catch (InterruptedException | ExecutionException e) {
                LOGGER.error(e.getMessage());
                throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
                        FlywheelErrorMessages.TECHNICAL_EXCEPTION);
            }
        } catch (IOException e) {
            LOGGER.error(e.getMessage());
        } finally {
            if (csvFile != null && csvFile.exists()) {
                csvFile.delete();
            }
        }
        return resultFileUrl;
    }

    public String invokingLambda(File csvFile, String csvFileName, String folderStructure) {
        return 	uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderStructure);
    }

    public ByteBuffer invokingLambda(String json) {
        return	invokeLambda(clipperAutomatedCasesExportLambda, json);
    }

    public String invokingImportLambda(String requestPayload) throws ExecutionException, InterruptedException {
        ByteBuffer result = invokeLambda(clipperAutomatedCasesImportLambda, requestPayload);
        CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
        return byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
    }

    @Override
    public PaginationList<ClipperCaseLogModel> getCaseLogData(ClipperFilter filter) {
        List<ClipperCaseLogModel> clipperCaseLogModelList = clipperRepository.getCaseLogData(filter);
        List<ClipperCaseLogModel> paginatedResult = clipperCaseLogModelList == null ? new ArrayList<>() : paginateResults(clipperCaseLogModelList,
                filter.getPagingAttributes().getPage(),
                filter.getPagingAttributes().getPageSize(),
                filter.getPagingAttributes().getOrderAttribute(),
                filter.getPagingAttributes().getOrderAscending());

        return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(),
                filter.getPagingAttributes().getPageSize(), clipperCaseLogModelList == null ? 0 : (long) clipperCaseLogModelList.size(),
                filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending(),
                paginatedResult);
    }


    private List<ClipperCaseLogModel> paginateResults(List<ClipperCaseLogModel> caseLogModels, Integer page, Integer pageSize, String orderAttribute, Boolean orderAscending) {

        if(!orderAttribute.isEmpty()) {
            switch (orderAttribute) {
                case "asin":
                    if (!orderAscending) {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getAsin, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getAsin, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "asinTitle":
                    if (!orderAscending) {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getAsinTitle, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getAsinTitle, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "createdOn":
                    if (!orderAscending) {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getCreatedOn, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getCreatedOn, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "caseType":
                    if (!orderAscending) {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getCaseType, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getCaseType, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "submittedOn":
                    if (!orderAscending) {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getSubmittedOn, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getSubmittedOn, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "rbsCaseNumber":
                    if (!orderAscending) {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getRbsCaseNumber, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getRbsCaseNumber, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

                case "caseStatus":
                    if (!orderAscending) {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getCaseStatus, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
                    } else {
                        Collections.sort(caseLogModels, comparing(ClipperCaseLogModel::getCaseStatus, Comparator.nullsFirst(Comparator.naturalOrder())));
                    }
                    break;

            }
        }
        int from = page == 1 ? 0 : (page - 1) * pageSize;
        int to = caseLogModels.size() < pageSize ? caseLogModels.size() : page == 1 ? pageSize : Math.min(page * pageSize, caseLogModels.size());

        return caseLogModels.subList(from , to);
    }

    @Override
    public String generateExportByFilter(ClipperFilter filter) {

        ObjectMapper objectMapper = new ObjectMapper();
        String filterJson = "";
        try {
            filterJson = objectMapper.writeValueAsString(filter);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        ByteBuffer result = invokeLambda(exportLambda, filterJson);

        CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
        String fileUrl;
        try {
            fileUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8);
        } catch (InterruptedException | ExecutionException e) {
            LOGGER.error(e.getMessage(), e);
            throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
                    FlywheelErrorMessages.TECHNICAL_EXCEPTION);
        }
        return fileUrl.replace("\"", "");
    }
}
