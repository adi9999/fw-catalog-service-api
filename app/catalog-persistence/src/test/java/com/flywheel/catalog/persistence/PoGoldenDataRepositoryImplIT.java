package com.flywheel.catalog.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataModel;
import com.flywheel.catalog.api.model.pogoldendata.PoGoldenDataSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.repository.AsinRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationDetailRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationTypeRepository;
import com.flywheel.catalog.api.repository.PoGoldenDataRepository;
import com.flywheel.catalog.config.IntegrationTestConfiguration;
import com.flywheel.catalog.persistence.mapper.MasterDataPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.MasterDataPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.PoGoldenDataPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.PoGoldenDataPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.asin.AsinPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.asin.AsinPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.client.*;
import com.flywheel.catalog.persistence.mapper.region.CountryPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.region.CountryPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.segmentation.asin.*;
import com.flywheel.commons.filter.PoGoldenDataFilter;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTransactionalTestNGSpringContextTests;
import org.springframework.transaction.annotation.Transactional;
import org.testng.Assert;
import org.testng.annotations.Ignore;
import org.testng.annotations.Test;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ContextConfiguration(classes = {IntegrationTestConfiguration.class, PoGoldenDataRepositoryImplIT.Context.class})
@Transactional
public class PoGoldenDataRepositoryImplIT extends AbstractTransactionalTestNGSpringContextTests {

    @Resource
    AsinSegmentationDetailRepository asinSegmentationDetailRepository;

    @Resource
    PoGoldenDataRepository poGoldenDataRepository;

    @Resource
    AsinRepository asinRepository;

    @Resource
    AsinSegmentationTypeRepository asinSegmentationTypeRepository;

    public static class Context {
        @Bean
        public String activeProfile() {
            return "DEV";
        }

        @Bean
        public AsinRepository asinRepository() {
            return new AsinRepositoryImpl();
        }

        @Bean
        public PoGoldenDataRepository poGoldenDataRepository() {
            return new PoGoldenDataRepositoryImpl();
        }

        @Bean
        public AsinSegmentationDetailRepository asinSegmentationDetailRepository() {
            return new AsinSegmentationDetailRepositoryImpl();
        }

        @Bean
        public AsinSegmentationTypeRepository asinSegmentationTypeRepository() {
            return new AsinSegmentationTypeRepositoryImpl();
        }

        @Bean
        public AsinPersistenceMapper asinPersistenceMapper() {
            return new AsinPersistenceMapperImpl();
        }

        @Bean
        public ClientAccountPersistenceMapper clientAccountPersistenceMapper() {
            return new ClientAccountPersistenceMapperImpl();
        }

        @Bean
        public MasterDataPersistenceMapper masterDataPersistenceMapper() {
            return new MasterDataPersistenceMapperImpl();
        }

        @Bean
        public AsinSegmentationDetailPersistenceMapper asinSegmentationDetailPersistenceMapper() {
            return new AsinSegmentationDetailPersistenceMapperImpl();
        }

        @Bean
        public AsinSegmentationValuePersistenceMapper asinSegmentationValuePersistenceMapper() {
            return new AsinSegmentationValuePersistenceMapperImpl();
        }

        @Bean
        public AsinSegmentationTypePersistenceMapper asinSegmentationTypePersistenceMapper() {
            return new AsinSegmentationTypePersistenceMapperImpl();
        }

        @Bean
        public BusinessUnitPersistenceMapper businessUnitPersistenceMapper() {
            return new BusinessUnitPersistenceMapperImpl();
        }

        @Bean
        public ClientCountryPersistenceMapper clientCountryPersistenceMapper() {
            return new ClientCountryPersistenceMapperImpl();
        }

        @Bean
        public ClientPersistenceMapper clientPersistenceMapper() {
            return new ClientPersistenceMapperImpl();
        }

        @Bean
        public PoGoldenDataPersistenceMapper poGoldenDataPersistenceMapper() {
            return new PoGoldenDataPersistenceMapperImpl();
        }

        @Bean
        public CountryPersistenceMapper countryPersistenceMapper() {
            return new CountryPersistenceMapperImpl();
        }

        @Bean
        public DistributorViewLookupPersistenceMapper distributorViewLookupPersistenceMapper() {
            return new DistributorViewLookupPersistenceMapperImpl();
        }
    }

    private static final String JSON_INPUT_FIND_ALL =
            "{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"releaseDate\"},\"businessUnitId\":26,\"clientCategory\":\"PREMIUM\",\"initialLoad\":false,\"typeValueFilters\":[],\"obsoleteAsinTypeId\":3829,\"asinIds\":[]}";

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @Ignore
    @Test(groups = "DBIntegration")
    public void asinSegmentationDetailRepositoryFindAll() throws JsonProcessingException {

        PoGoldenDataFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_FIND_ALL, PoGoldenDataFilter.class);

        Pair<Long, List<PoGoldenDataSegmentationModel>> data = asinSegmentationDetailRepository.findAllPOData(filter, Boolean.FALSE);

        Assert.assertNotNull(data);
    }

    @Ignore
    @Test(groups = "DBIntegration")
    public void asinSegmentationDetailRepositoryAsinSegmentationDetailMap() throws JsonProcessingException {

        PoGoldenDataFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_FIND_ALL, PoGoldenDataFilter.class);

        List<Long> asinIds = new ArrayList<>();

        asinIds.add(515446L);
        asinIds.add(286457L);
        asinIds.add(286461L);
        asinIds.add(286460L);
        asinIds.add(286456L);

        Map<Long, List<AsinSegmentationDetailModel>> data = asinSegmentationDetailRepository.getAsinSegmentationDetailMap(asinIds, filter.getBusinessUnitId(), Boolean.FALSE);

        Assert.assertNotNull(data);
    }

    @Ignore
    @Test(groups = "DBIntegration")
    public void asinRepositoryFindById() {

        AsinModel model = asinRepository.findById(515446L);

        Assert.assertNotNull(model);
    }

    @Ignore
    @Test(groups = "DBIntegration")
    public void asinSegmentationTypeRepositoryFindAllByBusinessUnitId() {

        List<AsinSegmentationTypeModel> list = asinSegmentationTypeRepository.findAllByBusinessUnitId(26L);

        Assert.assertNotNull(list);
    }

    @Ignore
    @Test(groups = "DBIntegration")
    public void getPoGoldenDataMap() {

        List<Long> asinIds = new ArrayList<>();

        asinIds.add(804878L);
        asinIds.add(804877L);
        asinIds.add(803796L);
        asinIds.add(1206197L);
        asinIds.add(1206183L);

        Map<Long, PoGoldenDataModel> list = poGoldenDataRepository.getPoGoldenDataMap(asinIds);

        Assert.assertNotNull(list);
    }

    @Ignore
    @Test(groups = "DBIntegration")
    public void poGoldenDataByAsinId() {

        PoGoldenDataModel model = poGoldenDataRepository.getPoGoldenDataByAsinId(1206197L);

        Assert.assertNotNull(model);
    }
}