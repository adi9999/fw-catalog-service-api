/**
 * 
 */
package com.flywheel.catalog.api.service;

/**
 * @author fmushtaq
 *
 */
public interface AsinForecastingService {
	
	/**
	 * fetches the lastest date for asin forecasting
	 *
	 * @param businessUnitId
	 * @return
	 */
	String fetchStatus(Long businessUnitId);

}
