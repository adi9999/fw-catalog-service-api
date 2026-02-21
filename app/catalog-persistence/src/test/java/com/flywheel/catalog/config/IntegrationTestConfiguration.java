package com.flywheel.catalog.config;

import static com.flywheel.commons.aws.DynamoDBProxy.getDynamoDBClient;

import java.util.Map;
import java.util.Properties;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.document.DynamoDB;
import com.amazonaws.services.dynamodbv2.document.Item;
import com.amazonaws.services.dynamodbv2.document.Table;
import com.amazonaws.services.dynamodbv2.document.spec.GetItemSpec;

/**
 * Configuration that provides primary and replica DataSource and JDBCTemplate instances.
 * DB account and credentials are retrieved from Dynamo.
 * Dynamo account and credentials are hard-coded.
 */
@Configuration
@PropertySource("dev.properties")
public class IntegrationTestConfiguration {
    private static final Logger LOGGER = LoggerFactory.getLogger(IntegrationTestConfiguration.class);

    @Autowired
    private Environment env;

    @Autowired
    public String activeProfile;

    /**
     * This code is copied from AdvertisingPersistenceJPAConfig
     * @return
     */
    @Bean
    @Qualifier("dynamo")
    public Properties dynamoProperties() {
        LOGGER.info("dynamoProperties(), activeProfile = [{}]", activeProfile);

    	AmazonDynamoDB dynamoDBClient = getDynamoDBClient(activeProfile);
        LOGGER.info("dynamoProperties(), dynamoDBClient = [{}]", dynamoDBClient);
        DynamoDB dynamoDB = new DynamoDB(dynamoDBClient);
        LOGGER.info("dynamoProperties(), dynamoDB = [{}]", dynamoDB);
        Table tableConfs = dynamoDB.getTable("FLYWHEEL_CONFIGURATIONS");

        Item itemConfs = tableConfs.getItem(
                new GetItemSpec().withPrimaryKey("environment", activeProfile).withProjectionExpression("document"));

        Properties props = new Properties();
        Map<String, Object> mapMySql = (Map<String, Object>) itemConfs.getMap("document").get("mysql");
        if (mapMySql != null && mapMySql.size() > 0) {
            Map<String, Object> mapMySqlMaster = (Map<String, Object>) mapMySql.get("master");
            if (mapMySqlMaster != null && mapMySqlMaster.size() > 0) {
                props.put("MYSQL_DB_URL_PRIMARY", mapMySqlMaster.get("url"));
                props.put("MYSQL_DB_USER_PRIMARY", mapMySqlMaster.get("usr"));
                props.put("MYSQL_DB_PASSWORD_PRIMARY", mapMySqlMaster.get("pwd"));
            }
            Map<String, Object> mapMySqlReplica = (Map<String, Object>) mapMySql.get("replica");
            if (mapMySqlReplica != null && mapMySqlReplica.size() > 0) {
                props.put("MYSQL_DB_URL_REPLICA", mapMySqlReplica.get("url"));
                props.put("MYSQL_DB_USER_REPLICA", mapMySqlReplica.get("usr"));
                props.put("MYSQL_DB_PASSWORD_REPLICA", mapMySqlReplica.get("pwd"));
            }
        }

        Map<String, Object> mapRedshift = (Map<String, Object>) itemConfs.getMap("document").get("redshift");
        if (mapRedshift != null && mapRedshift.size() > 0) {
            props.put("REDSHIFT_DW_URL", mapRedshift.get("url"));
            props.put("REDSHIFT_DW_USER", mapRedshift.get("usr"));
            props.put("REDSHIFT_DW_PASSWORD", mapRedshift.get("pwd"));
        }

        Map<String, Object> mapAdvertising = (Map<String, Object>) itemConfs.getMap("document").get("advertising");
        if (mapAdvertising != null && mapAdvertising.size() > 0) {
            props.put("aws.s3.bucket.csvFiles", mapAdvertising.get("aws.s3.bucket.csvFiles"));
            props.put("aws.s3.bucket.appImages", mapAdvertising.get("aws.s3.bucket.appImages"));
        }

        Map<String, Object> mapAWS = (Map<String, Object>) itemConfs.getMap("document").get("aws");
        if (mapRedshift != null && mapRedshift.size() > 0) {
            props.put("aws.accessKey", mapAWS.get("accessKey"));
            props.put("aws.secretKey", mapAWS.get("secretKey"));
            props.put("aws.s3.endpointUrl", mapAWS.get("s3EndpointUrl"));
        }

        return props;
    }

    @Bean
    public PlatformTransactionManager transactionManager(final EntityManagerFactory emf) {

        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(emf);
        return transactionManager;
    }

    @Bean
    public PersistenceExceptionTranslationPostProcessor exceptionTranslation() {

        return new PersistenceExceptionTranslationPostProcessor();
    }

    @Primary
    @Bean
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

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactoryReplica(@Qualifier("mysqlReplicaDS") final DataSource replicaDataSource) {

        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(replicaDataSource);
        em.setPersistenceUnitName("persistenceUnitFlywheelReplica");
        em.setPackagesToScan(new String[] { "com.flywheel.catalog.persistence.entity" });

        JpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);
        em.setJpaProperties(additionalProperties());
        return em;
    }

    @Primary
    @Bean(name = "mysqlPrimaryDS")
    @Qualifier("mysqlPrimaryDS")
    public DataSource mysqlPrimaryDataSource(@Autowired final Properties dynamoProperties) {
        return DataSourceBuilder.create()
                .url(dynamoProperties.getProperty("MYSQL_DB_URL_PRIMARY"))
                .username(dynamoProperties.getProperty("MYSQL_DB_USER_PRIMARY"))
                .password(dynamoProperties.getProperty("MYSQL_DB_PASSWORD_PRIMARY"))
                .driverClassName("com.mysql.cj.jdbc.Driver")
                .build();
    }

    // for integration tests, which run within a single transaction that is NOT committed
    // and which may write (to the primary) and read (from the replica) MUST do so through
    // one connection to see the uncommitted writes
    @Bean(name = "mysqlReplicaDS")
    @Qualifier("mysqlReplicaDS")
    public DataSource mysqlReplicaDataSource(@Autowired final Properties dynamoProperties) {
        return mysqlPrimaryDataSource(dynamoProperties);
    }

    @Bean(name = "redshiftDS")
    @Qualifier("redshiftDS")
    public DataSource redshiftDataSource(@Autowired final Properties dynamoProperties) {
        return DataSourceBuilder.create()
                .url(dynamoProperties.getProperty("REDSHIFT_DW_URL"))
                .username(dynamoProperties.getProperty("REDSHIFT_DW_USER"))
                .password(dynamoProperties.getProperty("REDSHIFT_DW_PASSWORD"))
                .driverClassName("com.amazon.redshift.jdbc42.Driver")
                .build();
    }

    @Bean(name = "mysqlJdbcTemplatePrimary")
    public JdbcTemplate mysqlJdbcTemplatePrimary(@Qualifier("mysqlPrimaryDS") DataSource mysqlDS) {
        return new JdbcTemplate(mysqlDS);
    }

    @Bean(name = "mysqlJdbcTemplateReplica")
    public JdbcTemplate mysqlJdbcTemplateReplica(@Qualifier("mysqlReplicaDS") DataSource mysqlDS) {
        return new JdbcTemplate(mysqlDS);
    }

    @Bean(name = "redshiftJdbcTemplate")
    public JdbcTemplate redshiftJdbcTemplate(@Qualifier("redshiftDS") DataSource redshiftDS) {
        return new JdbcTemplate(redshiftDS);
    }

    protected Properties additionalProperties() {

        final Properties hibernateProperties = new Properties();
        hibernateProperties.setProperty("hibernate.hbm2ddl.auto", env.getProperty("hibernate.hbm2ddl.auto"));
        hibernateProperties.setProperty("hibernate.dialect", env.getProperty("hibernate.dialect"));
        hibernateProperties.setProperty("hibernate.cache.use_second_level_cache",
                env.getProperty("hibernate.cache.use_second_level_cache"));
        hibernateProperties.setProperty("hibernate.cache.use_query_cache",
                env.getProperty("hibernate.cache.use_query_cache"));
        return hibernateProperties;
    }

}
