package com.flywheel.catalog.persistence.config;

import java.util.Properties;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * @author mhameed
 *
 */

@Configuration
@EnableTransactionManagement
@ComponentScan({ "com.flywheel.catalog.persistence", "com.flywheel.commons.entity" })
@EnableJpaRepositories(basePackages = "com.flywheel.catalog.persistence")
public class CatalogPersistenceJPAConfig {
	private final static Logger LOGGER = LoggerFactory.getLogger(CatalogPersistenceJPAConfig.class);

	//do not allow any Transactional query to run beyond 2 minutes
	private static final int defaultTransactionTimeoutSeconds = 120;

	//do not allow any jdbcTemplate query to execute beyond 2 minutes
	private static final int jdbcTemplateQueryTimeoutSeconds = 120;

	@Autowired
	private Environment env;

	public CatalogPersistenceJPAConfig() {
		super();
	}

	@Primary
	@Bean("entityManagerFactoryPrimary")
	public LocalContainerEntityManagerFactoryBean entityManagerFactoryPrimary(@Qualifier("mysqlPrimaryDS") final DataSource primaryDataSource) {

		LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
		em.setDataSource(primaryDataSource);
		em.setPersistenceUnitName("persistenceUnitFlywheelMaster");
		em.setPackagesToScan(new String[] { "com.flywheel.catalog.persistence.entity" });

		JpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
		em.setJpaVendorAdapter(vendorAdapter);
		em.setJpaProperties(additionalProperties());
		return em;
	}

	@Bean("entityManagerFactoryReplica")
	public LocalContainerEntityManagerFactoryBean entityManagerFactoryReplica() {

		LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
		em.setDataSource(mysqlReplicaDataSource());
		em.setPersistenceUnitName("persistenceUnitFlywheelReplica");
		em.setPackagesToScan(new String[] { "com.flywheel.catalog.persistence.entity" });

		JpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
		em.setJpaVendorAdapter(vendorAdapter);
		em.setJpaProperties(additionalProperties());
		return em;
	}

	/**
	 * PlatformTransactionManager Bean exclusive to RDS Writer Transaction management.
	 * NOTE: Each Transactional annotation in the code must specify the correct Transaction manager
	 * */
	@Bean("mySqlPrimaryTransactionManager")
	public PlatformTransactionManager mySqlPrimaryTransactionManager(@Qualifier("entityManagerFactoryPrimary") EntityManagerFactory emf) {
		JpaTransactionManager transactionManager = new JpaTransactionManager();
		transactionManager.setEntityManagerFactory(emf);
		transactionManager.setDefaultTimeout(defaultTransactionTimeoutSeconds);
		return transactionManager;
	}

	/**
	 * PlatformTransactionManager Bean exclusive to RDS Reader Transaction management.
	 * NOTE: Each Transactional annotation in the code must specify the correct Transaction manager
	 * */
	@Bean("mySqlReplicaTransactionManager")
	public PlatformTransactionManager mySqlReplicaTransactionManager(@Qualifier("entityManagerFactoryReplica") EntityManagerFactory emf) {
		JpaTransactionManager transactionManager = new JpaTransactionManager();
		transactionManager.setEntityManagerFactory(emf);
		transactionManager.setDefaultTimeout(defaultTransactionTimeoutSeconds);
		return transactionManager;
	}

	/**
	 * PlatformTransactionManager Bean exclusive to Redshift Transaction management
	 * NOTE: Each Transactional annotation in the code must specify the correct Transaction manager
	 * */
	@Bean("redshiftTransactionManager")
	public PlatformTransactionManager redshiftTransactionManager(@Qualifier("redshiftDS") DataSource dataSource) {
		DataSourceTransactionManager transactionManager = new DataSourceTransactionManager();
		transactionManager.setDataSource(dataSource);
		transactionManager.setDefaultTimeout(defaultTransactionTimeoutSeconds);
		return transactionManager;
	}

	@Bean
	public PersistenceExceptionTranslationPostProcessor exceptionTranslation() {
		return new PersistenceExceptionTranslationPostProcessor();
	}

	@Bean(name = "redshiftDS")
	public DataSource redshiftDataSource() {
		LOGGER.info("Creating redshiftDataSource(connectionTimeout = {}, minimumIdle = {}, maximumPoolSize = {}, idleTimeout = {}, maxLifetime = {})",
				env.getProperty("spring.redshift.hikari.connectionTimeout"),
				env.getProperty("spring.redshift.hikari.minimumIdle"),
				env.getProperty("spring.redshift.hikari.maximumPoolSize"),
				env.getProperty("spring.redshift.hikari.idleTimeout"),
				env.getProperty("spring.redshift.hikari.maxLifetime")
		);

		HikariConfig hikariConfig = new HikariConfig();
		hikariConfig.setPoolName("Redshift");
		hikariConfig.setDriverClassName(env.getProperty("spring.redshift.driverClassName"));
		hikariConfig.setJdbcUrl(env.getProperty("spring.redshift.jdbcUrl"));
		hikariConfig.setUsername(env.getProperty("spring.redshift.username"));
		hikariConfig.setPassword(env.getProperty("spring.redshift.password"));
		hikariConfig.setConnectionTimeout(env.getProperty("spring.redshift.hikari.connectionTimeout", Long.class));
		hikariConfig.setMinimumIdle(env.getProperty("spring.redshift.hikari.minimumIdle", int.class));
		hikariConfig.setMaximumPoolSize(env.getProperty("spring.redshift.hikari.maximumPoolSize", int.class));
		hikariConfig.setIdleTimeout(env.getProperty("spring.redshift.hikari.idleTimeout", Long.class));
		hikariConfig.setMaxLifetime(env.getProperty("spring.redshift.hikari.maxLifetime", Long.class));

		return new HikariDataSource(hikariConfig);

	}

	@Primary
	@Bean(name = "mysqlPrimaryDS")
	public DataSource mysqlPrimaryDataSource() {
		LOGGER.info("Creating mysqlPrimaryDataSource(connectionTimeout = {}, minimumIdle = {}, maximumPoolSize = {}, idleTimeout = {}, maxLifetime = {})",
				env.getProperty("spring.mysql.primary.hikari.connectionTimeout"),
				env.getProperty("spring.mysql.primary.hikari.minimumIdle"),
				env.getProperty("spring.mysql.primary.hikari.maximumPoolSize"),
				env.getProperty("spring.mysql.primary.hikari.idleTimeout"),
				env.getProperty("spring.mysql.primary.hikari.maxLifetime")
		);

		HikariConfig hikariConfig = new HikariConfig();
		hikariConfig.setPoolName("MySQLPrimary");
		hikariConfig.setDriverClassName(env.getProperty("spring.mysql.primary.driverClassName"));
		hikariConfig.setJdbcUrl(env.getProperty("spring.mysql.primary.jdbcUrl"));
		hikariConfig.setUsername(env.getProperty("spring.mysql.primary.username"));
		hikariConfig.setPassword(env.getProperty("spring.mysql.primary.password"));
		hikariConfig.setConnectionTimeout(env.getProperty("spring.mysql.primary.hikari.connectionTimeout", Long.class));
		hikariConfig.setMinimumIdle(env.getProperty("spring.mysql.primary.hikari.minimumIdle", int.class));
		hikariConfig.setMaximumPoolSize(env.getProperty("spring.mysql.primary.hikari.maximumPoolSize", int.class));
		hikariConfig.setIdleTimeout(env.getProperty("spring.mysql.primary.hikari.idleTimeout", Long.class));
		hikariConfig.setMaxLifetime(env.getProperty("spring.mysql.primary.hikari.maxLifetime", Long.class));
		hikariConfig.addDataSourceProperty("rewriteBatchedStatements", "true");

		LOGGER.info("Creating mysqlPrimaryDataSource()");
		return new HikariDataSource(hikariConfig);
	}

	@Bean(name = "mysqlReplicaDS")
	public DataSource mysqlReplicaDataSource() {
		LOGGER.info("Creating mysqlReplicaDataSource(connectionTimeout = {}, minimumIdle = {}, maximumPoolSize = {}, idleTimeout = {}, maxLifetime = {})",
				env.getProperty("spring.mysql.replica.hikari.connectionTimeout"),
				env.getProperty("spring.mysql.replica.hikari.minimumIdle"),
				env.getProperty("spring.mysql.replica.hikari.maximumPoolSize"),
				env.getProperty("spring.mysql.replica.hikari.idleTimeout"),
				env.getProperty("spring.mysql.replica.hikari.maxLifetime")
		);
		HikariConfig hikariConfig = new HikariConfig();
		hikariConfig.setPoolName("MySQLReplica");
		hikariConfig.setDriverClassName(env.getProperty("spring.mysql.replica.driverClassName"));
		hikariConfig.setJdbcUrl(env.getProperty("spring.mysql.replica.jdbcUrl"));
		hikariConfig.setUsername(env.getProperty("spring.mysql.replica.username"));
		hikariConfig.setPassword(env.getProperty("spring.mysql.replica.password"));
		hikariConfig.setConnectionTimeout(env.getProperty("spring.mysql.replica.hikari.connectionTimeout", Long.class));
		hikariConfig.setMinimumIdle(env.getProperty("spring.mysql.replica.hikari.minimumIdle", int.class));
		hikariConfig.setMaximumPoolSize(env.getProperty("spring.mysql.replica.hikari.maximumPoolSize", int.class));
		hikariConfig.setIdleTimeout(env.getProperty("spring.mysql.replica.hikari.idleTimeout", Long.class));
		hikariConfig.setMaxLifetime(env.getProperty("spring.mysql.replica.hikari.maxLifetime", Long.class));
		hikariConfig.addDataSourceProperty("rewriteBatchedStatements", "true");

		LOGGER.info("Creating mysqlPrimaryDataSource()");
		return new HikariDataSource(hikariConfig);
	}

	@Bean(name = "mysqlJdbcTemplatePrimary")
	public JdbcTemplate mysqlJdbcTemplatePrimary(@Qualifier("mysqlPrimaryDS") DataSource mysqlDS) {
		JdbcTemplate jdbcTemplate = new JdbcTemplate(mysqlDS);
		jdbcTemplate.setQueryTimeout(jdbcTemplateQueryTimeoutSeconds);
		return jdbcTemplate;
	}

	@Bean(name = "mysqlJdbcTemplateReplica")
	public JdbcTemplate mysqlJdbcTemplateReplica(@Qualifier("mysqlReplicaDS") DataSource mysqlDS) {
		JdbcTemplate jdbcTemplate = new JdbcTemplate(mysqlDS);
		jdbcTemplate.setQueryTimeout(jdbcTemplateQueryTimeoutSeconds);
		return jdbcTemplate;
	}

	@Bean(name = "redshiftJdbcTemplate")
	public JdbcTemplate redshiftJdbcTemplate(@Qualifier("redshiftDS") DataSource redshiftDS) {
		JdbcTemplate jdbcTemplate = new JdbcTemplate(redshiftDS);
		jdbcTemplate.setQueryTimeout(jdbcTemplateQueryTimeoutSeconds);
		return jdbcTemplate;
	}

	@Bean(name = "redshiftJdbcNamedTemplate")
	public NamedParameterJdbcTemplate redshiftJdbcNamedTemplate(@Qualifier("redshiftJdbcTemplate") JdbcTemplate jdbcTemplate) {
		return new NamedParameterJdbcTemplate(jdbcTemplate);
	}

	@Bean(name = "mysqlJdbcNamedTemplatePrimary")
	public NamedParameterJdbcTemplate mysqlJdbcNamedTemplatePrimary(@Qualifier("mysqlJdbcTemplatePrimary") JdbcTemplate jdbcTemplate) {
		return new NamedParameterJdbcTemplate(jdbcTemplate);
	}

	@Bean(name = "mysqlJdbcNamedTemplateReplica")
	public NamedParameterJdbcTemplate mysqlJdbcNamedTemplateReplica(@Qualifier("mysqlJdbcTemplateReplica") JdbcTemplate jdbcTemplate) {
		return new NamedParameterJdbcTemplate(jdbcTemplate);
	}

	protected Properties additionalProperties() {

		final Properties hibernateProperties = new Properties();
		hibernateProperties.setProperty("hibernate.hbm2ddl.auto", env.getProperty("hibernate.hbm2ddl.auto"));
		hibernateProperties.setProperty("hibernate.dialect", env.getProperty("hibernate.dialect"));
		hibernateProperties.setProperty("hibernate.cache.use_second_level_cache",
				env.getProperty("hibernate.cache.use_second_level_cache"));
		hibernateProperties.setProperty("hibernate.cache.use_query_cache",
				env.getProperty("hibernate.cache.use_query_cache"));
		hibernateProperties.setProperty("hibernate.query.plan_cache_max_size",
				env.getProperty("hibernate.query.plan_cache_max_size"));
		hibernateProperties.setProperty("hibernate.query.plan_parameter_metadata_max_size",
				env.getProperty("hibernate.query.plan_parameter_metadata_max_size"));
		hibernateProperties.setProperty("hibernate.query.in_clause_parameter_padding",
				env.getProperty("hibernate.query.in_clause_parameter_padding"));
		return hibernateProperties;
	}
}
