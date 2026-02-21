package com.flywheel.catalog.core.country;

import com.flywheel.catalog.client.AdminServiceClient;
import com.flywheel.catalog.commons.constants.RedisConstants;
import com.flywheel.commons.country.CountryClient;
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
import org.springframework.context.annotation.Primary;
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

/**
 * @author mhameed
 */
@EnableCaching
@ContextConfiguration(classes = CountryCachingClientImplTest.Configuration.class)
public class CountryCachingClientImplTest extends AbstractTestNGSpringContextTests {


    public static class Configuration {

        private final static AtomicInteger serialNumber = new AtomicInteger(0);

        private static Integer restCallIndex = 0;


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
        CountryClient countryClient() {
            return new CountryCachingClientImpl();
        }

        @Bean(name = RedisConstants.REDIS_COUNTRY_CACHE_MANAGER)
        @Primary
        public CacheManager redisCountryCacheManager() {
            return Mockito.mock(RedisCacheManager.class);
        }

        @Bean(RedisConstants.REDIS_CACHE_KEY_GENERATOR)
        public KeyGenerator cacheKeyGenerator() {
            return (target, method, params) -> target.getClass().getSimpleName() + "_" + method.getName() + "_"
                    + StringUtils.arrayToDelimitedString(params, "_");
        }
    }

    @Autowired
    private CountryClient countryClient;

    @Autowired
    @Qualifier(RedisConstants.REDIS_COUNTRY_CACHE_MANAGER)
    private CacheManager cacheManager;


    @Test
    public void testCountryCache() throws InterruptedException {
        Cache cache = Mockito.mock(Cache.class);
        Cache.ValueWrapper valueWrapper = Mockito.mock(Cache.ValueWrapper.class);

        Mockito.when(cacheManager.getCache(Mockito.anyString())).thenReturn(cache);
        Mockito.when(cacheManager.getCache(Mockito.anyString()).get(Mockito.anyString()))
                .thenReturn(null);

        Assert.assertNotNull(countryClient);
        CountryList countryListOne = countryClient.getCountryList("Auth_Token");
        Assert.assertNotNull(countryListOne);

        // Stubbing the cacheManager and valueWrapper behavior
        Mockito.when(cacheManager.getCache(Mockito.anyString())).thenReturn(cache);
        Mockito.when(cache.get(Mockito.anyString())).thenReturn(valueWrapper);
        Mockito.when(valueWrapper.get()).thenReturn(countryListOne);

        CountryList countryListTwo = countryClient.getCountryList("Auth_Token");
        Assert.assertNotNull(countryListTwo);
        Assert.assertTrue(countryListOne.getCountries().containsAll(countryListTwo.getCountries()));

        Mockito.when(cacheManager.getCache(Mockito.anyString())).thenReturn(cache);
        Mockito.when(cacheManager.getCache(Mockito.anyString()).get(Mockito.anyString()))
                .thenReturn(null);

        CountryList countryListThree = countryClient.getCountryList("Auth_Token");
        Assert.assertNotNull(countryListThree);
        Assert.assertFalse(countryListOne.getCountries().containsAll(countryListThree.getCountries()));
    }

}