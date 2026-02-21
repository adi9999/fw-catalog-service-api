package com.flywheel.catalog;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.config.annotation.web.configuration.EnableResourceServer;
import org.springframework.security.oauth2.config.annotation.web.configuration.ResourceServerConfigurerAdapter;
import org.springframework.security.web.authentication.logout.LogoutFilter;

import com.flywheel.commons.security.filter.FlywheelExceptionHandlerFilter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;
import org.springframework.web.filter.RequestContextFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * @author mhameed
 *
 */
@Configuration
@EnableResourceServer
public class CatalogResourceServerConfigurerAdapter extends ResourceServerConfigurerAdapter {

	private final HandlerExceptionResolver exceptionResolver;

    public CatalogResourceServerConfigurerAdapter(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) {
        this.exceptionResolver = exceptionResolver;
    }

    @Override
	public void configure(HttpSecurity http) throws Exception {
		final RequestContextFilter requestContextFilter = new RequestContextFilter();
		requestContextFilter.setThreadContextInheritable(true);

		String[] antMatchers = {
				"/swagger*/**",
				"/configuration/**",
				"/webjars/**",
				"/actuator/**"
		};

		http.authorizeRequests()
				.antMatchers(antMatchers).permitAll()
				.antMatchers(HttpMethod.GET, "/v3/api-docs").permitAll()		// allow access to the OpenAPI Documentation for everyone
				.antMatchers(HttpMethod.OPTIONS).permitAll()
				.antMatchers(HttpMethod.POST,"/seller/api").permitAll()
				.antMatchers("/traffic/diagnostic/conversion").permitAll()
				.antMatchers(HttpMethod.GET, "/health").permitAll()	// allow the health check to be permitted with authentication
				.antMatchers(HttpMethod.GET, "/api/sample").permitAll()
				.anyRequest().authenticated()
				.and()
				.addFilterBefore(new FlywheelExceptionHandlerFilter(exceptionResolver), LogoutFilter.class)
				.addFilterBefore(requestContextFilter, FlywheelExceptionHandlerFilter.class);

		// default security header settings
		http.headers().contentTypeOptions().and().xssProtection().and().frameOptions().deny();
		// custom security header settings
		http.headers().contentSecurityPolicy("default-src 'self'");
		http.headers().referrerPolicy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER);

		http.headers()
				.httpStrictTransportSecurity()
				.requestMatcher(AnyRequestMatcher.INSTANCE)
				.includeSubDomains(true)
				.maxAgeInSeconds(31536000);

		//Ask spring-security to never create or use a session and always ensure a STATELESS implementation
		http.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
	}
}
