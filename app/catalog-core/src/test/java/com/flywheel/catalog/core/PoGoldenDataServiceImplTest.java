package com.flywheel.catalog.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataModel;
import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.repository.AsinRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationDetailRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationTypeRepository;
import com.flywheel.catalog.api.repository.PoGoldenDataRepository;
import com.flywheel.catalog.api.service.PoGoldenDataService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.PoGoldenDataFilter;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.MySqlTransactionHandlerImpl;
import org.apache.commons.io.IOUtils;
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
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ContextConfiguration(classes = PoGoldenDataServiceImplTest.Context.class)
public class PoGoldenDataServiceImplTest extends AbstractTestNGSpringContextTests {

    @Autowired
    PoGoldenDataService poGoldenDataService;

    public static class Context {

        @Bean
        @Qualifier("MySqlTransactionHandler")
        public TransactionHandler transactionHandler() {
            return new MySqlTransactionHandlerImpl();
        }

        @Bean
        public PoGoldenDataService poGoldenDataService() throws ExecutionException, InterruptedException {

            PoGoldenDataServiceImpl poGoldenDataService = new PoGoldenDataServiceImpl();
            PoGoldenDataServiceImpl poGoldenDataServiceImpl = Mockito.spy(poGoldenDataService);

            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/po-golden-data/export/po_golden_data_1612122870428.csv").
                    when(poGoldenDataServiceImpl).invokingLambda(any(File.class), any(String.class));
            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/po-golden-data/import/po_golden_data_1612122870428.csv").
                    when(poGoldenDataServiceImpl).invokingLambda(any(File.class), any(String.class), any(String.class));
            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/po-golden-data/import/fileToBeUploaded.csv").
                    when(poGoldenDataServiceImpl).invokingLambda(anyString());

            return poGoldenDataServiceImpl;
        }

        @Bean
        AsinSegmentationDetailRepository asinSegmentationDetailRepository() {

            AsinSegmentationDetailRepository asinSegmentationDetailRepository = Mockito.mock(AsinSegmentationDetailRepository.class);

            Pair<Long, List<PoGoldenDataSegmentationModel>> pairList = getPoGoldenDataSegmentationModelList();
            Map<Long, List<AsinSegmentationDetailModel>> mappingList = getPoGoldenDataSegmentationMappingList();

            when(asinSegmentationDetailRepository.findAllPOData(any(PoGoldenDataFilter.class), anyBoolean())).thenReturn(pairList);
            when(asinSegmentationDetailRepository.getAsinSegmentationDetailMap(anyList(), anyLong(), anyBoolean())).thenReturn(mappingList);

            return asinSegmentationDetailRepository;
        }

        @Bean
        AsinSegmentationTypeRepository asinSegmentationTypeRepository() {

            AsinSegmentationTypeRepository asinSegmentationTypeRepository = Mockito.mock(AsinSegmentationTypeRepository.class);

            List<AsinSegmentationTypeModel> modelList = getAsinSegmentationTypeModelList();
            when(asinSegmentationTypeRepository.findAllByBusinessUnitId(anyLong())).thenReturn(modelList);

            return asinSegmentationTypeRepository;
        }

        @Bean
        PoGoldenDataRepository poGoldenDataRepository() {

            PoGoldenDataRepository poGoldenDataRepository = Mockito.mock(PoGoldenDataRepository.class);

            Map<Long, PoGoldenDataModel> poExistingModels = getpoExistingModelsList();

            when(poGoldenDataRepository.getPoGoldenDataMap(anyList())).thenReturn(poExistingModels);

            return poGoldenDataRepository;
        }

        @MockBean
        private AsinRepository asinRepository;

        private Pair<Long, List<PoGoldenDataSegmentationModel>> getPoGoldenDataSegmentationModelList() {

            List<PoGoldenDataSegmentationModel> modelsList = new ArrayList<>();

            Object[] type = new Object[16];
            type[0] = BigInteger.valueOf(1392926);
            type[1] = "B081W28RN1";
            type[5] = "https://www.amazon.com/SmartyPants-Womens-Formula-Gummy-Vitamins/dp/B081W28RN1";
            type[4] = "SmartyPants Women's Formula Gummy Vitamins: Gluten Free, Multivitamin, CoQ10, Folate (Methylfolate), Vitamin K2, Vitamin D3, Biotin, Methyl B12, Omega 3 DHA/EPA Fish Oil, 180 Count (30 Day Supply)";
            type[2] = "SmartyPants Inc";
            type[3] = "SMBBX";
            type[6] = "US";

            modelsList.add(PoGoldenDataSegmentationModel.build(type));

            return Pair.of(1L, modelsList);
        }

        private Map<Long, List<AsinSegmentationDetailModel>> getPoGoldenDataSegmentationMappingList() {

            List<AsinSegmentationDetailModel> mappingList = new ArrayList<>();

            AsinModel asinModel = new AsinModel();
            asinModel.setId(1437254L);
            asinModel.setDeleted(false);
            asinModel.setActive(true);
            asinModel.setUpc("RandomValue");
            asinModel.setAsinTitle("Paqui 2020, One Chip Challenge 0.21 Ounce");
            asinModel.setAsin("B0896Y8PLN");

            Object[] type = new Object[5];
            type[0] = BigInteger.valueOf(1874);
            type[1] = "Brand";
            type[2] = "DEFAULT BRAND SEGMENT";
            type[3] = BigInteger.valueOf(6308);
            type[4] = "Paqui";

            AsinSegmentationDetailModel model = new AsinSegmentationDetailModel();
            model.setActive(true);
            model.setDeleted(false);
            model.setAsinSegmentationValue(AsinSegmentationValueModel.build(type));
            model.setAsin(asinModel);
            model.setId(6136183L);

            mappingList.add(model);

            Map<Long, List<AsinSegmentationDetailModel>> mapModel = new HashMap<>();
            mapModel.put(1437254L, mappingList);

            return mapModel;
        }

        private Map<Long, PoGoldenDataModel> getpoExistingModelsList() {

            PoGoldenDataModel model = new PoGoldenDataModel();

            Map<Long, PoGoldenDataModel> mapModel = new HashMap<>();
            mapModel.put(212611L, model);

            return mapModel;
        }

        private List<AsinSegmentationTypeModel> getAsinSegmentationTypeModelList() {

            List<AsinSegmentationTypeModel> asinSegmentationTypeModelList = new ArrayList<>();

            AsinSegmentationTypeModel asinSegmentationTypeModel = new AsinSegmentationTypeModel();
            asinSegmentationTypeModel.setSegmentationLabel("Brand");
            asinSegmentationTypeModel.setSegmentationName("DEFAULT BRAND SEGMENT");
            asinSegmentationTypeModel.setShowFilter(true);
            asinSegmentationTypeModel.setActive(true);
            asinSegmentationTypeModel.setDeleteable(false);
            asinSegmentationTypeModel.setDeleted(false);
            asinSegmentationTypeModel.setId(84L);
            asinSegmentationTypeModelList.add(asinSegmentationTypeModel);

            return asinSegmentationTypeModelList;
        }
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private static final String JSON_INPUT =
            "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":130,\"page\":1,\"orderAttribute\":\"releaseDate\",\"orderAscending\":false},\"businessUnitId\":78,\"clientCategory\":\"HYBRID\",\"initialLoad\":false,\"typeValueFilters\":[],\"obsoleteAsinTypeId\":3853,\"asinIds\":[]}";

    private static final String JSON_INPUT_UPDATE =
            "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"releaseDate\"},\"businessUnitId\":78,\"clientCategory\":\"HYBRID\",\"initialLoad\":false,\"typeValueFilters\":[],\"obsoleteAsinTypeId\":3853,\"asinIds\":[1509145],\"gtin\":null,\"upc\":null,\"modelNumber\":\"12345\",\"casePackSize\":null,\"casePriceCost\":null,\"clientOrderingStatus\":null}";

    @Test
    public void importPoGoldenData() throws IOException {

        InputStream stubInputStream =
                IOUtils.toInputStream("some test data for my input stream", "UTF-8");
        try {
            String fileUrl = poGoldenDataService.importPoGoldenData(stubInputStream, 39L, 1089L);

            Assert.assertNotNull(fileUrl);

            verify(poGoldenDataService, times(1)).importPoGoldenData(any(), any(), any());

            Assert.assertTrue(fileUrl.contains(".csv"), "file not made");
            Assert.assertTrue(fileUrl.contains("/po-golden-data/import"), "file not made");
            Assert.assertTrue(fileUrl.contains("flywheel-csv-files"), "file not made");
            Assert.assertTrue(fileUrl.contains("https://s3.amazonaws.com"), "file not made");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (stubInputStream != null) {
                stubInputStream.close();
            }
        }
    }

    @Test
    public void findAll() throws JsonProcessingException {

        final PoGoldenDataFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, PoGoldenDataFilter.class);

        PaginationList<PoGoldenDataSegmentationModel> paginationList = poGoldenDataService.findAll(filter);

        Assert.assertNotNull(paginationList);

        Assert.assertEquals(paginationList.getItems().size(), 1);

        Assert.assertEquals(paginationList.getItems().get(0).getAsin(), "B081W28RN1");
        Assert.assertEquals(paginationList.getItems().get(0).getCountryOfOrigin(), "US");
    }

    @Test
    public void updateByFilter() throws JsonProcessingException {

        final PoGoldenDataFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_UPDATE, PoGoldenDataFilter.class);

        poGoldenDataService.updateByFilter(filter, 3721L);
    }
}