package com.flywheel.catalog.core.country;

import com.flywheel.catalog.client.AdminServiceClient;
import com.flywheel.catalog.commons.constants.RedisConstants;
import com.flywheel.commons.country.CountryClient;
import com.flywheel.commons.model.country.CountryList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;

/**
 * @author mhameed
 */
@Component
public class CountryCachingClientImpl implements CountryClient {

    private final static Logger LOGGER = LoggerFactory.getLogger(CountryCachingClientImpl.class);

    @Autowired
    private AdminServiceClient clientDelegate;

    @Override
    @Cacheable(value = RedisConstants.CACHE_COUNTRY, cacheManager = RedisConstants.REDIS_COUNTRY_CACHE_MANAGER, keyGenerator = RedisConstants.REDIS_CACHE_KEY_GENERATOR)
    public CountryList getCountryList(@NotNull final String authToken) {

        CountryList countryList = null;
        if (clientDelegate != null) {
            LOGGER.debug("getCountryList() acquiring list of countries from remote service");
            countryList = clientDelegate.getCountryList(authToken);
            LOGGER.debug("getExchangeRate() acquired list of countries from remote service with size {}", countryList.getCountries().size());
        } else {
            LOGGER.warn("No CountryRestClient available, unable to provide list of countries.");
        }

        return countryList;
    }
}
