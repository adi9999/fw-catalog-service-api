package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.asin.AsinModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailFragmentModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeFragmentModel;
import com.flywheel.catalog.api.repository.AsinSegmentationDetailRepository;
import com.flywheel.catalog.config.CatalogPersistenceJPADevConfig;
import com.flywheel.catalog.persistence.config.CatalogPersistenceJPAConfig;
import com.flywheel.commons.filter.AsinSegmentationFilter;
import com.flywheel.commons.filter.PagingAttributes;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.support.AnnotationConfigContextLoader;
import org.springframework.test.context.testng.AbstractTransactionalTestNGSpringContextTests;
import org.springframework.transaction.annotation.Transactional;
import org.testng.Assert;
import org.testng.annotations.Ignore;
import org.testng.annotations.Test;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@ContextConfiguration(
		classes = CatalogPersistenceJPADevConfig.class,
		loader = AnnotationConfigContextLoader.class)
@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
public class AsinSegmentationDetailRepositoryImplIT extends AbstractTransactionalTestNGSpringContextTests {

	@Resource
	private AsinSegmentationDetailRepository repository;

	@Ignore
	@Test(groups = {"DBIntegration"})
	public void testFindAll() {
		PagingAttributes pagingAttributes = new PagingAttributes();
		pagingAttributes.setOrderAscending(true);
		pagingAttributes.setPage(1);
		pagingAttributes.setPageSize(10);
		pagingAttributes.setOrderAttribute("amazonBrand");

		AsinSegmentationFilter asinSegmentationFilter = new AsinSegmentationFilter();
		asinSegmentationFilter.setBusinessUnitId(1L);
		asinSegmentationFilter.setAsinIds(Arrays.asList(3234L, 3235L));
		asinSegmentationFilter.setPagingAttributes(pagingAttributes);

		Pair<Long, List<AsinSegmentationModel>> asinModels = repository.findAll(asinSegmentationFilter, Boolean.TRUE);

		List<AsinSegmentationModel> asinModelList = asinModels.getValue();
		Assert.assertNotNull(asinModelList);
	}

	@Ignore
	@Test(groups = {"DBIntegration"})
	public void findAllAsinsByBusinessUnitAllTest() {
		List<AsinModel> asinModelList = repository.findAllAsinsByBusinessUnit(1L);
		Assert.assertNotNull(asinModelList);
	}

	@Ignore
	@Test(groups = {"DBIntegration"})
	public void findByAsinAndValueTest() {
		AsinSegmentationDetailModel asinModel = repository.findByAsinAndValue(3234L,9897L);
		Assert.assertNotNull(asinModel);
	}

	@Ignore
	@Test(groups = {"DBIntegration"})
	public void getAsinSegmentationDetailMapTest() {
		List<Long> asinIds = new ArrayList<>();
		asinIds.add(3234L);
		Map<Long, List<AsinSegmentationDetailModel>> asinModel = repository.getAsinSegmentationDetailMap(asinIds,1L,false);
		Assert.assertNotNull(asinModel);
	}

	@Ignore
	@Test(groups = {"DBIntegration"})
	public void getAsinSegmentationDetailByAsinsAndBusinessUnitTest() {
		List<Long> asinIds = new ArrayList<>();
		asinIds.add(3234L);
		List<AsinSegmentationDetailFragmentModel> asinModel = repository.getAsinSegmentationDetailByAsinsAndBusinessUnit(asinIds,1L);
		Assert.assertNotNull(asinModel);
	}

	@Ignore
	@Test(groups = {"DBIntegration"})
	public void getAsinSegmentationDetailByValueIdsTest() {
		List<Long> asinIds = new ArrayList<>();
		asinIds.add(3234L);
		List<AsinSegmentationDetailModel> asinModel = repository.getAsinSegmentationDetailByValueIds(asinIds);
		Assert.assertNotNull(asinModel);
	}

	@Ignore
	@Test(groups = {"DBIntegration"})
	public void getTypeToUnsegmentedFlagMapTest() {

		List<AsinSegmentationTypeFragmentModel> asinModel = repository.getTypeToUnsegmentedFlagMap(1L);
		Assert.assertNotNull(asinModel);
	}

	@Ignore
	@Test(groups = {"DBIntegration"})
	public void getUnsegmentedAsinStatusPerTypeTest() {

		List<AsinSegmentationTypeFragmentModel> asinModel = repository.getUnsegmentedAsinStatusPerType("1");
		Assert.assertNotNull(asinModel);
	}

}