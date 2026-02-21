package com.flywheel.catalog.persistence;

import static org.junit.Assert.assertEquals;

import java.util.List;

import javax.annotation.Resource;

import com.flywheel.catalog.config.IntegrationTestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.transaction.annotation.Transactional;

import com.flywheel.catalog.api.model.changereport.ChangeReportModel;
import com.flywheel.catalog.api.repository.ChangeReportRepository;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.filter.PagingAttributes;
import com.flywheel.commons.model.resource.asin.AsinResourceModel;
import org.testng.annotations.Ignore;
import org.testng.annotations.Test;

/**
 * @author mhameed
 *
 */
@ContextConfiguration(classes={
		IntegrationTestConfiguration.class,
		ChangeReportRepositoryImplIT.TestConfiguration.class})
@Transactional
public class ChangeReportRepositoryImplIT extends AbstractTestNGSpringContextTests {

	@Resource
	private ChangeReportRepository changeReportRepository;

	@Configuration
	public static class TestConfiguration {
		@Bean
		public String activeProfile(){
			return "DEV";
		}

		@Bean
		public ChangeReportRepository changeReportRepository() {
			return new ChangeReportRepositoryImpl();
		}
	}

	@Ignore
	@Test(groups = "DBIntegration")
	public void testFindAll() {

		ChangeReportFilter filter = new ChangeReportFilter();
		// filter.setAsins(Arrays.asList("1501150936", "152410342X", "B00000IU35"));
		filter.setBusinessUnitId(8L);
		filter.setPriorityASIN(0);
		filter.setStartDate("2018-04-20");
		filter.setEndDate("2018-04-26");
		filter.setSegmentValues("");
		filter.setCompetitors(Boolean.TRUE);
		filter.setPriorityChanges(Boolean.TRUE);
		// filter.setAsins(Arrays.asList("Asin 1", "Asin 2") );

		PagingAttributes pagingAttributes = new PagingAttributes();
		pagingAttributes.setPage(1);
		pagingAttributes.setPageSize(25);
		pagingAttributes.setOrderAttribute("asin");
		pagingAttributes.setOrderAscending(Boolean.TRUE);
		filter.setPagingAttributes(pagingAttributes);

		PaginationList<ChangeReportModel> paginationList = changeReportRepository.findAll(filter);
		assertEquals("FindAll failed!", Boolean.TRUE, paginationList.getItems().size() > 0);
	}

	@Ignore
	@Test(groups = "DBIntegration")
	public void testFindAllAsins() {

		ChangeReportFilter filter = new ChangeReportFilter();
		filter.setBusinessUnitId(15L);
		filter.setPriorityASIN(0);
		filter.setStartDate("2018-04-06");
		filter.setEndDate("2018-04-12");

		List<AsinResourceModel> asins = changeReportRepository.findAllAsins(filter);
		assertEquals("FindAllAsins failed!", Boolean.TRUE, asins.size() > 0);
	}
}
