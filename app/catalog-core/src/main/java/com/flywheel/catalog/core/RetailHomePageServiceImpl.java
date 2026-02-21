/**
 * 
 */
package com.flywheel.catalog.core;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.model.retailhomepage.RetailHomePageModel;
import com.flywheel.catalog.api.repository.RetailHomePageRepository;
import com.flywheel.catalog.api.service.RetailHomePageService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.dbquery.RetailHomePageDBQuery;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.RetailHomePageFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;

/**
 * @author fmushtaq
 *
 */
@Service
public class RetailHomePageServiceImpl implements RetailHomePageService {

	private final static Logger LOGGER = LoggerFactory.getLogger(RetailHomePageServiceImpl.class);

	@Autowired
	private RetailHomePageRepository homePageRepository;
	
	@Value("${aws.accessKey}")
	private String accessKey;

	@Value("${aws.secretKey}")
	private String secretKey;

	@Value("${aws.s3.endpointUrl}")
	private String endpointUrl;

	@Value("${aws.s3.bucket.csvFiles}")
	private String bucketName;
	
	@Value("${lambda.export.retail.home.page}")
	private String exportRetailHomePageFunction;

	@Override
	public PaginationList<RetailHomePageModel> getHomePageData(RetailHomePageFilter filter) {
		return homePageRepository.getRetailHomePageData(filter);
	}

	@Override
	public String exportRetailHomePage(RetailHomePageFilter filter) {
		
		filter.getPagingAttributes().setPage(1);
		filter.getPagingAttributes().setPageSize(Integer.MAX_VALUE);

		String query = getQuery(filter);

		query = StringUtils.replace(query, "\"", "\\\"");
		
		query = filter.getShowCogs().toString() +  "!@#$%" + filter.getClientCategory().toString() +  "!@#$%" + filter.getClientAccountType().toString() + "!@#$%" + query;

		String fileUrl = invokingLambda(query);

		return fileUrl;
	}

	public String invokingLambda(String query)
	{
		ByteBuffer result = invokeLambda(exportRetailHomePageFunction, String.format("{\"query\":\"%s\"}", query));
		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
		String fileUrl = StringUtils.EMPTY;
		try {
			fileUrl = byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}

		return fileUrl;
	}
	public String getQuery(RetailHomePageFilter filter)
	{
		String query = RetailHomePageDBQuery.homePageQuery(filter).replaceAll("\n", "").replaceAll("\r", "")
				.replaceAll("\t", "");
		return query;
	}

	@Override
	public String fetchMaxDate(RetailHomePageFilter filter) {
		return homePageRepository.fetchMaxDate(filter);
	}

}
