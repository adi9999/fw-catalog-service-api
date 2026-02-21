package com.flywheel.catalog;

import com.flywheel.commons.application.ContextCopyingDecorator;
import com.flywheel.commons.concurrency.ManageableThreadPoolTaskExecutor;
import com.flywheel.commons.context.CorrelationContextFilter;
import com.flywheel.commons.context.TransactionContextFilter;
import com.flywheel.commons.security.FlywheelUserInfoTokenServices;
import com.google.common.base.Predicate;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.actuate.autoconfigure.endpoint.web.CorsEndpointProperties;
import org.springframework.boot.actuate.autoconfigure.endpoint.web.WebEndpointProperties;
import org.springframework.boot.actuate.autoconfigure.web.server.ManagementPortType;
import org.springframework.boot.actuate.endpoint.ExposableEndpoint;
import org.springframework.boot.actuate.endpoint.web.*;
import org.springframework.boot.actuate.endpoint.web.annotation.ControllerEndpointsSupplier;
import org.springframework.boot.actuate.endpoint.web.annotation.ServletEndpointsSupplier;
import org.springframework.boot.actuate.endpoint.web.servlet.WebMvcEndpointHandlerMapping;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.oauth2.resource.ResourceServerProperties;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.*;
import org.springframework.core.Ordered;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableOAuth2Client;
import org.springframework.security.oauth2.provider.token.ResourceServerTokenServices;
import org.springframework.security.web.context.AbstractSecurityWebApplicationInitializer;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextListener;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

import javax.annotation.PostConstruct;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;

/**
 * @author mhameed
 *
 */
@SpringBootApplication(scanBasePackages = { "com.flywheel.catalog", "com.flywheel.commons" })
@EnableEurekaClient
@EnableOAuth2Client
@EnableFeignClients(clients = {com.flywheel.catalog.client.AdminServiceClient.class})
@EnableAsync
@EnableCaching
@EnableScheduling
@EnableGlobalMethodSecurity(prePostEnabled = true)
@EnableConfigurationProperties
@Configuration
@EnableRedisRepositories(basePackages = "com.flywheel.catalog.persistence.redis")
@EnableSchedulerLock(defaultLockAtMostFor = "10m")
public class CatalogApplication extends SpringBootServletInitializer implements AsyncConfigurer  {

	// The List of Patterns that match the URL patterns of endpoints for which
	// OpenAPI documentation should NOT be produced. This List should include endpints that are NOT
	// business functionality (i.e. health checks)
	public static final List<Pattern> DOCUMENTATION_EXCLUDE_API_PATHS = Collections.unmodifiableList(Arrays.asList(
			Pattern.compile("/actuator.*"),
			Pattern.compile("/health"),
			Pattern.compile("/readiness"),
			Pattern.compile("/error")
	));

	// the instance logger
	private final Logger LOGGER = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private ResourceServerProperties sso;

	@Value("${security.oauth2.auth0.clientId}")
	private String auth0ClientId;

	@Value("${security.oauth2.auth0.accessTokenUrl}")
	private String auth0userInfoUrl;

	@Value("${security.oauth2.resource.userContextByAuthIdUri}")
	private String userContextByAuthIdUri;

	@Value("${security.oauth2.resource.mapUserInfoUri}")
	private String mapUserInfoUri;


	// default to 20 threads if configuration is not specified
	@Value("${asynchWebConcurrentTaskExecutor.threadCount: 20}")
	private int asynchWebConcurrentTaskExecutorThreadCount = 20;

	// default to 20 tasks in the queue if configuration is not specified
	@Value("${asynchWebConcurrentTaskExecutor.queueSize: 20}")
	private int asynchWebConcurrentTaskExecutorQueueSize = 20;

	// create asynch threads in this group to make the thread pool trackable
	private final ThreadGroup asynchWebConcurrentTaskExecutorThreadGroup = new ThreadGroup(
			"asynchWebConcurrentTaskExecutor");

	// make the ConcurrentTaskExecutor instance available for local usage
	@Autowired
	@Lazy
	@Qualifier("asynchWebConcurrentTaskExecutor")
	private ConcurrentTaskExecutor concurrentTaskExecutor;

	/**
	 * Add a CorrelationContextFilter instance to the filter chain. This will
	 * extract the correlation and auth header fields and put them into the MDC
	 * context.
	 *
	 * @return FilterRegistrationBean with a CorrelationContextFilter instance
	 */
	@Bean
	public FilterRegistrationBean<CorrelationContextFilter> correlationContextFilter() {
		FilterRegistrationBean<CorrelationContextFilter> registrationBean = new FilterRegistrationBean<CorrelationContextFilter>();
		registrationBean.setFilter(new CorrelationContextFilter());
		registrationBean.addUrlPatterns("/*");
		registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE + 100);
		return registrationBean;
	}

	/**
	 * Add a UserContextFilter instance to the filter chain. This will extract the
	 * business unit IDs header field, validate them, and make them available
	 * through a ThreadLocal.
	 *
	 * @return FilterRegistrationBean with a UserContextFilter instance
	 */
	@Bean
	public FilterRegistrationBean<TransactionContextFilter> userContextFilter() {
		FilterRegistrationBean<TransactionContextFilter> registrationBean = new FilterRegistrationBean<TransactionContextFilter>();
		registrationBean.setFilter(new TransactionContextFilter());
		registrationBean.addUrlPatterns("/*");
		registrationBean.setOrder(Ordered.LOWEST_PRECEDENCE);
		return registrationBean;
	}

	@Override
	public Executor getAsyncExecutor() {
		return this.concurrentTaskExecutor;
	}

	/**
	 * Force the order of the security filter to the middle of the chain. Any
	 * filters with a higher precedence (negative numbers) will occur without the
	 * security context set, any filters with a lower precedence (positove numbers)
	 * will occur with the security context set.
	 *
	 * @param securityFilter
	 * @return
	 */
	@Bean
	public FilterRegistrationBean<Filter> securityFilterChain(
			@Qualifier(AbstractSecurityWebApplicationInitializer.DEFAULT_FILTER_NAME) Filter securityFilter) {
		FilterRegistrationBean<Filter> registration = new FilterRegistrationBean<Filter>(securityFilter);
		registration.setOrder(0);
		registration.setName(AbstractSecurityWebApplicationInitializer.DEFAULT_FILTER_NAME);
		return registration;
	}

	/**
	 * An instance of the Docket bean is the central point for OpenAPI generation
	 * configuration.
	 * Note that OpenAPI does not run in FILA or SPILA so as to make probing
	 * endpoints more difficult.
	 * @return
	 */
	@Bean
	@Profile("local,dev,qa")
	public Docket api() {
		return new Docket(DocumentationType.OAS_30)
				.forCodeGeneration(true)
				.select()
				.apis(RequestHandlerSelectors.any())
				.paths(new Predicate<String>() {
					@Override
					public boolean apply(final String path) {
						boolean result =
								DOCUMENTATION_EXCLUDE_API_PATHS.stream()
										.filter(apiPattern -> apiPattern.matcher(path).matches())
										.findFirst()
										.orElse(null)
										== null;
						LOGGER.info("Evaluating path {} for inclusion in OpenAPI documentation, result is {}", path, result);
						return result;
					}
				})
				.build();
	}

	// set the default TimeZone to UTC
	@PostConstruct
	void started() {

		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
		LOGGER.info("started, userContextByAuthIdUri = [{}]", userContextByAuthIdUri);
	}

	@Bean
	@Primary
	public ResourceServerTokenServices tokenServices() {
		return new FlywheelUserInfoTokenServices(sso.getUserInfoUri(), sso.getClientId(), auth0userInfoUrl, auth0ClientId, userContextByAuthIdUri, mapUserInfoUri);
	}

	@Bean
	public RequestContextListener requestContextListener() {
		return new RequestContextListener();
	}

	@Bean
	public CorsFilter corsFilter() {

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		CorsConfiguration config = new CorsConfiguration();
		config.setAllowCredentials(true);
		config.addAllowedOriginPattern("*");
		config.addAllowedHeader("*");
		config.addAllowedMethod("*");
		source.registerCorsConfiguration("/**", config);
		return new CorsFilter(source) {
			private Logger LOGGER = LoggerFactory.getLogger(this.getClass());

			@Override
			protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
					throws ServletException, IOException {
				LOGGER.info("CorsFilter.doFilterInternal({} {}, {}, {})", request.getMethod(), request.getPathInfo(), response.getStatus(), filterChain);
				super.doFilterInternal(request, response, filterChain);
			}
		};
	}

	/**
	 * Create a ConcurrentTaskExecutor that we'll use for the AsynchWeb responses.
	 *
	 * @return a ConcurrentTaskExecutor instance, intended for use by the AsynchWeb
	 *         responses.
	 */
	@Bean
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor(@Autowired @Qualifier("asynchWebThreadPoolTaskExecutor") ManageableThreadPoolTaskExecutor taskExecutor) {
		return new ConcurrentTaskExecutor(taskExecutor);
	}

	/**
	 * Create and expose this Bean to allow monitoring through JMX
	 */
	@Bean
	@Qualifier("asynchWebThreadPoolTaskExecutor")
	public ManageableThreadPoolTaskExecutor asynchWebThreadPoolTaskExecutor() {
		LOGGER.info("Starting ManageableThreadPoolTaskExecutor with {} threads and a queue size of {}",
				asynchWebConcurrentTaskExecutorThreadCount, asynchWebConcurrentTaskExecutorQueueSize);

		ManageableThreadPoolTaskExecutor tptx = new ManageableThreadPoolTaskExecutor();
		tptx.setQueueCapacity(asynchWebConcurrentTaskExecutorQueueSize);
		tptx.setCorePoolSize(asynchWebConcurrentTaskExecutorThreadCount);
		tptx.setMaxPoolSize(asynchWebConcurrentTaskExecutorThreadCount);
		tptx.setThreadFactory(
				// Include a ThreadFactory implementation so we can name the threads and thereby
				// make debugging easier. Note also that a really large serial number in the
				// thread name indicates lots of exceptions are killing Thread instances.
				new ThreadFactory() {
					private final AtomicInteger serialNumber = new AtomicInteger(0);

					@Override
					public Thread newThread(Runnable r) {
						final String threadName = "asynchWebConcurrentTaskExecutor-" + serialNumber.getAndIncrement();
						LOGGER.info("Starting thread {}", threadName);
						return new Thread(asynchWebConcurrentTaskExecutorThreadGroup, r, threadName);
					}
				});

		LOGGER.info("Setting task decorator for asynchWebThreadPoolTaskExecutor");
		tptx.setTaskDecorator(new ContextCopyingDecorator());

		tptx.initialize();
		LOGGER.info("ManageableThreadPoolTaskExecutor initialized");

		return tptx;
	}

	public static void main(String[] args) throws Exception {
		SpringApplication application = new SpringApplication();
		application.addListeners(new CatalogPropertiesListener());
		application.setSources(new HashSet<>(Arrays.asList(CatalogApplication.class.getName())));
		application.run(args);
	}

	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		LOGGER.info("env.SPRING_PROFILES_ACTIVE = {}", System.getenv("SPRING_PROFILES_ACTIVE"));

		application = application.listeners(new CatalogPropertiesListener());
		SpringApplicationBuilder result = application.sources(CatalogApplication.class);

		return result;
	}

	@Bean
	public WebMvcEndpointHandlerMapping webEndpointServletHandlerMapping(WebEndpointsSupplier webEndpointsSupplier, ServletEndpointsSupplier servletEndpointsSupplier, ControllerEndpointsSupplier controllerEndpointsSupplier, EndpointMediaTypes endpointMediaTypes, CorsEndpointProperties corsProperties, WebEndpointProperties webEndpointProperties, Environment environment) {

		List<ExposableEndpoint<?>> allEndpoints = new ArrayList();
		Collection<ExposableWebEndpoint> webEndpoints = webEndpointsSupplier.getEndpoints();
		allEndpoints.addAll(webEndpoints);
		allEndpoints.addAll(servletEndpointsSupplier.getEndpoints());
		allEndpoints.addAll(controllerEndpointsSupplier.getEndpoints());
		String basePath = webEndpointProperties.getBasePath();
		EndpointMapping endpointMapping = new EndpointMapping(basePath);
		boolean shouldRegisterLinksMapping = this.shouldRegisterLinksMapping(webEndpointProperties, environment, basePath);
		return new WebMvcEndpointHandlerMapping(endpointMapping, webEndpoints, endpointMediaTypes, corsProperties.toCorsConfiguration(), new EndpointLinksResolver(allEndpoints, basePath), shouldRegisterLinksMapping, null);
	}

	private boolean shouldRegisterLinksMapping(WebEndpointProperties webEndpointProperties, Environment environment, String basePath) {
		return webEndpointProperties.getDiscovery().isEnabled() && (StringUtils.hasText(basePath) || ManagementPortType.get(environment).equals(ManagementPortType.DIFFERENT));
	}

}
