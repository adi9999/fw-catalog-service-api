/**
 * 
 */
package com.flywheel.catalog.core;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.List;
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

import com.flywheel.catalog.api.model.availabilitybuybox.ASINHealthWidgetModel;
import com.flywheel.catalog.api.model.availabilitybuybox.ASINLevelCommentModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityHealthModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityStatusPanelModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityTrendModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityWidgetModel;
import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxOwnershipTrendModel;
import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxOwnershipWidgetModel;
import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxWinnersModel;
import com.flywheel.catalog.api.repository.AvailabilityBuyBoxRepository;
import com.flywheel.catalog.api.service.AvailabilityBuyBoxService;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;

/**
 * @author fmushtaq
 *
 */
@Service
public class AvailabilityBuyBoxServiceImpl implements AvailabilityBuyBoxService {

	private final static Logger LOGGER = LoggerFactory.getLogger(AvailabilityBuyBoxServiceImpl.class);

	@Autowired
	private AvailabilityBuyBoxRepository availabilityRepository;

	@Value("${lambda.export.buy.box.winner.function}")
	private String exportBuyBoxWinnerFunction;

	@Override
	public List<AvailabilityWidgetModel> getAvailabilityWidgetData(ChangeReportFilter filter) {
		return availabilityRepository.getAvailabilityWidget(filter);
	}

	@Override
	public List<AvailabilityStatusPanelModel> getAvailabilityStatusPanelData(ChangeReportFilter filter) {
		return availabilityRepository.getAvailabilityStatusPanel(filter);
	}

	@Override
	public List<AvailabilityTrendModel> getAvailabilityTrendData(ChangeReportFilter filter) {
		return availabilityRepository.getAvailabilityTrendPanel(filter);
	}

	@Override
	public List<BuyBoxOwnershipWidgetModel> getBuyBoxOwnershipWidgetData(ChangeReportFilter filter) {
		return availabilityRepository.getBuyBoxOwnershipWidget(filter);
	}

	@Override
	public List<BuyBoxOwnershipTrendModel> getBuyBoxOwnershipTrendData(ChangeReportFilter filter) {
		return availabilityRepository.getBuyBoxOwnershipTrend(filter);
	}

	@Override
	public List<BuyBoxWinnersModel> getBuyBoxWinnerListData(ChangeReportFilter filter) {
		return availabilityRepository.getBuyBoxWinnerList(filter);
	}

	@Override
	public List<ASINHealthWidgetModel> getASINHealthWidgetData(ChangeReportFilter filter) {
		return availabilityRepository.getASINHealthWidget(filter);
	}

	@Override
	public String exportBuyBoxWinnersData(ChangeReportFilter filter) {

		ObjectMapper objectMapper = new ObjectMapper();
		String requestJson = "";
		try {
			requestJson = objectMapper.writeValueAsString(filter);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
		ByteBuffer result = invokeLambda(exportBuyBoxWinnerFunction,
				requestJson);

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

	@Override
	public List<String> getBuyBoxWinnerASINListData(ChangeReportFilter filter) {
		return availabilityRepository.getBuyBoxWinnerASINList(filter);
	}

	@Override
	public List<ASINLevelCommentModel> getASINLevelCommentData(ChangeReportFilter filter) {
		return availabilityRepository.getASINLevelComment(filter);
	}

	@Override
	public List<AvailabilityHealthModel> findAllHealth() {
		return availabilityRepository.findAllHealth();
	}

}
