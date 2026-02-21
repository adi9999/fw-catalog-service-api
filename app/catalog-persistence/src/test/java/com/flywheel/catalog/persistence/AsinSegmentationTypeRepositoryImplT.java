package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.repository.AsinSegmentationTypeRepository;
import com.flywheel.catalog.config.CatalogPersistenceJPADevConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.support.AnnotationConfigContextLoader;
import org.springframework.test.context.testng.AbstractTransactionalTestNGSpringContextTests;
import org.springframework.transaction.annotation.Transactional;
import org.testng.Assert;
import org.testng.annotations.Ignore;
import org.testng.annotations.Test;
import javax.annotation.Resource;
import java.util.List;

/**
 * @author mabdullahaziz
 *
 */

@ContextConfiguration(
        classes = CatalogPersistenceJPADevConfig.class,
        loader = AnnotationConfigContextLoader.class)
@Transactional(transactionManager = "mySqlReplicaTransactionManager")
public class AsinSegmentationTypeRepositoryImplT extends AbstractTransactionalTestNGSpringContextTests {

    @Autowired
    private AsinSegmentationTypeRepository asinSegmentationTypeRepository;

    @Ignore
    @Test(groups = {"DBIntegration"})
    public void findAllByBusinessUnitIdTest() {
        List<AsinSegmentationTypeModel> asinModelList = asinSegmentationTypeRepository.findAllByBusinessUnitId(1L);
        Assert.assertNotNull(asinModelList);
    }

    @Ignore
    @Test(groups = {"DBIntegration"})
    public void findAllByBusinessUnitIdAndLabelTest() {
        List<AsinSegmentationTypeModel> asinModelList = asinSegmentationTypeRepository.findAllByBusinessUnitIdAndLabel(1L,"Brand");
        Assert.assertNotNull(asinModelList);
    }

    @Ignore
    @Test
    public void getAllAsinSegmentationTypeValuesTest() {
        String query = "SELECT A.ID TYPE_ID, A.SEGMENTATION_LABEL, A.SEGMENTATION_NAME, B.ID VALUE_ID, B.SEGMENTATION_VALUE FROM T_ASIN_SEGMENTATION_TYPE A LEFT JOIN T_ASIN_SEGMENTATION_VALUE B ON A.ID = B.ASIN_SEGMENTATION_TYPE_ID AND B.IS_ACTIVE = 'Y' AND B.IS_DELETED = 'N' WHERE A.BUSINESS_UNIT_ID = :businessUnitId AND A.IS_ACTIVE = 'Y' AND A.IS_DELETED = 'N';";
        String queryReturned = asinSegmentationTypeRepository.getAllAsinSegmentationTypeValuesQuery();
        Assert.assertEquals(query,queryReturned);
    }
}
