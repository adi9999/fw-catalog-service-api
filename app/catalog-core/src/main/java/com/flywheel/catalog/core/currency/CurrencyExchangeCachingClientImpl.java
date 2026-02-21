package com.flywheel.catalog.core.currency;

import com.flywheel.catalog.client.AdminServiceClient;
import com.flywheel.catalog.commons.constants.RedisConstants;
import com.flywheel.commons.currency.CurrencyExchangeClient;
import com.flywheel.commons.model.PropertyPatterns;
import com.flywheel.commons.model.currency.CurrencyExchangeRate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Past;
import javax.validation.constraints.Pattern;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * @author mhameed
 */
@Component
public class CurrencyExchangeCachingClientImpl implements CurrencyExchangeClient {

    private final static Logger LOGGER = LoggerFactory.getLogger(CurrencyExchangeCachingClientImpl.class);

    @Autowired
    private AdminServiceClient clientDelegate;

    /**
     * Use this form to get the exchange rate for within a day of now.
     * This form will cache its result locally and will return the cached value.
     * The cache key includes the source and destination currency symbols.
     * if it is available. Cache elements are evicted after one hour.
     *
     * @param sourceCurrency
     * @param destinationCurrency
     * @param authToken
     * @return
     */
    @Override
    @Cacheable(value = RedisConstants.CACHE_CURRENCY_EXCHANGE, cacheManager = RedisConstants.REDIS_CURRENCY_CACHE_MANAGER, keyGenerator = RedisConstants.REDIS_CACHE_KEY_GENERATOR)
    public CurrencyExchangeRate getExchangeRate(
            @NotNull @Pattern(regexp = PropertyPatterns.CURRENCY_CODE_REGEX) final String sourceCurrency,
            @NotNull @Pattern(regexp = PropertyPatterns.CURRENCY_CODE_REGEX) final String destinationCurrency,
            @NotNull final String authToken
    ) {

        CurrencyExchangeRate result = null;
        if (clientDelegate != null) {

            final String asOfString = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME.withZone(ZoneId.of("UTC")));

            LOGGER.debug("getExchangeRate({}, {}) acquiring exchange rate from remote service", sourceCurrency, destinationCurrency);
            result = clientDelegate.getExchangeRate(sourceCurrency, destinationCurrency, asOfString, authToken);
            LOGGER.debug("getExchangeRate({}, {}) acquired exchange rate {} from remote service", sourceCurrency, destinationCurrency, result);
        } else {
            LOGGER.warn("No CurrencyExchangeRestClient available, unable to provide an exchange rate.");
        }

        return result;
    }

    /**
     * Use this form to get the exchange rate for within a day of the given instant
     * This form will cache its result locally and will return the cached value.
     * The cache key includes the source and destination currency symbols and the asOf instant.
     * if it is available. Cache elements are evicted after one hour.
     *
     * @param sourceCurrency
     * @param destinationCurrency
     * @param asOf
     * @return
     */
    @Override
    @Cacheable(value = RedisConstants.CACHE_CURRENCY_EXCHANGE, cacheManager = RedisConstants.REDIS_CURRENCY_CACHE_MANAGER, keyGenerator = RedisConstants.REDIS_CACHE_KEY_GENERATOR)
    public CurrencyExchangeRate getExchangeRate(
            @NotNull @Pattern(regexp = PropertyPatterns.CURRENCY_CODE_REGEX) final String sourceCurrency,
            @NotNull @Pattern(regexp = PropertyPatterns.CURRENCY_CODE_REGEX) final String destinationCurrency,
            @NotNull @Past final LocalDateTime asOf,
            @NotNull final String authToken
    ) {

        CurrencyExchangeRate result = null;
        if (clientDelegate != null) {
            final String asOfString = asOf.format(DateTimeFormatter.ISO_DATE_TIME.withZone(ZoneId.of("UTC")));
            result = clientDelegate.getExchangeRate(sourceCurrency, destinationCurrency, asOfString, authToken);
        }

        return result;
    }

}
