package com.flywheel.catalog.persistence;


import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.repository.AsinSegmentationValueRepository;
import com.flywheel.catalog.config.CatalogPersistenceJPADevConfig;
import com.flywheel.catalog.persistence.config.CatalogPersistenceJPAConfig;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.support.AnnotationConfigContextLoader;
import org.springframework.test.context.testng.AbstractTransactionalTestNGSpringContextTests;
import org.springframework.transaction.annotation.Transactional;
import org.testng.Assert;
import org.testng.annotations.Ignore;
import org.testng.annotations.Test;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author mabdullahaziz
 *
 */

@ContextConfiguration(
        classes = CatalogPersistenceJPADevConfig.class,
        loader = AnnotationConfigContextLoader.class)
@Transactional(transactionManager = "mySqlReplicaTransactionManager")
public class AsinSegmentationValueRepositoryImplT extends AbstractTransactionalTestNGSpringContextTests {

    @Resource
    private AsinSegmentationValueRepository asinSegmentationValueRepository;

    @Ignore
    @Test(groups = {"DBIntegration"})
    public void findAllByBusinessUnitIdTest() {
        List<AsinSegmentationValueModel> asinModelList = asinSegmentationValueRepository.findAllByBusinessUnitId(1L);
        Assert.assertNotNull(asinModelList);
    }

    @Ignore
    @Test(groups = {"DBIntegration"})
    public void findAllBySegmentationTypeIdAndSegmentationValueTest() {
        List<AsinSegmentationValueModel> asinModelList = asinSegmentationValueRepository.findAllBySegmentationTypeIdAndSegmentationValue(1842L,"Super Nutrition");
        Assert.assertNotNull(asinModelList);
    }

    @Ignore
    @Test(groups = {"DBIntegration"})
    public void findAllByBusinessUnitIdGroupedTest() {
        List<String> types = new ArrayList<>();
        types.add("DEFAULT MANUFACTURER SEGMENT");
        List<AsinSegmentationValueModel> asinModelList = asinSegmentationValueRepository.findAllByBusinessUnitIdGrouped(1L,types);
        Assert.assertNotNull(asinModelList);
    }

    @Ignore
    @Test(groups = {"DBIntegration"})
    public void retrieveSegmentationTypesAndValuesTest() {
        List<AsinSegmentationValueModel> asinModelList = asinSegmentationValueRepository.retrieveSegmentationTypesAndValues("1");
        Assert.assertNotNull(asinModelList);
    }

    @Ignore
    @Test(groups = {"DBIntegration"})
    public void findAllByIdsTest() {
        List<Long> asins = new ArrayList();
        asins.add(3234L);
        List<AsinSegmentationValueModel> asinModelList = asinSegmentationValueRepository.findAllByIds(asins);
        Assert.assertNotNull(asinModelList);
    }

    @Ignore
    @Test(groups = {"DBIntegration"})
    public void getAllBySegmentationTypeTest() {
        List<AsinSegmentationValueModel> asinModelList = asinSegmentationValueRepository.getAllBySegmentationType(1842L);
        Assert.assertNotNull(asinModelList);
    }

}
