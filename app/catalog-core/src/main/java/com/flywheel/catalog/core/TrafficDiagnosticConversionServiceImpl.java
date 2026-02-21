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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.service.TrafficDiagnosticConversionService;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.message.FlywheelErrorMessages;


/**
 * @author z.shahid
 *
 */
@Service
public class TrafficDiagnosticConversionServiceImpl implements TrafficDiagnosticConversionService{

	private final static Logger LOGGER = LoggerFactory.getLogger(TrafficDiagnosticConversionServiceImpl.class);

	@Value("${lambda.traffic.diagnostic.conversion}")
	private String trafficDiagnosticConversionLambda;

	@Override
	public String getConvertedFileURL(String url) {
		
		ByteBuffer result = invokeLambda(trafficDiagnosticConversionLambda,
				String.format("{\"inputURL\":\"%s\"}", url));

		String fileUrl = StringUtils.EMPTY;
		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
		try {
			fileUrl = byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}
		
		return fileUrl;
	}
}
