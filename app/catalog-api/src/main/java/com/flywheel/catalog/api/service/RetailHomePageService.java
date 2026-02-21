/**
 * 
 */
package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.retailhomepage.RetailHomePageModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.RetailHomePageFilter;

/**
 * @author fmushtaq
 *
 */
public interface RetailHomePageService {

	/**
	 * Retrieves retail home page data based on provided filter and paging attributes
	 * 
	 * @param filter
	 * @return
	 */
	PaginationList<RetailHomePageModel> getHomePageData(RetailHomePageFilter filter);
	
	/**
	 * Exports all retail home page data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	String exportRetailHomePage(RetailHomePageFilter filter);
	
	/**
	 * fetches the max date for retail home page Data
	 *
	 * @param businessUnitId
	 * @return
	 */
	String fetchMaxDate(RetailHomePageFilter filter);

}
