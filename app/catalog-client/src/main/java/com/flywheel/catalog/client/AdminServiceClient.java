package com.flywheel.catalog.client;

import com.flywheel.commons.constant.ResilienceConstants;
import com.flywheel.commons.model.country.Country;
import com.flywheel.commons.model.country.CountryList;
import com.flywheel.commons.model.currency.CurrencyExchangeRate;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import com.flywheel.commons.model.resource.asin.AsinListResourceModel;

import java.util.ArrayList;
import java.util.Collections;

/**
 * @author mhameed
 *
 */
@FeignClient(name = AdminServiceClient.FEIGN_CLIENT_NAME, url = "${service.fw.gateway.url}")
public interface AdminServiceClient {

	Logger LOGGER = LoggerFactory.getLogger(AdminServiceClient.class);

	String FEIGN_CLIENT_NAME = "admin-service";

	@RequestMapping(
		method = RequestMethod.GET,
		value = "/admin/segmentation/asin/all/{businessUnitUserId}",
		consumes = MediaType.APPLICATION_JSON_UTF8_VALUE
	)
	@CircuitBreaker(
			name = ResilienceConstants.RESILIENCE_FEIGN_CIRCUIT_BREAKER_INSTANCE_NAME,
			fallbackMethod = "getAsinsFallback"
	)
	@Retry(
			name = ResilienceConstants.RESILIENCE_FEIGN_RETRY_INSTANCE_NAME,
			fallbackMethod = "getAsinsFallback"
	)
	@RateLimiter(name = ResilienceConstants.RESILIENCE_FEIGN_RATE_LIMITER_INSTANCE_NAME)
	AsinListResourceModel getAsins(@PathVariable("businessUnitUserId") Long businessUnitUserId);

	@RequestMapping(
		method = RequestMethod.GET,
		value = "/admin/user/name/{id}",
		consumes = MediaType.APPLICATION_JSON_UTF8_VALUE
	)
	@CircuitBreaker(
			name = ResilienceConstants.RESILIENCE_FEIGN_CIRCUIT_BREAKER_INSTANCE_NAME,
			fallbackMethod = "getNameFallback"
	)
	@Retry(
			name = ResilienceConstants.RESILIENCE_FEIGN_RETRY_INSTANCE_NAME,
			fallbackMethod = "getNameFallback"
	)
	@RateLimiter(name = ResilienceConstants.RESILIENCE_FEIGN_RATE_LIMITER_INSTANCE_NAME)
	String getNameById(@PathVariable("id") Long id, @RequestHeader("Authorization") String token);

	@RequestMapping(
			method = RequestMethod.GET,
			value = "/admin/currency/exchange/{sourceCurrency}/{destinationCurrency}/{asOf}",
			consumes = MediaType.APPLICATION_JSON_UTF8_VALUE
	)
	@CircuitBreaker(
			name = ResilienceConstants.RESILIENCE_FEIGN_CIRCUIT_BREAKER_INSTANCE_NAME,
			fallbackMethod = "getExchangeRateFallback"
	)
	@Retry(
			name = ResilienceConstants.RESILIENCE_FEIGN_RETRY_INSTANCE_NAME,
			fallbackMethod = "getExchangeRateFallback"
	)
	@RateLimiter(name = ResilienceConstants.RESILIENCE_FEIGN_RATE_LIMITER_INSTANCE_NAME)
	CurrencyExchangeRate getExchangeRate(@PathVariable("sourceCurrency") String sourceCurrency,
										 @PathVariable("destinationCurrency") String destinationCurrency, @PathVariable("asOf") String asOf,
										 @RequestHeader("Authorization") String authToken);

	/**
	 * Retrieves list of active countries for the purpose of currency conversions
	 *
	 * @param authToken
	 * @return
	 */
	@RequestMapping(
			method = RequestMethod.GET,
			value = "/admin/country/all/currency/conversion",
			consumes = MediaType.APPLICATION_JSON_UTF8_VALUE
	)
	@CircuitBreaker(
			name = ResilienceConstants.RESILIENCE_FEIGN_CIRCUIT_BREAKER_INSTANCE_NAME,
			fallbackMethod = "getCountryListFallback"
	)
	@Retry(
			name = ResilienceConstants.RESILIENCE_FEIGN_RETRY_INSTANCE_NAME,
			fallbackMethod = "getCountryListFallback"
	)
	@RateLimiter(name = ResilienceConstants.RESILIENCE_FEIGN_RATE_LIMITER_INSTANCE_NAME)
	CountryList getCountryList(@RequestHeader("Authorization") String authToken);

	//////////////////////////////
	/// Fallback methods below ///
	//////////////////////////////

	default AsinListResourceModel getAsinsFallback(Long businessUnitUserId, Exception ex) {
		LOGGER.warn("/admin/segmentation/asin/all/{businessUnitUserId} falling back for businessUnitUserId {}", businessUnitUserId, ex);
		return new AsinListResourceModel(Collections.emptyList());
	}

	default String getNameFallback(Long id, String token, Exception ex) {
		LOGGER.warn("/admin/user/name/{id} falling back for id {}", id, ex);
		return StringUtils.EMPTY;
	}

	default CurrencyExchangeRate getExchangeRateFallback(String sourceCurrency, String destinationCurrency, String asOf, String authToken, Exception ex) {
		LOGGER.warn("/admin/currency/exchange/{sourceCurrency}/{destinationCurrency}/{asOf} failed for sourceCurrency {}, destinationCurrency {}, asOf {} - falling back", sourceCurrency, destinationCurrency, asOf, ex);
		throw new RuntimeException("FeignClient - /admin/currency/exchange/{sourceCurrency}/{destinationCurrency}/{asOf} failed");
	}

	default CountryList getCountryListFallback(String authToken, Exception ex) {
		LOGGER.warn("/admin/country/all/currency/conversion failed - falling back", ex);
		return CountryList.build(new ArrayList<Country>());
	}
}
