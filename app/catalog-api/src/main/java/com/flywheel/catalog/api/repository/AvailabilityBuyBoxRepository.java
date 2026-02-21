/**
 * 
 */
package com.flywheel.catalog.api.repository;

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
import com.flywheel.commons.filter.ChangeReportFilter;

/**
 * @author fmushtaq
 *
 */
public interface AvailabilityBuyBoxRepository {
	
	/**
	 * Retrieves availability widget based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<AvailabilityWidgetModel> getAvailabilityWidget(ChangeReportFilter filter);
	
	/**
	 * Retrieves availability status panel based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<AvailabilityStatusPanelModel> getAvailabilityStatusPanel(ChangeReportFilter filter);
	
	/**
	 * Retrieves availability trend based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<AvailabilityTrendModel> getAvailabilityTrendPanel(ChangeReportFilter filter);
	
	/**
	 * Retrieves buy box ownership widget based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<BuyBoxOwnershipWidgetModel> getBuyBoxOwnershipWidget(ChangeReportFilter filter);
	
	/**
	 * Retrieves buy box ownership trend based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<BuyBoxOwnershipTrendModel> getBuyBoxOwnershipTrend(ChangeReportFilter filter);

	/**
	 * Retrieves buy box winner list based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<BuyBoxWinnersModel> getBuyBoxWinnerList(ChangeReportFilter filter);
	
	/**
	 * Retrieves buy box winner asin list based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<String> getBuyBoxWinnerASINList(ChangeReportFilter filter);

	/**
	 * Retrieves asin health widget based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ASINHealthWidgetModel> getASINHealthWidget(ChangeReportFilter filter);
	
	/**
	 * Retrieves asin health widget based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<ASINLevelCommentModel> getASINLevelComment(ChangeReportFilter filter);
	
	/**
	 * Retrieves all availability health
	 * 
	 * @return
	 */
	List<AvailabilityHealthModel> findAllHealth();


}
