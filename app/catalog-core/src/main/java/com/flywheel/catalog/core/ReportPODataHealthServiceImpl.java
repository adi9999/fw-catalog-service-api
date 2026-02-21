package com.flywheel.catalog.core;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthGroupingModel;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthIntervalDatesModel;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthResultModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import com.flywheel.catalog.api.model.reportdatahealth.ReportDataHealthModel;
import com.flywheel.catalog.api.repository.ReportPODataHealthRepository;
import com.flywheel.catalog.api.service.ReportPODataHealthService;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.ReportDataHealthFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;

/**
 * @author z.shahid
 *
 */

@Service
public class ReportPODataHealthServiceImpl implements ReportPODataHealthService {

	private final static Logger LOGGER = LoggerFactory.getLogger(ReportPODataHealthServiceImpl.class);

	@Autowired
	private ReportPODataHealthRepository reportPODataHealthRepository;

	@Value("${lambda.export.asin.level.po.data.health}")
	private String exportAsinLevelPODataHealthFunction;

	@Override
	public List<ReportDataHealthResultModel> getReportDataHealth(ReportDataHealthFilter filter) {

		List<ReportDataHealthModel> models = reportPODataHealthRepository.getReportDataHealth(filter);

		List<ReportDataHealthResultModel> resultModels = new ArrayList<>();

		models.stream().collect(Collectors.groupingBy(ReportDataHealthGroupingModel::new)).forEach((key, values) -> {
			ReportDataHealthResultModel model = new ReportDataHealthResultModel();
			model.setDataHealthItemInfo(key);
			values.forEach(value -> {
				model.getDataHealthIntervalDates()
						.add(new ReportDataHealthIntervalDatesModel(value.getInterval(), value.getLocalDates().stream().map(x -> x.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))).
								collect(Collectors.toList())));
			});
			resultModels.add(model);
		});

		return resultModels;
	}

	@Override
	public String getReportDataHealthExport(ReportDataHealthFilter filter) {

		String query = reportPODataHealthRepository.getReportDataHealthExport(filter);

		String requestPayload = String.format("%s", query).replaceAll("\n", "").replaceAll("\r", "").replaceAll("\t",
				"");

		requestPayload = StringUtils.replace(requestPayload, "\"", "\\\"");

		ByteBuffer result = invokeLambda(exportAsinLevelPODataHealthFunction,
				String.format("{\"query\":\"%s\"}", requestPayload));

		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);

		String fileUrl;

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