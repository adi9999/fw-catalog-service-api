/**
 * 
 */
package com.flywheel.catalog.api.repository;

/**
 * @author fmushtaq
 *
 */
public interface AsinForecastingRepository {
	
	/**
	 * fetches the lastest date for Asin Forecasting at business unit level
	 *
	 * @param businessUnitId
	 * @return
	 */
	String fetchStatus(Long businessUnitId);

}
