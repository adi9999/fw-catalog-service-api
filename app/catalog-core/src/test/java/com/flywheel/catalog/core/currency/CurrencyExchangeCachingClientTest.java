package com.flywheel.catalog.core.currency;

import com.flywheel.catalog.client.AdminServiceClient;
import com.flywheel.catalog.commons.constants.RedisConstants;
import com.flywheel.commons.currency.CurrencyExchangeClient;
import com.flywheel.commons.model.country.Country;
import com.flywheel.commons.model.country.CountryList;
import com.flywheel.commons.model.currency.CurrencyExchangeRate;
import com.flywheel.commons.model.resource.asin.AsinListResourceModel;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.util.StringUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

@EnableCaching
@ContextConfiguration(classes = CurrencyExchangeCachingClientTest.Configuration.class)
public class CurrencyExchangeCachingClientTest extends AbstractTestNGSpringContextTests {

    public static class Configuration {
        private final static AtomicInteger serialNumber = new AtomicInteger(0);

        private static Integer restCallIndex = 0;

        @Bean(name = RedisConstants.REDIS_CURRENCY_CACHE_MANAGER)
        public CacheManager redisCountryCacheManager() {
            return Mockito.mock(RedisCacheManager.class);
        }

        @Bean(RedisConstants.REDIS_CACHE_KEY_GENERATOR)
        public KeyGenerator cacheKeyGenerator() {
            return (target, method, params) -> target.getClass().getSimpleName() + "_" + method.getName() + "_"
                    + StringUtils.arrayToDelimitedString(params, "_");
        }

        @Bean
        AdminServiceClient clientDelegate() {
            return new AdminServiceClient() {


                @Override
                public AsinListResourceModel getAsins(Long businessUnitUserId) {
                    return null;
                }

                @Override
                public String getNameById(Long id, String token) {
                    return null;
                }

                @Override
                public CurrencyExchangeRate getExchangeRate(String sourceCurrency, String destinationCurrency, String asOfString, String authToken) {
                    return new CurrencyExchangeRate(
                            sourceCurrency,
                            destinationCurrency,
                            asOfString == null ? LocalDateTime.from(Instant.now()) : LocalDateTime.from(DateTimeFormatter.ISO_DATE_TIME.parse(asOfString)),
                            serialNumber.getAndAdd(1) * 1.0);
                }

                @Override
                public CountryList getCountryList(String authToken) {

                    Country Country_ONE = new Country();
                    Country_ONE.setCountryId(10L);
                    Country_ONE.setCountryCode("US");
                    Country_ONE.setCurrencyCode("USD");

                    Country Country_TWO = new Country();
                    Country_TWO.setCountryId(20L);
                    Country_TWO.setCountryCode("CA");
                    Country_TWO.setCurrencyCode("CAD");

                    Country Country_THREE = new Country();
                    Country_THREE.setCountryId(30L);
                    if (restCallIndex == 0) {
                        restCallIndex++;
                        Country_THREE.setCountryCode("JP");
                        Country_THREE.setCurrencyCode("JPY");
                    } else {
                        Country_THREE.setCountryCode("UK");
                        Country_THREE.setCurrencyCode("GBP");
                    }

                    CountryList countryList = CountryList.build(Arrays.asList(Country_ONE, Country_TWO, Country_THREE));
                    return countryList;
                }
            };
        }

        @Bean
        CurrencyExchangeClient currencyExchangeClient() {
            return new CurrencyExchangeCachingClientImpl();
        }

    }

    @Autowired
    private CurrencyExchangeClient currencyExchangeClient;

    @Autowired
    @Qualifier(RedisConstants.REDIS_CURRENCY_CACHE_MANAGER)
    private CacheManager cacheManager;

    @Test
    public void testWithoutAsOf() throws InterruptedException {
        Cache cache = Mockito.mock(Cache.class);
        Cache.ValueWrapper valueWrapper = Mockito.mock(Cache.ValueWrapper.class);
        // Stubbing the cache to return null initially
        Mockito.when(cacheManager.getCache(Mockito.anyString())).thenReturn(cache);
        Mockito.when(cache.get(Mockito.anyString())).thenReturn(null);

        Assert.assertNotNull(currencyExchangeClient);
        CurrencyExchangeRate exchangeRateOne = currencyExchangeClient.getExchangeRate("USD", "AUD", "Auth_Token");
        Assert.assertNotNull(exchangeRateOne);

        Mockito.when(cache.get(Mockito.anyString())).thenReturn(valueWrapper);
        Mockito.when(valueWrapper.get()).thenReturn(exchangeRateOne);

        CurrencyExchangeRate exchangeRateTwo = currencyExchangeClient.getExchangeRate("USD", "AUD", "Auth_Token");
        Assert.assertNotNull(exchangeRateTwo);
        Assert.assertTrue(exchangeRateOne == exchangeRateTwo);      // references should be the same

        // Stubbing the cache to return null initially
        Mockito.when(cache.get(Mockito.anyString())).thenReturn(null);

        CurrencyExchangeRate exchangeRateThree = currencyExchangeClient.getExchangeRate("USD", "AUD", "Auth_Token");
        Assert.assertNotNull(exchangeRateThree);
        Assert.assertFalse(exchangeRateOne == exchangeRateThree);      // references should NOT be the same (but the values will be because the test is simple)
    }

    @Test
    public void testWithAsOf() throws InterruptedException {
        Cache cache = Mockito.mock(Cache.class);
        Cache.ValueWrapper valueWrapper = Mockito.mock(Cache.ValueWrapper.class);

        Mockito.when(cacheManager.getCache(Mockito.anyString())).thenReturn(cache);
        Mockito.when(cacheManager.getCache(Mockito.anyString()).get(Mockito.anyString()))
                .thenReturn(null);
        LocalDateTime now = LocalDateTime.now();

        Assert.assertNotNull(currencyExchangeClient);
        CurrencyExchangeRate exchangeRateOne = currencyExchangeClient.getExchangeRate("USD", "AUD", now, "Auth_Token");
        Assert.assertNotNull(exchangeRateOne);

        // Stubbing the cacheManager and valueWrapper behavior
        Mockito.when(cacheManager.getCache(Mockito.anyString())).thenReturn(cache);
        Mockito.when(cache.get(Mockito.anyString())).thenReturn(valueWrapper);
        Mockito.when(valueWrapper.get()).thenReturn(exchangeRateOne);

        CurrencyExchangeRate exchangeRateTwo = currencyExchangeClient.getExchangeRate("USD", "AUD", now, "Auth_Token");
        Assert.assertNotNull(exchangeRateTwo);
        Assert.assertTrue(exchangeRateOne == exchangeRateTwo);      // references should be the same

        Mockito.when(cacheManager.getCache(Mockito.anyString())).thenReturn(cache);
        Mockito.when(cacheManager.getCache(Mockito.anyString()).get(Mockito.anyString()))
                .thenReturn(null);

        CurrencyExchangeRate exchangeRateFour = currencyExchangeClient.getExchangeRate("USD", "AUD", now.minusSeconds(10L), "Auth_Token");
        Assert.assertNotNull(exchangeRateFour);
        Assert.assertFalse(exchangeRateOne == exchangeRateFour);      // references should NOT be the same


        CurrencyExchangeRate exchangeRateThree = currencyExchangeClient.getExchangeRate("USD", "AUD", now, "Auth_Token");
        Assert.assertNotNull(exchangeRateThree);
        Assert.assertFalse(exchangeRateOne == exchangeRateThree);      // references should NOT be the same (but the values will be because the test is simple)
    }

}