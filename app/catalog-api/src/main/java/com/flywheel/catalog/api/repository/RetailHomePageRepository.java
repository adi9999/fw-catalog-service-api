/**
 * 
 */
package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.retailhomepage.RetailHomePageModel;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.filter.RetailHomePageFilter;

/**
 * @author fmushtaq
 *
 */
public interface RetailHomePageRepository {

	/**
	 * Retrieves retail home page data based on provided filter and paging attributes
	 * 
	 * @param filter
	 * @return 
	 */
	PaginationList<RetailHomePageModel> getRetailHomePageData(RetailHomePageFilter filter);
	
	
	/**
	 * fetches the max date for retail home page
	 *
	 * @param filter
	 * @return
	 */
	String fetchMaxDate(RetailHomePageFilter filter);
	
	

}
