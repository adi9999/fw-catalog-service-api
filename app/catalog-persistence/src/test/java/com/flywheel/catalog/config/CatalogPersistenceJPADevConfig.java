package com.flywheel.catalog.config;

import com.flywheel.catalog.persistence.config.CatalogPersistenceJPAConfig;
import com.flywheel.testutilities.db.SqlScriptRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

import java.util.Properties;

/**
 * @author mhameed
 *
 */

@Configuration
@PropertySource("dev.properties")
public class CatalogPersistenceJPADevConfig extends CatalogPersistenceJPAConfig {
	private final static Logger LOGGER = LoggerFactory.getLogger(CatalogPersistenceJPADevConfig.class);

	@Autowired
	private Environment env;

	public CatalogPersistenceJPADevConfig() {
		super();
		LOGGER.info("<ctor>");
	}

	@Bean
	public SqlScriptRunner sqlScriptRunner() {
		return new SqlScriptRunner();
	}

	protected Properties additionalProperties() {
		final Properties hibernateProperties = super.additionalProperties();

		hibernateProperties.setProperty("hibernate.default_schema", env.getProperty("hibernate.default_schema"));
		hibernateProperties.setProperty("hibernate.globally_quoted_identifiers", env.getProperty("hibernate.globally_quoted_identifiers"));

		return hibernateProperties;
	}
}
