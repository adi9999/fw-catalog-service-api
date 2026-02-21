/**
 * 
 */
package com.flywheel.catalog.core;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.repository.AsinForecastingRepository;
import com.flywheel.catalog.api.service.AsinForecastingService;

/**
 * @author fmushtaq
 *
 */
@Service
public class AsinForecastingServiceImpl implements AsinForecastingService {
	
	@Autowired
	private AsinForecastingRepository asinForecastingRepository;

	@Override
	public String fetchStatus(Long businessUnitId) {
		return asinForecastingRepository.fetchStatus(businessUnitId);
	}

}
