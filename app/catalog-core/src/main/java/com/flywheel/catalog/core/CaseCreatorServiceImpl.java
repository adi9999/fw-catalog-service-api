package com.flywheel.catalog.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.casecreator.*;
import com.flywheel.catalog.api.repository.*;
import com.flywheel.catalog.api.service.CaseCreatorService;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.AbstractServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelAWSUtils.uploadFileToS3Bucket;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

/**
 * @author z.shahid
 */

@Service
public class CaseCreatorServiceImpl extends AbstractServiceImpl<CaseCreatorModel> implements CaseCreatorService {

    @Value("${aws.s3.endpointUrl}")
    private String endpointUrl;

    @Value("${aws.s3.bucket.csvFiles}")
    private String bucketName;

    @Value("${lambda.export.automated.cases}")
    private String automatedCasesExportLambda;

    @Autowired
    private CaseGroupRepository caseGroupRepository;

    @Autowired
    private CaseTypeRepository caseTypeRepository;

    @Autowired
    private AsinRepository asinRepository;

    @Autowired
    private CaseLanguageDetailRepository caseLanguageDetailRepository;

    @Autowired
    private CaseLanguageDetailAsinRepository caseLanguageDetailAsinRepository;

    @Autowired
    private CaseTypeInputFieldRepository caseTypeInputFieldRepository;

    @Autowired
    private CaseTypeInputFieldValueRepository caseTypeInputFieldValueRepository;

    @Override
    public AbstractRepository<CaseCreatorModel> getRepository() {

        return null;
    }

    @Override
    /*
     * Forced to use Transactional annotation here due to underlying dependency on Hibernate.
     * Hibernate requires a single session to be preserved to be able to lazy load the relevant entities later.
     * Using Transactional annotation only to ensure that the session is preserved for any lazy loading later.
     * Consider refactoring by either using native queries in favor of Hibernate/JPA or use explicit DTO Projection
     * in JPA query to avoid having to use a Transactional annotation redundantly here.
     * As an Example DTO Projection, please check BudgetRepositoryImpl#getMaxFlightEndByBudgetarySegment method.
     * */
    @Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED, readOnly = true)
    public List<CaseCreatorModel> getAllCaseCreatorData() {

        List<CaseCreatorModel> caseCreatorModels = new ArrayList<CaseCreatorModel>();
        List<CaseGroupModel> groupList = caseGroupRepository.findAll();

        for (CaseGroupModel group : groupList) {

            for (CaseTypeModel type : group.getCaseTypes()) {

                CaseCreatorModel caseCreatorModel = new CaseCreatorModel();

                caseCreatorModel.setCaseGroupId(group.getId());
                caseCreatorModel.setCaseGroup(group.getGroup());
                caseCreatorModel.setCaseTypeId(type.getId());
                caseCreatorModel.setCaseType(type.getType());
                caseCreatorModel.setContactUsLocation(type.getLocation());
                caseCreatorModel.setContactUsLanguage(type.getLanguage());
                caseCreatorModel.setSingleProductOnly(type.getSingleProductOnly());
                caseCreatorModel.setInputFieldCount(type.getCaseTypeInputFields().size());
                caseCreatorModel.setInputFieldList(type.getCaseTypeInputFields());
                caseCreatorModels.add(caseCreatorModel);
            }
        }
        return caseCreatorModels;
    }

    @Override
    /*
     * Forced to use Transactional annotation here due to underlying dependency on Hibernate.
     * Hibernate requires a single session to be preserved to be able to lazy load the relevant entities later.
     * Using Transactional annotation only to ensure that the session is preserved for any lazy loading later.
     * Consider refactoring by either using native queries in favor of Hibernate/JPA or use explicit DTO Projection
     * in JPA query to avoid having to use a Transactional annotation redundantly here.
     * As an Example DTO Projection, please check BudgetRepositoryImpl#getMaxFlightEndByBudgetarySegment method.
     * */
    @Deprecated
    @Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED, readOnly = true)
    public List<CaseCreatorModel> getAllCaseCreatorDataByRegion(Long businessUnitId) {


        List<CaseCreatorModel> caseCreatorModels = new ArrayList<CaseCreatorModel>();
        String region = caseGroupRepository.getRegionByBusinessUnit(businessUnitId);

        if(region != null) {
            List<CaseGroupModel> groupList = caseGroupRepository.findAllByRegion(region);
            for (CaseGroupModel group : groupList) {
                List<CaseTypeModel> listCaseTypesByRegion = group.getCaseTypes().stream().filter(caseType -> caseType.getCaseTypeLocations().stream().anyMatch(caseTyeLocation -> caseTyeLocation.getRegion().equalsIgnoreCase(region))).collect(Collectors.toList());
                for (CaseTypeModel type : listCaseTypesByRegion) {

                    CaseCreatorModel caseCreatorModel = new CaseCreatorModel();
                    caseCreatorModel.setCaseGroupId(group.getId());
                    caseCreatorModel.setCaseGroup(group.getGroup());
                    caseCreatorModel.setCaseTypeId(type.getId());
                    caseCreatorModel.setCaseType(type.getType());
                    caseCreatorModel.setContactUsLocation(type.getCaseTypeLocations().stream().filter(caseTypeLocation -> caseTypeLocation.getRegion().equalsIgnoreCase(region)).map(ob -> ob.getLocation()).findFirst().orElse(null));
                    caseCreatorModel.setContactUsLanguage(type.getLanguage());
                    caseCreatorModel.setSingleProductOnly(type.getSingleProductOnly());
                    caseCreatorModel.setInputFieldCount(type.getCaseTypeInputFields().size());
                    caseCreatorModel.setInputFieldList(type.getCaseTypeInputFields());
                    caseCreatorModels.add(caseCreatorModel);
                }
            }
        }
        return caseCreatorModels;
    }

    @Deprecated
    @Override
    //TODO: needs re-write - likely to cause locking
    @Transactional(transactionManager = "mySqlPrimaryTransactionManager")
    public void saveCaseCreatorData(InputStream inputStream, String fileName, CaseCreatorRequestModel requestModel, Long userId) {

        String fileUrl = StringUtils.EMPTY;

        if(inputStream != null)
        {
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

                fileUrl = uploadFile(file, fileName, folderStructure);

            } catch (IOException e) {
                print(e);
            } finally {
                if (file != null && file.exists()) {
                    file.delete();
                }
            }

        }

        importCase(requestModel, userId, fileUrl);

    }

    @Deprecated
    public void importCase(CaseCreatorRequestModel requestModel, Long userId, String fileUrl){
        Calendar calendar = Calendar.getInstance();
        DateFormat dateFormat = new SimpleDateFormat("MM-dd-yyyy");
        CaseTypeModel caseTypeModel = caseTypeRepository.findById(requestModel.getCaseTypeId());

        AsinModel asinModel = new AsinModel();
        if (requestModel.getAsinIdList() != null && requestModel.getAsinIdList().size() > 0) {
            asinModel = asinRepository.findById(requestModel.getAsinIdList().get(0));
        }

        String caseSubject;
        String asin = asinModel.getAsin() != null ? asinModel.getAsin() +  " - "  : "";

        if (caseTypeModel.getType().contains("Automatic Submission")) {
            String caseType = caseTypeModel.getType().replace("Automatic Submission","");
            caseSubject = "Amazon" + caseType + " - " + asin + dateFormat.format(calendar.getTime());
        } else {
            caseSubject = requestModel.getBusinessUnitId() + "-" + caseTypeModel.getType() + "-" + UUID.randomUUID().toString() + "-" + new Timestamp(System.currentTimeMillis()).getTime();
        }

        List<CaseLanguageDetailAsinModel> caseLanguageDetailAsinModelList = new ArrayList<>();

        for (Long asinId : requestModel.getAsinIdList() != null && requestModel.getAsinIdList().size() > 0 ? requestModel.getAsinIdList() : Arrays.asList(-1L)) {

            CaseLanguageDetailAsinModel caseLanguageDetailAsinModel = new CaseLanguageDetailAsinModel();
            if(asinId > 0)
                caseLanguageDetailAsinModel.setAsinId(asinId);
            caseLanguageDetailAsinModel.setStatus("Pending");
            caseLanguageDetailAsinModel.setCreatedBy(userId);

            caseLanguageDetailAsinModelList.add(caseLanguageDetailAsinModel);
        }

        List<CaseTypeInputFieldValueModel> caseTypeInputFieldValueModelList = new ArrayList<>();

        for (CaseTypeInputFieldModel model : requestModel.getInputFieldList()) {

            CaseTypeInputFieldValueModel caseTypeInputFieldValueModel = new CaseTypeInputFieldValueModel();
            caseTypeInputFieldValueModel.setCaseTypeInputField(caseTypeInputFieldRepository.findById(model.getId()));
            if(model.getLabel().equals("Attachment"))
                caseTypeInputFieldValueModel.setValue(fileUrl);
            else
                caseTypeInputFieldValueModel.setValue(model.getValue());
            caseTypeInputFieldValueModel.setCreatedBy(userId);

            caseTypeInputFieldValueModelList.add(caseTypeInputFieldValueModel);
        }

        final AtomicReference<CaseLanguageDetailModel> caseLanguageDetailModel = new AtomicReference<>(new CaseLanguageDetailModel());
        caseLanguageDetailModel.get().setBusinessUnitId(requestModel.getBusinessUnitId());
        caseLanguageDetailModel.get().setClientAccountId(requestModel.getClientAccountId());
        caseLanguageDetailModel.get().setCaseType(caseTypeModel);
        caseLanguageDetailModel.get().setLanguage(requestModel.getCaseLanguage());
        caseLanguageDetailModel.get().setSubject(caseSubject);
        caseLanguageDetailModel.get().setCreatedBy(userId);
        caseLanguageDetailModel.set(caseLanguageDetailRepository.create(caseLanguageDetailModel.get()));

        caseLanguageDetailAsinModelList.forEach(m -> m.setCaseLanguageDetail(caseLanguageDetailModel.get()));
        caseTypeInputFieldValueModelList.forEach(m -> m.setCaseLanguageDetail(caseLanguageDetailModel.get()));

        caseLanguageDetailAsinRepository.bulkCreate(caseLanguageDetailAsinModelList, caseLanguageDetailAsinModelList.size());
        caseTypeInputFieldValueRepository.bulkCreate(caseTypeInputFieldValueModelList, caseTypeInputFieldValueModelList.size());
    }

    @Deprecated
    @Override
    public String createAutomatedCasesExport(Long businessUnitId) {

        final ObjectMapper objectMapper = new ObjectMapper();

        String resultUrl;

        try {
            final String json = objectMapper.writeValueAsString(businessUnitId);
            final ByteBuffer result = invokingLambda(json);
            final CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
            resultUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8).replace("\"", StringUtils.EMPTY);
        } catch (JsonProcessingException | InterruptedException | ExecutionException e) {
            print(e);
            throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
                    FlywheelErrorMessages.TECHNICAL_EXCEPTION);
        }

        return resultUrl;
    }

    @Deprecated
    public ByteBuffer invokingLambda(String json) {
        return	invokeLambda(automatedCasesExportLambda, json);
    }

    @Deprecated
    public String uploadFile(File file, String fileName, String folderStructure){
        return uploadFileToS3Bucket(file, fileName, endpointUrl, bucketName, folderStructure);
    }
}
