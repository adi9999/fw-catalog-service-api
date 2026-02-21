package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.casecreator.*;
import com.flywheel.catalog.api.model.casegroup.AutomatedCaseModel;
import com.flywheel.catalog.api.repository.AsinRepository;
import com.flywheel.catalog.api.repository.AutomatedCaseRepository;
import com.flywheel.catalog.api.repository.CaseTypeRepository;
import com.flywheel.catalog.api.service.AutomatedCaseService;
import com.flywheel.catalog.api.service.WorkFlowLabsService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.encryption.AES256;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.exception.business.AutomatedCaseException;
import com.flywheel.commons.filter.AutomatedCaseFilter;
import com.flywheel.commons.io.IOUtility;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.AbstractServiceImpl;
import com.flywheel.commons.util.FlywheelAWSUtils;
import com.flywheel.commons.util.FlywheelUtils;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.QuoteMode;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicInteger;

import static com.flywheel.commons.util.FlywheelAWSUtils.*;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

/**
 * @author nauzeb.akhtar
 */

@Service
public class AutomatedCaseServiceImpl extends AbstractServiceImpl<AutomatedCaseModel> implements AutomatedCaseService {

    private final String CSV_FILE = "automated_cases";

    private final String VARIATION_FILE = "variation";

    private final static Logger LOGGER = LoggerFactory.getLogger(AutomatedCaseServiceImpl.class);

    @Autowired
    private AutomatedCaseRepository repository;

    @Autowired
    private AsinRepository asinRepository;

    @Autowired
    private CaseTypeRepository caseTypeRepository;

    @Autowired
    private WorkFlowLabsService workFlowLabsService;

    @Autowired
    @Qualifier("MySqlTransactionHandler")
    private TransactionHandler transactionHandler;

    @Autowired
    @Qualifier("redisCacheManager")
    private CacheManager cacheManager;

    @Value("${aws.s3.endpointUrl}")
    private String endpointUrl;

    @Value("${aws.s3.bucket.csvFiles}")
    private String bucketName;

    @Value("${lambda.import.automated.cases}")
    private String automatedCasesLambda;

    @Value("${key.work-flow-labs.secret}")
    private String workFlowLabsKey;

    @Value("${key.work-flow-labs.salt}")
    private String workFlowLabsSalt;

    @Override
    public AbstractRepository<AutomatedCaseModel> getRepository() {
        return repository;
    }

    //TODO: get rid of Lambda
    @Override
    @Transactional(transactionManager = "mySqlPrimaryTransactionManager")
    public AutomatedCaseModel create(InputStream inputStream, String fileName, Long asinId, Long caseTypeId, Integer cadence, Long userId) {

        CaseTypeModel caseTypeModel;
        AsinModel asinModel;
        AutomatedCaseModel caseModel = repository.getAutomatedCaseModel(asinId, caseTypeId);
        if (caseModel != null) {
            throw new AutomatedCaseException(String.format(FlywheelErrorMessages.ALREADY_EXIST, "Automated Case"));
        }
        asinModel = asinRepository.findById(asinId);
        caseTypeModel = caseTypeRepository.findById(caseTypeId);

        if (asinModel == null || caseTypeModel == null) {
            throw new AutomatedCaseException(String.format(FlywheelErrorMessages.DOES_NOT_EXIST, asinModel == null ? "asinId" : "caseTypeId"));
        }

        if (caseTypeModel.getType().toLowerCase().contains("case size correction") || caseTypeModel.getType().toLowerCase().contains("vendor product identifier correction")) {
            AutomatedCaseModel AutomatedCases = repository.getAutomatedCasesByAsinAndCaseType(asinId, caseTypeModel.getType().toLowerCase().split("-")[1]);

            if (AutomatedCases != null) {
                throw new AutomatedCaseException(String.format(FlywheelErrorMessages.ALREADY_EXIST, "This ASIN with case type " + AutomatedCases.getCaseType().getType()));
            }
        }

        String fileUrl = StringUtils.EMPTY;
        if (inputStream != null) {
            File file = null;
            fileName = new Date().getTime() + "_" + fileName;
            String datePathKey = String.format("%d/%d/%d", LocalDate.now().getYear(),
                    LocalDate.now().getMonth().getValue(), LocalDate.now().getDayOfMonth());

            String folderStructure = String.format("/casecreator/%s", datePathKey);
            try {

                byte[] buffer = new byte[inputStream.available()];

                inputStream.read(buffer);

                file = new File(fileName);
                FileOutputStream fos = new FileOutputStream(file);
                fos.write(buffer);
                fos.close();

                fileUrl = invokingLambda(file, fileName, folderStructure);

            } catch (IOException e) {
                print(e);
            } finally {
                if (file != null && file.exists()) {
                    file.delete();
                }
            }
        }

        AutomatedCaseModel automatedCaseModel = new AutomatedCaseModel();
        automatedCaseModel.setAsin(asinModel);
        automatedCaseModel.setCaseType(caseTypeModel);
        automatedCaseModel.setCadence(cadence);
        automatedCaseModel.setResolvedCaseCount(0);
        automatedCaseModel.setSubmittedCaseCount(0);
        automatedCaseModel.setCreatedBy(userId);
        automatedCaseModel.setDeleted(false);
        automatedCaseModel.setAttachment(fileUrl);
        automatedCaseModel.setGenerateAttachment(false);
        //AbstractServiceImpl manages Transaction scope automatically
        return superCreate(automatedCaseModel);
    }

    @Override
    @Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED)
    public PaginationList<AutomatedCaseDataModel> getAutomatedCases(AutomatedCaseFilter filter) {
        Pair<Long, List<AutomatedCaseDataModel>> countAndRecords = repository
                .getAutomatedCaseDataModelByBU(filter);
        return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(), filter.getPagingAttributes().getPageSize(), countAndRecords.getLeft(),
                filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending(), countAndRecords.getRight());
    }

    @Override
    @Transactional(transactionManager = "mySqlPrimaryTransactionManager")
    public boolean deleteById(Long id, Long userId) {
        AutomatedCaseModel model = repository.findById(id);
        if (model != null) {
            if (!model.getDeleted()) {
                model.setActive(false);
                model.setDeleted(true);
                model.setModifiedBy(userId);
                model.setModifiedOn(new Timestamp(System.currentTimeMillis()));
                repository.update(model);
            }
            return true;
        }
        return false;
    }

    @Override
    public List<CaseFrequencyModel> getCaseFrequency() {
        return repository.getCaseFrequency();
    }

    @Override
    public List<CaseNotificationTypeModel> getCaseNotificationTypes() {
        return repository.getCaseNotificationTypes();
    }

    @Override
    @Transactional(transactionManager = "mySqlPrimaryTransactionManager")
    public AutomatedCaseModel markToggle(Long detailId, Boolean disableAutomation, Long userId) {

        if (detailId != null && disableAutomation != null) {

            AutomatedCaseModel detailModel = repository.findById(detailId);
            detailModel.setActive(!disableAutomation);
            detailModel.setModifiedBy(userId);
            detailModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));
            return repository.update(detailModel);
        }

        return null;
    }

    @Override
    @Transactional(transactionManager = "mySqlPrimaryTransactionManager")
    public AutomatedCaseModel changeFrequency(Long detailId, Integer frequencyId, Long userId) {

        if (detailId != null && frequencyId != null) {

            AutomatedCaseModel detailModel = repository.findById(detailId);
            detailModel.setCadence(frequencyId);
            detailModel.setModifiedBy(userId);
            detailModel.setModifiedOn(new Timestamp(System.currentTimeMillis()));
            return repository.update(detailModel);
        }

        return null;
    }

    //TODO: get rid of Lambda
    @Override
    public String exportAutomatedCase(Long businessUnitId) {

        List<AutomatedCaseExportModel> resultSet = repository.exportAutomatedCase(businessUnitId);

        List<String> columnHeaders = new ArrayList<>();
        columnHeaders.add("Business Unit");
        columnHeaders.add("Vendor Central Account");
        columnHeaders.add("Case Type");
        columnHeaders.add("Subject Line");
        columnHeaders.add("Case Frequency");
        columnHeaders.add("Last Submitted");
        columnHeaders.add("ASIN");
        columnHeaders.add("Case Language");
        columnHeaders.add("Correct Value");
        columnHeaders.add("Value Currently Showing");

        List<String> rows = new ArrayList<>();
        resultSet.forEach(item -> {

            int colIndex = 0;
            List<String> record = new ArrayList<>(columnHeaders.size());

            record.add(colIndex++, item.getBusinessUnit().trim().isEmpty() ? " " : item.getBusinessUnit());
            record.add(colIndex++, item.getClientAccount().trim().isEmpty() ? " " : item.getClientAccount());
            record.add(colIndex++, item.getCaseType().trim().isEmpty() ? " " : item.getCaseType());
            record.add(colIndex++, item.getSubjectLine().trim().isEmpty() ? " " : item.getSubjectLine());
            record.add(colIndex++, item.getCaseFrequency().trim().isEmpty() ? " " : item.getCaseFrequency());
            if (!item.getLastSubmitted().trim().isEmpty()) {
                try {
                    Date parsedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(item.getLastSubmitted());
                    record.add(colIndex++, new SimpleDateFormat("M/d/yyyy").format(new Date(parsedDate.getTime())));
                } catch (ParseException e) {
                    print(e);
                }
            } else {
                record.add(colIndex++, item.getLastSubmitted().trim().isEmpty() ? " " : " ");
            }
            record.add(colIndex++, item.getAsin().trim().isEmpty() ? " " : item.getAsin());
            record.add(colIndex++, item.getCaseLanguage().trim().isEmpty() ? " " : item.getCaseLanguage());
            record.add(colIndex++, item.getCorrectValue().trim().isEmpty() ? " " : item.getCorrectValue());
            record.add(colIndex++, item.getValueCurrentlyShowing().trim().isEmpty() ? " " : item.getValueCurrentlyShowing());

            rows.add(StringUtils.join(record, "!@#$%"));
        });

        File csvFile = null;
        String fileUrl = StringUtils.EMPTY;
        String csvFileName = CSV_FILE + "_" + new Date().getTime() + ".csv";

        try {
            BufferedWriter writer = Files.newBufferedWriter(Paths.get(csvFileName));

            CSVPrinter csvPrinter = new CSVPrinter(writer,
                    CSVFormat.DEFAULT.withHeader(columnHeaders.stream().toArray(String[]::new)).withEscape('"')
                            .withQuoteMode(QuoteMode.ALL));

            rows.forEach(row -> {
                try {
                    csvPrinter.printRecord(Arrays.asList(StringUtils.splitByWholeSeparator(row, "!@#$%")));
                } catch (IOException e) {
                    print(e);
                }
            });

            csvPrinter.flush();
            csvPrinter.close();

            csvFile = new File(csvFileName);
            fileUrl = invokingLambda(csvFile, csvFileName);
        } catch (IOException e) {
            print(e);
        } finally {
            if (csvFile != null && csvFile.exists()) {
                csvFile.delete();
            }
        }
        return fileUrl;
    }

    //TODO: get rid of Lambda
    @Override
    public String importAutomatedCases(InputStream inputStream, Long businessUnitId, Long userId) {
        File csvFile = null;
        String csvFileUrl = StringUtils.EMPTY;
        String resultFileUrl = StringUtils.EMPTY;
        String csvFileName = CSV_FILE + "_" + new Date().getTime() + ".csv";

        csvFileName = String.format("%d_%d_%s", businessUnitId, userId, csvFileName);

        try {
            csvFile = new File(csvFileName);
            IOUtility.copyStreamToFile(inputStream, csvFile);

            String datePathKey = String.format("%d/%d/%d", LocalDate.now().getYear(),
                    LocalDate.now().getMonth().getValue(), LocalDate.now().getDayOfMonth());

            String folderStructure = String.format("/automated-cases/qa/import/%s", datePathKey);

            csvFileUrl = invokingLambda(csvFile, csvFileName, folderStructure);

            String requestPayload = String.format(
                    "{ \"userId\": %d, \"businessUnitId\": %d, \"type\": \"ASIN\", \"fileName\": \"%s\", \"datePathKey\" : \"%s\" }",
                    userId, businessUnitId, csvFileName, datePathKey);
            try {

                resultFileUrl = invokingLambda(requestPayload);

            } catch (InterruptedException | ExecutionException e) {
                print(e);
                throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
                        FlywheelErrorMessages.TECHNICAL_EXCEPTION);
            }
        } catch (IOException e) {
            print(e);
        } finally {
            if (csvFile != null && csvFile.exists()) {
                csvFile.delete();
            }
        }
        return resultFileUrl;
    }

    @Override
    public List<String> getInvalidClientAccounts(Long businessUnitId) {
        return repository.getInvalidClientAccounts(businessUnitId);
    }

    @Override
    public Credentials getAccountCredentials(Long organizationId) {
        //get client accountId`
        Long clientAccountId =
                repository.getClientAccountId(organizationId);

        //Use account ID to get credentials
        Credentials credentials = new Credentials();
        if (clientAccountId > 0) {
            credentials = repository.getAccountCredentials(clientAccountId);

        }

        return new Credentials(
                AES256.encrypt(credentials.getUserName(), workFlowLabsKey, workFlowLabsSalt),
                AES256.encrypt(credentials.getPassword(), workFlowLabsKey, workFlowLabsSalt),
                AES256.encrypt(credentials.getQrCode(), workFlowLabsKey, workFlowLabsSalt));
    }

    @Override
    public List<WflCase> getWflRbsCases() {
        return repository.getWflRbsCases();
    }

    @Override
    public Boolean updateWflCaseId(Long caseLanguageDetailId, String wflTicketId) {
        AtomicInteger result = new AtomicInteger();
        transactionHandler.runInTransaction(() -> {
           result.set(repository.updateTicketIdForCase(caseLanguageDetailId, wflTicketId));
        });

        Integer intValue = result.intValue();

        return !intValue.equals(0);
    }

    public String invokingLambda(String requestPayload) throws ExecutionException, InterruptedException {
        ByteBuffer result = invokeLambda(automatedCasesLambda, requestPayload);
        CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
        return byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
    }

    public String invokingLambda(File csvFile, String csvFileName) {
        return FlywheelAWSUtils.uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, "/automatedCases");
    }

    public String invokingLambda(File csvFile, String csvFileName, String folderStructure) {
        return uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderStructure);
    }

    public AutomatedCaseModel superCreate(AutomatedCaseModel automatedCaseModel) {
        return create(automatedCaseModel);
    }

    //Update cron expression to run every minute locally for testing
    @Scheduled(cron = "${schedule.config.rbsCases.cron.expression}")
    @SchedulerLock(name = "TaskScheduler_caseAutomation", lockAtLeastFor = "PT5M", lockAtMostFor = "PT30M")
    void wflCaseSubmissionSchedule() throws IOException, InterruptedException {

        List<WflCase> pendingCases = repository.getWflRbsCases();

        LOGGER.info("WFL cases to process: {}", pendingCases.size());

        if (pendingCases != null && !pendingCases.isEmpty()) {

            for (WflCase pendingCase : pendingCases) {
                try {
                    boolean exceptionOccurred = false;

                    LOGGER.info("Processing WFL case with caseLanguageDetailId: {}", pendingCase.getCaseLanguageDetailId());

                    String workflow = "ManageContent";
                    //changing workflow based on case types
                    if (pendingCase.getCaseType().equalsIgnoreCase("automatic submission - variation violation")
                            || pendingCase.getCaseType().equalsIgnoreCase("automatic submission - 3P violation")) {
                        workflow = "ManageVariation";
                    }

                    //checking file before submitting an actual case
                    String s3Path = StringUtils.EMPTY;
                    if (pendingCase.getCaseType().equalsIgnoreCase("automatic submission - variation violation")) {
                        s3Path = repository.getCaseAttachmentS3Path(pendingCase.getCaseLanguageDetailId());
                        if (StringUtils.isEmpty(s3Path)) {
                            LOGGER.info("Skipping the case for now because the variation violation attachment has not been created yet");
                            continue;
                        }
                    }

                    String ticketId = workFlowLabsService.createTicket(
                            pendingCase.getClientAccountOrganizationID(),
                            pendingCase.getSubject(),
                            pendingCase.getLanguage(),
                            workflow);

                    //need to send variation attachment for variation violation cases
                    if (pendingCase.getCaseType().equalsIgnoreCase("automatic submission - variation violation") && StringUtils.isNotEmpty(s3Path)) {
                        // we need this info to send an attachemnt for variation violation cases
                        WflGetTicketModel ticketDetails = workFlowLabsService.getTicket(ticketId);
                        String discussionId = ticketDetails.getDiscussions().get(0).getId();

                        if (StringUtils.isNotEmpty(s3Path)) {
                            String bucket = s3Path.split("/")[3];
                            String prefix = s3Path.split(bucket, 2)[1].replaceAll("^/", "");
                            //downloading the file from s3
                            try(InputStream inputStream = FlywheelAWSUtils.downloadFile(bucket, prefix)) {
                                File xlsxFile = null;
                                String xlsxFileName = VARIATION_FILE + "_" + new Date().getTime() + ".xlsx";

                                xlsxFileName = String.format("%s_%s_%s", pendingCase.getClientAccountName(), pendingCase.getAsins(), xlsxFileName);
                                // replace most non-alphanumeric characters to make sure filename is valid
                                xlsxFileName = xlsxFileName.replaceAll("[^\\w.-]", "_");

                                try {
                                    xlsxFile = new File(xlsxFileName);
                                    IOUtility.copyStreamToFile(inputStream, xlsxFile);
                                    Path path = Path.of(xlsxFile.getPath());

                                    String attachmentApiResponse = workFlowLabsService.createAttachment(discussionId, path);

                                } catch (IOException e) {
                                    LOGGER.error(e.getMessage(), e);
                                    exceptionOccurred = true;
                                } finally {
                                    if (xlsxFile != null && xlsxFile.exists()) {
                                        xlsxFile.delete();
                                    }
                                }
                            }
                        }
                    }

                    final String caseStatus = exceptionOccurred ? "WFL_ERROR" : "Submitted for WFL";
                    transactionHandler.runInTransaction(() -> {
                        repository.updateTicketIdForCase(pendingCase.getCaseLanguageDetailId(), ticketId);
                        repository.updateCaseStatus(caseStatus, pendingCase.getCaseLanguageDetailId(), pendingCase.getAsinId());
                        repository.updateSubmittedCountAndTime(pendingCase.getAsinId(), pendingCase.getCaseTypeId());
                    });

                } catch (Exception exception) {
                    LOGGER.error(exception.getMessage(), exception);
                    transactionHandler.runInTransaction(() -> {
                        repository.updateCaseStatus("WFL_ERROR", pendingCase.getCaseLanguageDetailId(), pendingCase.getAsinId());
                    });
                }
            }

        }
    }
}
