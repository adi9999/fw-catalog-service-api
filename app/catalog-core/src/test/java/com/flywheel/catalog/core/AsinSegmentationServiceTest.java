package com.flywheel.catalog.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.client.BusinessUnitModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationTypeValuesModel;
import com.flywheel.catalog.api.model.segmentation.asin.*;
import com.flywheel.catalog.api.model.segmentation.competitiveasin.CompetitiveAsinSegmentationDetailModel;
import com.flywheel.catalog.api.repository.*;
import com.flywheel.catalog.api.service.AsinSegmentationDetailService;
import com.flywheel.catalog.api.service.AsinSegmentationTypeService;
import com.flywheel.catalog.api.service.AsinSegmentationValueService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.MySqlTransactionHandlerImpl;
import org.apache.commons.lang3.tuple.Pair;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.File;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ContextConfiguration(classes = AsinSegmentationServiceTest.Context.class)
public class AsinSegmentationServiceTest extends AbstractTestNGSpringContextTests {

    @Autowired
    AsinSegmentationDetailService asinSegmentationDetailService;

    @Autowired
    AsinSegmentationTypeService asinSegmentationTypeService;

    @Autowired
    AsinSegmentationValueService asinSegmentationValueService;

    @Autowired
    AsinSegmentationTypeRepository asinSegmentationTypeRepository;

    @Autowired
    AsinSegmentationValueRepository asinSegmentationValueRepository;

    public static class Context {

        @Bean
        @Qualifier("MySqlTransactionHandler")
        public TransactionHandler transactionHandler() {
            return new MySqlTransactionHandlerImpl();
        }

        @Bean
        public AsinSegmentationDetailService asinSegmentationDetailService() {

            AsinSegmentationDetailServiceImpl asinSegmentationDetailService = new AsinSegmentationDetailServiceImpl();
            AsinSegmentationDetailServiceImpl asinSegmentationDetailServiceImpl = Mockito.spy(asinSegmentationDetailService);

            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/asin-segmentation/export/2021/3/3/ASIN_SEGMENTATION_EXPORT_39_20210303_1614770116581.csv").when(asinSegmentationDetailServiceImpl).uploadToS3Bucket(any(File.class), anyString(), anyString(), anyString(), anyString());

            return asinSegmentationDetailServiceImpl;
        }

        @Bean
        public AsinSegmentationValueService asinSegmentationValueService() {

            AsinSegmentationValueServiceImpl asinSegmentationValueService = new AsinSegmentationValueServiceImpl();
            AsinSegmentationValueServiceImpl asinSegmentationValueServiceImpl = Mockito.spy(asinSegmentationValueService);

            Mockito.doReturn(asinSegmentationValueModelModelList().get(0)).when(asinSegmentationValueServiceImpl).callSuperForCreate(any(AsinSegmentationValueModel.class));
            Mockito.doReturn(asinSegmentationValueModelModelList().get(0)).when(asinSegmentationValueServiceImpl).callSuperForUpdate(any(AsinSegmentationValueModel.class));

            return asinSegmentationValueServiceImpl;
        }

        @Bean
        public AsinSegmentationTypeService asinSegmentationTypeService() {

            AsinSegmentationTypeServiceImpl asinSegmentationTypeService = new AsinSegmentationTypeServiceImpl();
            AsinSegmentationTypeServiceImpl asinSegmentationTypeServiceImpl = Mockito.spy(asinSegmentationTypeService);

            AsinSegmentationTypeModel asinSegmentationTypeModel = new AsinSegmentationTypeModel();
            asinSegmentationTypeModel.setSegmentationName("ABC");
            asinSegmentationTypeModel.setSegmentationLabel("ABC");
            asinSegmentationTypeModel.setId(4765L);

            Mockito.doReturn(asinSegmentationTypeModel).when(asinSegmentationTypeServiceImpl).callSuperCreate(any(AsinSegmentationTypeModel.class));
            Mockito.doReturn(asinSegmentationTypeModel).when(asinSegmentationTypeServiceImpl).callSuperUpdate(any(AsinSegmentationTypeModel.class));

            return asinSegmentationTypeServiceImpl;
        }

        @Bean
        private AsinSegmentationDetailRepository asinSegmentationDetailRepository() {

            AsinSegmentationDetailRepository asinSegmentationDetailRepository = Mockito.mock(AsinSegmentationDetailRepository.class);

            Pair<Long, List<AsinSegmentationModel>> asinSegmentationModelList = asinSegmentationModelList();
            Map<Long, List<AsinSegmentationDetailModel>> mappingList = asinSegmentationDetailModelList();
            List<AsinSegmentationTypeFragmentModel> asinSegmentationTypeFragmentModelList = asinSegmentationTypeFragmentModelList();
            List<AsinSegmentationDetailModel> asinSegmentationDetailModelList = asinSegmentationDetailModel();

            when(asinSegmentationDetailRepository.findAll(any(AsinSegmentationFilter.class), any(Boolean.class))).thenReturn(asinSegmentationModelList);
            when(asinSegmentationDetailRepository.getAsinSegmentationDetailMap(anyList(), anyLong(), anyBoolean())).thenReturn(mappingList);
            when(asinSegmentationDetailRepository.getUnsegmentedAsinStatusPerType(anyString())).thenReturn(asinSegmentationTypeFragmentModelList);
            when(asinSegmentationDetailRepository.getTypeToUnsegmentedFlagMap(anyLong())).thenReturn(asinSegmentationTypeFragmentModelList);
            when(asinSegmentationDetailRepository.getAsinSegmentationDetailByValueIds(anyList())).thenReturn(asinSegmentationDetailModelList);
            when(asinSegmentationDetailRepository.create(any(AsinSegmentationDetailModel.class))).thenReturn(asinSegmentationDetailModelList.get(0));

            return asinSegmentationDetailRepository;
        }

        @Bean
        private AsinSegmentationValueRepository asinSegmentationValueRepository() {

            AsinSegmentationValueRepository asinSegmentationValueRepository = Mockito.mock(AsinSegmentationValueRepository.class);

            List<AsinSegmentationValueModel> asinSegmentationValueModelList = asinSegmentationValueModelModelList();

            when(asinSegmentationValueRepository.getAllBySegmentationType(anyLong())).thenReturn(asinSegmentationValueModelList);

            when(asinSegmentationValueRepository.findAllBySegmentationTypeIdAndSegmentationValue(anyLong(), anyString())).thenReturn(asinSegmentationValueModelList);
            when(asinSegmentationValueRepository.findAllByBusinessUnitId(anyLong())).thenReturn(asinSegmentationValueModelList);
            when(asinSegmentationValueRepository.findAllByBusinessUnitIdGrouped(anyLong(), anyList())).thenReturn(asinSegmentationValueModelList);
            when(asinSegmentationValueRepository.retrieveSegmentationTypesAndValues(anyString())).thenReturn(asinSegmentationValueModelList);

            return asinSegmentationValueRepository;
        }

        @Bean
        private AsinSegmentationTypeRepository asinSegmentationTypeRepository() {

            AsinSegmentationTypeRepository asinSegmentationTypeRepository = Mockito.mock(AsinSegmentationTypeRepository.class);

            BusinessUnitModel businessUnitModel = new BusinessUnitModel();
            businessUnitModel.setName("Hersheys - US");
            businessUnitModel.setId(39L);

            AsinSegmentationTypeModel asinSegmentationTypeModel = new AsinSegmentationTypeModel();
            asinSegmentationTypeModel.setSegmentationLabel("Brand");
            asinSegmentationTypeModel.setSegmentationName("DEFAULT BRAND SEGMENT");
            asinSegmentationTypeModel.setId(1874L);
            asinSegmentationTypeModel.setActive(true);
            asinSegmentationTypeModel.setDeleted(false);
            asinSegmentationTypeModel.setBusinessUnit(businessUnitModel);

            List<AsinSegmentationTypeModel> list = new ArrayList<>();

            when(asinSegmentationTypeRepository.findById(anyLong())).thenReturn(asinSegmentationTypeModel);
            when(asinSegmentationTypeRepository.findAllByBusinessUnitIdAndLabel(anyLong(), anyString())).thenReturn(list);
            when(asinSegmentationTypeRepository.findAllByBusinessUnitId(anyLong())).thenReturn(list);

            return asinSegmentationTypeRepository;

        }

        @Bean
        private AsinRepository asinRepository() {

            AsinRepository asinRepository = Mockito.mock(AsinRepository.class);

            return asinRepository;
        }

        @Bean
        private BusinessUnitRepository businessUnitRepository() {

            BusinessUnitRepository businessUnitRepository = Mockito.mock(BusinessUnitRepository.class);

            BusinessUnitModel businessUnitModel = new BusinessUnitModel();
            businessUnitModel.setId(78L);
            businessUnitModel.setName("Smarty Pants - US");

            when(businessUnitRepository.findById(anyLong())).thenReturn(businessUnitModel);

            return businessUnitRepository;

        }

        @Bean
        private CompetitiveAsinSegmentationDetailRepository competitiveAsinSegmentationDetailRepository() {

            CompetitiveAsinSegmentationDetailRepository competitiveAsinSegmentationDetailRepository =
                    Mockito.mock(CompetitiveAsinSegmentationDetailRepository.class);

            List<CompetitiveAsinSegmentationDetailModel> competitiveAsinSegmentationDetailModels = getCompetitiveAsinSegmentationDetailModels();

            when(competitiveAsinSegmentationDetailRepository.getCompetitiveAsinSegmentationDetailByValueIds(anyList())).thenReturn(competitiveAsinSegmentationDetailModels);

            return competitiveAsinSegmentationDetailRepository;
        }

        private Pair<Long, List<AsinSegmentationModel>> asinSegmentationModelList() {

            List<AsinSegmentationModel> modelsList = new ArrayList<>();

            Object[] type = new Object[13];
            type[0] = BigInteger.valueOf(2126111);
            type[1] = "B07ZZQ5DNV";
            type[2] = "SmartyPants Inc";
            type[3] = "Daily Gummy Multivitamin Teen Girl";
            type[4] = "amazon.com";
            type[5] = "https://www.amazon.com/Daily-Gummy-Vitamin-Teen-Complete/dp/B0741FMYS1";

            modelsList.add(AsinSegmentationModel.build(type));

            return Pair.of(64L, modelsList);
        }

        private Map<Long, List<AsinSegmentationDetailModel>> asinSegmentationDetailModelList() {

            List<AsinSegmentationDetailModel> modelsList = new ArrayList<>();

            AsinSegmentationDetailModel model = new AsinSegmentationDetailModel(1361191L, 146331L);

            modelsList.add(model);

            return Map.of(212611L, modelsList);
        }

        private List<AsinSegmentationDetailModel> asinSegmentationDetailModel() {

            List<AsinSegmentationDetailModel> modelsList = new ArrayList<>();

            AsinModel asin = new AsinModel();
            asin.setAsin("B000IW68YC");
            asin.setAsinTitle("HERSHEY'S Milk Chocolate Mother's Day Candy Gift, 5 Pound, Giant Bar");
            asin.setUpc("034000363001");
            asin.setCost(0.0F);
            asin.setScrapable(true);
            asin.setActive(true);
            asin.setDeleted(false);
            asin.setId(124581L);
            asin.setCreatedOn(new Timestamp(System.currentTimeMillis()));

            BusinessUnitModel bu = new BusinessUnitModel();
            bu.setId(39L);
            bu.setName("Hersheys - US");

            AsinSegmentationTypeModel typeModel = new AsinSegmentationTypeModel();
            typeModel.setSegmentationName("DEFAULT OBSOLETE ASIN SEGMENT");
            typeModel.setSegmentationLabel("Exclude from Reporting");
            typeModel.setCreatedOn(new Timestamp(System.currentTimeMillis()));
            typeModel.setBusinessUnit(bu);
            typeModel.setShowFilter(true);
            typeModel.setDeleted(false);
            typeModel.setDeleteable(false);
            typeModel.setActive(true);
            typeModel.setId(3829L);

            AsinSegmentationValueModel segmentationValueModel = new AsinSegmentationValueModel();
            segmentationValueModel.setId(8652L);
            segmentationValueModel.setAsinSegmentation(typeModel);
            segmentationValueModel.setSegmentationValue("YES");
            segmentationValueModel.setActive(true);
            segmentationValueModel.setDeleted(false);
            segmentationValueModel.setCreatedOn(new Timestamp(System.currentTimeMillis()));

            AsinSegmentationDetailModel model = new AsinSegmentationDetailModel();
            model.setAsin(asin);
            model.setAsinSegmentationValue(segmentationValueModel);
            model.setCreatedOn(new Timestamp(System.currentTimeMillis()));
            model.setCreatedBy(3721L);
            model.setDeleted(false);
            model.setActive(true);

            modelsList.add(model);

            return modelsList;
        }

        private List<AsinSegmentationTypeFragmentModel> asinSegmentationTypeFragmentModelList() {

            List<AsinSegmentationTypeFragmentModel> modelsList = new ArrayList<>();

            AsinSegmentationTypeFragmentModel model = new AsinSegmentationTypeFragmentModel("Category", Boolean.FALSE);

            modelsList.add(model);

            return modelsList;
        }

        private List<AsinSegmentationValueModel> asinSegmentationValueModelModelList() {

            List<AsinSegmentationValueModel> modelsList = new ArrayList<>();

            BusinessUnitModel businessUnitModel = new BusinessUnitModel();
            businessUnitModel.setName("Hersheys - US");
            businessUnitModel.setId(39L);

            AsinSegmentationTypeModel typeModel = new AsinSegmentationTypeModel();
            typeModel.setSegmentationLabel("Brand");
            typeModel.setSegmentationName("DEFAULT BRAND SEGMENT");
            typeModel.setId(1874L);
            typeModel.setActive(true);
            typeModel.setDeleted(false);
            typeModel.setBusinessUnit(businessUnitModel);

            AsinSegmentationValueModel valueModel = new AsinSegmentationValueModel();
            valueModel.setAsinSegmentation(typeModel);
            valueModel.setId(20496L);
            valueModel.setSegmentationValue("testing");

            modelsList.add(valueModel);

            return modelsList;
        }

        public static List<AsinSegmentationTypeModel> getAsinSegmentationDetailModelList() {

            AsinSegmentationTypeModel asinSegmentationTypeModel = new AsinSegmentationTypeModel();
            asinSegmentationTypeModel.setSegmentationName("ABC");
            asinSegmentationTypeModel.setSegmentationLabel("ABC");
            asinSegmentationTypeModel.setId(4765L);
            asinSegmentationTypeModel.setActive(false);


            List<AsinSegmentationTypeModel> list = new ArrayList<>();
            list.add(asinSegmentationTypeModel);
            return list;
        }

        private List<CompetitiveAsinSegmentationDetailModel> getCompetitiveAsinSegmentationDetailModels() {

            CompetitiveAsinSegmentationDetailModel model = new CompetitiveAsinSegmentationDetailModel(1401155L, 4765L);
            List<CompetitiveAsinSegmentationDetailModel> list = new ArrayList<>();
            list.add(model);

            return list;
        }
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static final String JSON_INPUT =
            "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"releaseDate\"},\"businessUnitId\":78,\"clientCategory\":\"HYBRID\",\"initialLoad\":false,\"typeValueFilters\":[],\"obsoleteAsinTypeId\":3853,\"asinIds\":[]}";
    private static final String JSON_INPUT_EXPORT =
            "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":135,\"page\":1,\"orderAttribute\":\"releaseDate\",\"orderAscending\":false},\"businessUnitId\":78,\"clientCategory\":\"HYBRID\",\"initialLoad\":false,\"typeValueFilters\":[],\"obsoleteAsinTypeId\":3853,\"asinIds\":[]}";

    @Test
    public void getUnsegmentedAsinStatusPerType() {
        List<AsinSegmentationTypeFragmentModel> list = asinSegmentationDetailService.getUnsegmentedAsinStatusPerType("78,37");
        Assert.assertNotNull(list);
        Assert.assertEquals(list.get(0).getSegmentationName(), "Category");
    }

    @Test
    public void getTypeToUnsegmentedFlagMap() {
        List<AsinSegmentationTypeFragmentModel> list = asinSegmentationDetailService.getTypeToUnsegmentedFlagMap(78L);
        Assert.assertNotNull(list);
        Assert.assertEquals(list.get(0).getSegmentationName(), "Category");
    }

    @Test
    public void markToggle() {
        AsinSegmentationDetailModel model = asinSegmentationDetailService.markToggle(null, 8652L, 124581L, true, 3721L);
        Assert.assertNotNull(model);
    }

    @Test
    public void exportAsinSegmentationMetaData() throws JsonProcessingException {

        String url = asinSegmentationDetailService.exportAsinSegmentationMetaData(39L);

        Assert.assertNotNull(url);
        Assert.assertEquals(url, "https://s3.amazonaws.com/flywheel-csv-files/asin-segmentation/export/2021/3/3/ASIN_SEGMENTATION_EXPORT_39_20210303_1614770116581.csv");
    }

    @Test
    public void findAll() throws JsonProcessingException {

        final AsinSegmentationFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, AsinSegmentationFilter.class);

        PaginationList<AsinSegmentationModel> list = asinSegmentationDetailService.findAll(filter);

        Assert.assertNotNull(list);
        Assert.assertEquals(list.getItems().get(0).getAsin(), "B07ZZQ5DNV");
    }

    @Test
    public void create() {

        AsinSegmentationTypeModel asinSegmentationTypeModel = new AsinSegmentationTypeModel();
        asinSegmentationTypeModel.setSegmentationName("ABC");
        asinSegmentationTypeModel.setSegmentationLabel("ABC");

        AsinSegmentationTypeModel model = asinSegmentationTypeService.create(asinSegmentationTypeModel, 78L);
        Assert.assertNotNull(model);
        Assert.assertEquals(model.getSegmentationLabel(), "ABC");

    }

    @Test
    public void updateByBusinessUnit() {

        List<AsinSegmentationTypeModel> list = Context.getAsinSegmentationDetailModelList();

        when(asinSegmentationTypeRepository.findAllByBusinessUnitIdAndLabel(anyLong(), anyString())).thenReturn(list);
        list.get(0).setId(6132L);

        AsinSegmentationTypeModel result = asinSegmentationTypeService.updateByBusinessUnit(list.get(0), 78L, 3721L);

        Assert.assertNotNull(result);
    }

    @Test
    public void findAllByBusinessUnit() {

        when(asinSegmentationTypeRepository.findAllByBusinessUnitId(anyLong())).thenReturn(Context.getAsinSegmentationDetailModelList());

        List<AsinSegmentationTypeModel> models = asinSegmentationTypeService.findAllByBusinessUnit(78L);

        Assert.assertNotNull(models);
    }

    @Test
    public void valueRetrieveSegmentationTypesAndValues() {

        List<SegmentationTypeValuesModel> models = asinSegmentationValueService.retrieveSegmentationTypesAndValues("39,191"); // Hersheys US & CA

        Assert.assertNotNull(models);
    }

    @Test
    public void valueFindAllByBusinessUnitIdGrouped() {

        List<String> type = new ArrayList<>();
        type.add("Category");
        type.add("Sub Category");
        type.add("Brand");

        List<SegmentationTypeValuesModel> models = asinSegmentationValueService.findAllByBusinessUnitIdGrouped(39L, type); // Hersheys US

        Assert.assertNotNull(models);
    }

    @Test
    public void valueFindAllByBusinessUnitId() {

        List<AsinSegmentationValueModel> models = asinSegmentationValueService.findAllByBusinessUnitId(39L); // Hersheys US

        Assert.assertNotNull(models);
    }

    @Test
    public void valueUpdateBySegmentationTypeId() {

        AsinSegmentationValueModel model = new AsinSegmentationValueModel();
        model.setSegmentationValue("testing");
        model.setId(52645L);
        model.setActive(false);
        model.setDeleted(true);

        List<AsinSegmentationValueModel> emptyList = new ArrayList<>();
        when(asinSegmentationValueRepository.findAllBySegmentationTypeIdAndSegmentationValue(anyLong(), anyString())).thenReturn(emptyList);

        AsinSegmentationValueModel result = asinSegmentationValueService.updateBySegmentationTypeId(model, 1874L, 3721L); // Hersheys US

        Assert.assertNotNull(result);
    }

    @Test
    public void valueCreate() {

        AsinSegmentationValueModel model = new AsinSegmentationValueModel();
        model.setSegmentationValue("testing");
        model.setId(52645L);
        model.setActive(true);
        model.setDeleted(false);

        List<AsinSegmentationValueModel> emptyList = new ArrayList<>();
        when(asinSegmentationValueRepository.findAllBySegmentationTypeIdAndSegmentationValue(anyLong(), anyString())).thenReturn(emptyList);

        AsinSegmentationValueModel result = asinSegmentationValueService.create(model, 1874L);

        Assert.assertNotNull(result);
    }
}