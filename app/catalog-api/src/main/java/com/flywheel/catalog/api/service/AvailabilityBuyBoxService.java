/**
 * 
 */
package com.flywheel.catalog.api.service;

import java.util.List;

import com.flywheel.catalog.api.model.availabilitybuybox.ASINHealthWidgetModel;
import com.flywheel.catalog.api.model.availabilitybuybox.ASINLevelCommentModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityHealthModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityStatusPanelModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityTrendModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityWidgetModel;
import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxOwnershipTrendModel;
import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxOwnershipWidgetModel;
import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxWinnersModel;
import com.flywheel.catalog.api.model.changereport.ChangeReportActionModel;
import com.flywheel.commons.filter.ChangeReportFilter;

/**
 * @author fmushtaq
 *
 */
public interface AvailabilityBuyBoxService {

	/**
	 * Retrieves availability widget data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<AvailabilityWidgetModel> getAvailabilityWidgetData(ChangeReportFilter filter);
	
	/**
	 * Retrieves availability status panel data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<AvailabilityStatusPanelModel> getAvailabilityStatusPanelData(ChangeReportFilter filter);
	
	/**
	 * Retrieves availability trend data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<AvailabilityTrendModel> getAvailabilityTrendData(ChangeReportFilter filter);
	
	/**
	 * Retrieves buy box ownership widget data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<BuyBoxOwnershipWidgetModel> getBuyBoxOwnershipWidgetData(ChangeReportFilter filter);
	
	/**
	 * Retrieves buy box ownership trend data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<BuyBoxOwnershipTrendModel> getBuyBoxOwnershipTrendData(ChangeReportFilter filter);

	/**
	 * Retrieves buy box winners list data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<BuyBoxWinnersModel> getBuyBoxWinnerListData(ChangeReportFilter filter);
	
	/**
	 * Retrieves buy box winners asin list data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<String> getBuyBoxWinnerASINListData(ChangeReportFilter filter);
	
	/**
	 * Exports all buy box winners data to CSV file based on provided filter
	 * 
	 * @param filter
	 * @return
	 */
	String exportBuyBoxWinnersData(ChangeReportFilter filter);
	
	/**
	 * Retrieves ASIN Health widget data based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ASINHealthWidgetModel> getASINHealthWidgetData(ChangeReportFilter filter);
	
	/**
	 * Retrieves ASIN Level Latest Comment based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ASINLevelCommentModel> getASINLevelCommentData(ChangeReportFilter filter);
	
	/**
	 * Retrieves all availability health
	 * 
	 * @param filter
	 * @return
	 */
	List<AvailabilityHealthModel> findAllHealth();

}
