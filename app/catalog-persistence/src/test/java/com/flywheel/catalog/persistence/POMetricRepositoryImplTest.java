package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.poandinventorytracker.POMetricModel;
import com.flywheel.catalog.api.repository.POMetricRepository;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;


@ContextConfiguration(classes={POMetricRepositoryImplTest.TestConfiguration.class})
public class POMetricRepositoryImplTest extends AbstractTestNGSpringContextTests {

    @Autowired
    private POMetricRepository repository;

    @Test
    public void testPOMetrics() {
        POMetricModel m1 = new POMetricModel();
        m1.setMetric("metric 1");

        POMetricModel m2 = new POMetricModel();
        m2.setMetric("metric 2");

        List<POMetricModel> list = Arrays.asList(m1, m2);
        when(repository.findAll()).thenReturn(list);

        List<POMetricModel> metrics = repository.findAll();

        Assert.assertEquals(Boolean.TRUE.booleanValue(), metrics != null, "testPOMetrics failed!");
    }

    public static class TestConfiguration {
        @Bean
        public POMetricRepository repository() {
            POMetricRepository result = Mockito.mock(POMetricRepository.class);

            return result;
        }
    }
}
