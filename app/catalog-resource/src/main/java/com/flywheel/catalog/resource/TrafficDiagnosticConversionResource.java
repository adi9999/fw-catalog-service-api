package com.flywheel.catalog.resource;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.WebAsyncTask;

import com.flywheel.catalog.api.service.TrafficDiagnosticConversionService;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.business.AccessTokenException;
import com.flywheel.commons.filter.GrepsrFileConversionFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.security.FlywheelUserDetails;

/**
 * @author z.shahid
 *
 */
@RestController
@RequestMapping(TrafficDiagnosticConversionResource.RESOURCE_PATH)
public class TrafficDiagnosticConversionResource {

	public static final String RESOURCE_PATH = "/traffic/diagnostic/conversion";
	
	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	public ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;
	
	@Value("${webAsynchTask.TrafficDiagnosticConversionResource.getFileUrl.timeUnits: MINUTES}")
	private TimeUnit getFileUrlWebAsynchTimeUnits;

	@Value("${webAsynchTask.TrafficDiagnosticConversionResource.getFileUrl.timeout: 15}")
	private Long getFileUrlWebAsynchTimeout;

	@Autowired
	private TrafficDiagnosticConversionService trafficDiagnosticConversionService;

	@Value("${key.api.grepsr}")
	private String grepsrApiKey;


	/**
	 * Retrieves url of converted CSV file of given Traffic diagnostic excel file
	 * 
	 * @param filter
	 * @return
	 */
	@RequestMapping(method = RequestMethod.POST)
	public WebAsyncTask<String> exportKeywords(@RequestBody GrepsrFileConversionFilter filter,
											   @RequestHeader("X-API-KEY") String apiKey) {

		if (StringUtils.equals(grepsrApiKey, apiKey)) {

			Callable<String> callable = () -> {

				String fileUrl = trafficDiagnosticConversionService.getConvertedFileURL(filter.getInputURL());
				if (StringUtils.contains(fileUrl, "https://s3")) {
					return fileUrl;
				}
				return StringUtils.EMPTY;
			};

			return new WebAsyncTask<String>(
					getFileUrlWebAsynchTimeUnits.toMillis(getFileUrlWebAsynchTimeout),
					asynchWebConcurrentTaskExecutor, callable);
		} else {
			throw new AccessTokenException(HttpStatus.UNAUTHORIZED, ErrorCode.ACCESS_TOKEN_INVALID,
					FlywheelErrorMessages.ACCESS_TOKEN_INVALID);
		}
	}
}
