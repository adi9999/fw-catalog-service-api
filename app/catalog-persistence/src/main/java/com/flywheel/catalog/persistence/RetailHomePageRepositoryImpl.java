/**
 * 
 */
package com.flywheel.catalog.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.retailhomepage.RetailHomePageModel;
import com.flywheel.catalog.api.repository.RetailHomePageRepository;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.dbquery.RetailHomePageDBQuery;
import com.flywheel.commons.filter.PagingAttributes;
import com.flywheel.commons.filter.RetailHomePageFilter;

/**
 * @author fmushtaq
 *
 */
@Repository
public class RetailHomePageRepositoryImpl implements RetailHomePageRepository {
	
	@Autowired
	@Qualifier("redshiftJdbcTemplate")
	private JdbcTemplate redshiftTemplate;

	@Override
	public PaginationList<RetailHomePageModel> getRetailHomePageData(RetailHomePageFilter filter) {
		Long recordsCount = 0L;
		String sql = RetailHomePageDBQuery.homePageQuery(filter);

		List<RetailHomePageModel> homePageModels = new ArrayList<>();
		
		PagingAttributes pagingAttributes = filter.getPagingAttributes();
		List<Map<String, Object>> rows = redshiftTemplate.queryForList(sql);
		
		for (Map<String, Object> row : rows) {
			homePageModels.add(RetailHomePageModel.build(row));
			
			recordsCount = (Long) (row.get("TotalRows"));
		}

		return buildPaginationList(pagingAttributes.getPage(), pagingAttributes.getPageSize(), recordsCount,
				pagingAttributes.getOrderAttribute(), pagingAttributes.getOrderAscending(), homePageModels);
	}
	
	private <M> PaginationList<RetailHomePageModel> buildPaginationList(Integer page, Integer pageSize, Long count,
			String orderAttribute, Boolean orderAscending, List<RetailHomePageModel> pageData) {

		Long pageCount = (count / pageSize) + ((count % pageSize) > 0 ? 1 : 0);
		PaginationList<RetailHomePageModel> paginationList = new PaginationList<>();
		paginationList.setItems(pageData);
		paginationList.getMeta().setTotalCount(count);
		paginationList.getMeta().setCurrentPage(page);
		paginationList.getMeta().setPageSize(pageSize);
		paginationList.getMeta().setSortAscending(orderAscending);
		paginationList.getMeta().setSortAttribute(orderAttribute);
		paginationList.getMeta().setPageCount(pageCount.intValue());
		return paginationList;
	}

	@Override
	public String fetchMaxDate(RetailHomePageFilter filter) {
		
		String maxDate = "";
		
		String sql = RetailHomePageDBQuery.homePageMaxDateQuery(filter);
		
		List<Map<String, Object>> rows = redshiftTemplate.queryForList(sql);
		
		for (Map<String, Object> row : rows) {
			
			maxDate = row.get("week_start_dt") == null ? StringUtils.EMPTY
					: (String) (row.get("week_start_dt")).toString();
		}
		
		return maxDate;
	}
}
