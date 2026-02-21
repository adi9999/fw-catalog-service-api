package com.flywheel.catalog.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.repository.AsinRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationDetailRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationTypeRepository;
import com.flywheel.catalog.api.repository.MasterDataRepository;
import com.flywheel.catalog.api.service.MasterDataService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.MasterDataFilter;
import com.flywheel.commons.filter.PagingAttributes;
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
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigInteger;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ContextConfiguration(classes = MasterDataServiceImplTest.Context.class)
public class MasterDataServiceImplTest extends AbstractTestNGSpringContextTests {

    @Autowired
    MasterDataService masterDataService;

    private static final String JSON_INPUT = "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"releaseDate\"},\"businessUnitId\":39,\"clientCategory\":\"PREMIUM\",\"initialLoad\":false,\"typeValueFilters\":[],\"obsoleteAsinTypeId\":3829,\"asinIds\":[\"1437254\"]}";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    public static class Context{

        @Bean
        @Qualifier("MySqlTransactionHandler")
        public TransactionHandler transactionHandler() {
            return new MySqlTransactionHandlerImpl();
        }

        @Bean
        MasterDataRepository masterDataRepository(){
            MasterDataRepository masterDataRepository = Mockito.mock(MasterDataRepository.class);

            Map<Long, MasterDataModel> map = getMasterDataMap();
            when(masterDataRepository.getMasterDataMap(Arrays.asList(1437254L))).thenReturn(map);
            return masterDataRepository;
        }

        @Bean
        public MasterDataService masterDataService() {
            MasterDataServiceImpl masterDataService = new MasterDataServiceImpl();
            MasterDataServiceImpl masterDataServiceImpl = Mockito.spy(masterDataService);

            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/report/export/flywheel.csv").when(masterDataServiceImpl).invokingLambda( any(String.class));
            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/report/import/fileToBeUploaded.csv").when(masterDataServiceImpl).uploadImportFileToS3( any(File.class),any(String.class),any(String.class),any(String.class),any(String.class));
            Mockito.doReturn("https://s3.amazonaws.com/flywheel-csv-files/report/import/flywheel.csv").when(masterDataServiceImpl).invokingImportLambda( any(String.class));

            return masterDataServiceImpl;
        }


        @Bean
        AsinSegmentationDetailRepository asinSegmentationDetailRepository() {

            AsinSegmentationDetailRepository asinSegmentationDetailRepository = Mockito.mock(AsinSegmentationDetailRepository.class);

            Pair<Long, List<MasterDataSegmentationModel>> pairList = getMasterDataSegmentationModelPair();
            when(asinSegmentationDetailRepository.findAllMasterData(any(MasterDataFilter.class), any(Boolean.class))).thenReturn(pairList);

            Map<Long, List<AsinSegmentationDetailModel>> asinSegmentation =  getPoGoldenDataSegmentationMappingList();
            when(asinSegmentationDetailRepository.getAsinSegmentationDetailMap(anyList(),anyLong(),anyBoolean())).thenReturn(asinSegmentation);
            return asinSegmentationDetailRepository;
        }

        @MockBean
        AsinRepository asinRepository;

        @MockBean
        AsinSegmentationTypeRepository asinSegmentationTypeRepository;

        public Pair<Long, List<MasterDataSegmentationModel>> getMasterDataSegmentationModelPair(){
            List<MasterDataSegmentationModel> masterDataSegmentationModelList = new ArrayList<>();

            Object[] type = new Object[80];
            type[0] = BigInteger.valueOf(1437254);
            type[1] = "B0896Y8PLN";
            type[5] = "https://www.amazon.com/2020-Paqui-Chip-Challenge-0-21oz/dp/B0896Y8PLN";
            type[4] = "Paqui 2020, One Chip Challenge 0.21 Ounce";
            type[2] = "Hersheys US";
            type[3] = "PAQUO";
            type[6] = "US";

            masterDataSegmentationModelList.add(MasterDataSegmentationModel.build(type));

            return Pair.of(1L,masterDataSegmentationModelList);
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

        private Map<Long, MasterDataModel> getMasterDataMap()
        {
            AsinModel asinModel = new AsinModel();
            asinModel.setId(1437254L);
            asinModel.setDeleted(false);
            asinModel.setActive(true);
            asinModel.setUpc("RandomValue");
            asinModel.setAsinTitle("Paqui 2020, One Chip Challenge 0.21 Ounce");
            asinModel.setAsin("B0896Y8PLN");

            MasterDataModel model = new MasterDataModel();
            model.setAsin(asinModel);
            model.setaPlus(Boolean.FALSE);
            model.setActive(Boolean.FALSE);
            model.setBullet5("testing it");
            model.setDirectFulfillment(Boolean.FALSE);
            model.setHazmat(Boolean.FALSE);
            model.setImage360(Boolean.FALSE);
            model.setInnerGtinQuantity(0);
            model.setProductTitle("2020 Paqui One Chip Challenge, 0.21oz Box");
            model.setProp65(Boolean.FALSE);
            model.setVendorCode("PAQUO");
            model.setParentAsin("random parent asin");
            model.setUpc("UPC123");
            model.setEan("ean123");
            model.setColor("Brown");
            model.setSize("large");
            model.setStyle("Rectangular chocolate bar");
            model.setFlavor("fruit and nuts");
            model.setWholeSalePrice(10.50);
            model.setAmazonCost(11.50);
            model.setPgdCost(10.50);
            model.setMsrp(9.50);
            model.setMap(9.50);
            model.setDirectImportCost(10.50);
            model.setBullet2("bullet 2");
            model.setBullet3("bullet 3");
            model.setBullet4("bullet 4");
            model.setBullet5("bullet 5");
            model.setDescription("2020 Paqui One Chip Challenge, 0.21oz Box");
            model.setKeywords("chocolate");
            model.setIngredients("cocoa powder");
            model.setShelfLife("infinite");
            model.setDirections("Dont know");
            model.setVideo(Boolean.FALSE);
            model.setCoo("random coo");
            model.setHtsCode("654321");
            model.setProductLength(1.0);
            model.setProductWidth(1.0);
            model.setProductHeight(1.0);
            model.setProductWeight(1.0);
            model.setPackagedLength(1.0);
            model.setPackagedWidth(1.0);
            model.setPackagedHeight(1.0);
            model.setPackagedWeight(1.0);
            model.setCaseLength(1.0);
            model.setCaseWidth(1.0);
            model.setCaseHeight(1.0);
            model.setCaseWeight(1.0);
            model.setCaseGtin14("case gtin 14");
            model.setInnerGtin14("Inner gtin 14");
            model.setItk("random itk");
            model.setPrimaryBrowseNode("primary browse node");
            model.setSecondaryBrowseNode("secondary browse node");
            model.setVariatedAsins("abc,def");
            model.setVariatedBy("size");

            Map<Long, MasterDataModel> map = new HashMap<>();
            map.put(1437254L,model);

            return map;
        }
    }





    @DataProvider
    public Object[][] testData() {
        return new Object[][] {{
                new MasterDataFilter() {{

                    setAsinIds(new ArrayList<>());
                    setBusinessUnitId(39L);
                    setObsoleteAsinTypeId("3829");
                    setTypeValueFilters(new ArrayList<>());
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(100);
                        setOrderAscending(Boolean.FALSE);
                        setOrderAttribute("releaseDate");
                    }});
                }}
        }};
    }

    @DataProvider
    public Object[][] testUpdateData() {
        return new Object[][] {
                new Object[]{new MasterDataFilter() {{

                    setAsinIds(Arrays.asList(1437254L));
                    setaPlus(Boolean.FALSE);
                    setActive(Boolean.FALSE);
                    setBullet1("testData");
                    setBusinessUnitId(39L);
                    setDirectFulfillment(Boolean.FALSE);
                    setHazmat(Boolean.FALSE);
                    setImage360(Boolean.FALSE);
                    setInnerGtinQuantity(0);
                    setProductTitle("Paqui 2020, One Chip Challenge 0.21 Ounce");
                    setObsoleteAsinTypeId("3829");
                    setPantryAsin(Boolean.FALSE);
                    setProp65(Boolean.FALSE);
                    setPreparationType("None");
                    setTypeValueFilters(new ArrayList<>());
                    setUpc("UPC123");
                    setEan("ean123");
                    setColor("Brown");
                    setSize("large");
                    setStyle("Rectangular chocolate bar");
                    setFlavor("fruit and nuts");
                    setWholeSalePrice(10.50);
                    setAmazonCost(11.50);
                    setPgdCost(10.50);
                    setMsrp(9.50);
                    setMap(9.50);
                    setDirectImportCost(10.50);
                    setBullet2("bullet 2");
                    setBullet3("bullet 3");
                    setBullet4("bullet 4");
                    setBullet5("bullet 5");
                    setDescription("2020 Paqui One Chip Challenge, 0.21oz Box");
                    setKeywords("chocolate");
                    setIngredients("cocoa powder");
                    setShelfLife("infinite");
                    setDirections("Dont know");
                    setVideo(Boolean.FALSE);
                    setCoo("random coo");
                    setHtsCode("654321");
                    setProductLength(1.0);
                    setProductWidth(1.0);
                    setProductHeight(1.0);
                    setProductWeight(1.0);
                    setPackagedLength(1.0);
                    setPackagedWidth(1.0);
                    setPackagedHeight(1.0);
                    setPackagedWeight(1.0);
                    setCaseLength(1.0);
                    setCaseWidth(1.0);
                    setCaseHeight(1.0);
                    setCaseWeight(1.0);
                    setCaseGtin14("case gtin 14");
                    setInnerGtin14("Inner gtin 14");
                    setItk("random itk");
                    setPrimaryBrowseNode("primary browse node");
                    setSecondaryBrowseNode("secondary browse node");
                    setVariatedAsins("abc,def");
                    setVariatedBy("size");
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(100);
                        setOrderAscending(Boolean.FALSE);
                        setOrderAttribute("releaseDate");
                    }});
                }}},
                new Object[]{new MasterDataFilter() {{

                    setAsinIds(Arrays.asList(1440114L));
                    setaPlus(Boolean.FALSE);
                    setActive(Boolean.FALSE);
                    setBullet1("testData for another asin");
                    setBusinessUnitId(39L);
                    setDirectFulfillment(Boolean.FALSE);
                    setHazmat(Boolean.FALSE);
                    setImage360(Boolean.FALSE);
                    setInnerGtinQuantity(0);
                    setProductTitle("SkinnyPop Sweet & Salty Kettle Popped Popcorn, Gluten-Free, Non-GMO, Healthy Snack, 12 Pack Of 1.9oz Snack Size Bags");
                    setObsoleteAsinTypeId("3829");
                    setPantryAsin(Boolean.FALSE);
                    setProp65(Boolean.FALSE);
                    setPreparationType("None");
                    setTypeValueFilters(new ArrayList<>());
                    setPagingAttributes(new PagingAttributes() {{
                        setPage(1);
                        setPageSize(100);
                        setOrderAscending(Boolean.FALSE);
                        setOrderAttribute("releaseDate");
                    }});
                }}}
        };
    }

    @Test(dataProvider = "testData")
    public void TestMasterDataExport(MasterDataFilter filter)
    {
        String fileUrl  = masterDataService.exportMasterData(filter);

        Assert.assertNotNull(fileUrl);

        verify(masterDataService,times(1)).exportMasterData(any());

        Assert.assertTrue(fileUrl.contains(".csv"),"file not made");
        Assert.assertTrue(fileUrl.contains("/report/export"),"file not made");
        Assert.assertTrue(fileUrl.contains("flywheel-csv-files"),"file not made");
        Assert.assertTrue(fileUrl.contains("https://s3.amazonaws.com"),"file not made");
    }

    @Test
    public void TestMasterDataImport() throws IOException {
        InputStream stubInputStream=
                IOUtils.toInputStream("some test data for my input stream", "UTF-8");
        try {
             String fileUrl = masterDataService.importMasterData(stubInputStream,39L,1089L);

            Assert.assertNotNull(fileUrl);

            verify(masterDataService, times(1)).importMasterData(any(),any(),any());

            Assert.assertTrue(fileUrl.contains(".csv"), "file not made");
            Assert.assertTrue(fileUrl.contains("/report/import"), "file not made");
            Assert.assertTrue(fileUrl.contains("flywheel-csv-files"), "file not made");
            Assert.assertTrue(fileUrl.contains("https://s3.amazonaws.com"), "file not made");
        }
        catch (Exception e)
        {
            e.printStackTrace();
        } finally {
            if(stubInputStream!=null) {
                stubInputStream.close();
            }
        }
    }

    @Test
    public void findAll() throws JsonProcessingException {

        final MasterDataFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, MasterDataFilter.class);

        PaginationList<MasterDataSegmentationModel> paginationList = masterDataService.findAll(filter);

        Assert.assertNotNull(paginationList);

        Assert.assertEquals(paginationList.getItems().size(), 1);

        Assert.assertEquals(paginationList.getItems().get(0).getAsin(),"B0896Y8PLN");
        Assert.assertEquals(paginationList.getItems().get(0).getCountryOfOrigin(),"US");
    }

    @Test(dataProvider = "testUpdateData")
    public void testUpdate(MasterDataFilter filter)
    {
        masterDataService.updateByFilter(filter, 1234L);
        //verify(masterDataService, times(1)).updateByFilter(any(MasterDataFilter.class),anyLong()););
    }
}
