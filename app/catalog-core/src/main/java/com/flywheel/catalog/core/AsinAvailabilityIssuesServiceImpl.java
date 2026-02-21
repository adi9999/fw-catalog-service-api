package com.flywheel.catalog.core;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.model.asinavailability.AsinAvailabilityPriceModel;
import com.flywheel.catalog.api.repository.AsinAvailabilityIssuesRepository;
import com.flywheel.catalog.api.service.AsinAvailabilityIssuesService;
import com.flywheel.commons.datatype.Order;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.dbquery.CatalogDBQuery;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.filter.PagingAttributes;
import com.flywheel.commons.message.FlywheelErrorMessages;


/**
 * @author z.shahid
 *
 */
@Service
public class AsinAvailabilityIssuesServiceImpl implements AsinAvailabilityIssuesService {

	private final static Logger LOGGER = LoggerFactory.getLogger(AsinAvailabilityIssuesServiceImpl.class);

	@Value("${lambda.export.asin.availability.issues}")
	private String exportAsinAvailabilityIssuesLambda;

	@Autowired
	private AsinAvailabilityIssuesRepository reporsitory;

	@Override
	public PaginationList<AsinAvailabilityPriceModel> getAsinAvailabilityIssues(ChangeReportFilter filter) {

		return reporsitory.getAsinAvaiabilityIssues(filter);

	}

	@Override
	public String exportAsinAvailabilityIssues(ChangeReportFilter changeReportFilter) {

		ObjectMapper objectMapper = new ObjectMapper();
		String requestJson = "";
		try {
			requestJson = objectMapper.writeValueAsString(changeReportFilter);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		ByteBuffer result = invokeLambda(exportAsinAvailabilityIssuesLambda,
				requestJson);

		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
		String fileUrl = StringUtils.EMPTY;
		try {
			fileUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8);
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}
		return fileUrl;

	}

}
