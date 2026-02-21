package com.flywheel.catalog.core;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import com.flywheel.catalog.api.model.pdp.PdpColumnModel;
import com.flywheel.catalog.api.repository.PdpColumnRepository;
import com.flywheel.commons.service.TransactionHandler;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.model.pdp.PdpDownloadPreviewModel;
import com.flywheel.catalog.api.repository.PdpDownloadPreviewRepository;
import com.flywheel.catalog.api.service.PdpDownloadPreviewService;
import com.flywheel.commons.dbquery.PdpDBQuery;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.PdpFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;

/**
 * @author z.shahid
 *
 */
@Service
public class PdpDownloadPreviewServiceImpl implements PdpDownloadPreviewService{

	private final static Logger LOGGER = LoggerFactory.getLogger(PdpDownloadPreviewServiceImpl.class);

	@Autowired
	@Qualifier("RedshiftTransactionHandler")
	private TransactionHandler transactionHandler;

	@Autowired
	private PdpDownloadPreviewRepository repository;

	@Autowired
	private PdpColumnRepository columnRepository;

	@Value("${lambda.export.pdp.download.preview}")
	private String 	exportPdpDownloadPreviewFunction;

	//TODO: forced to use a Transaction due to temp table creation by the underlying repository - Needs to shift to CTE
	@Override
	public List<PdpDownloadPreviewModel> getPdpDownloadRecords(PdpFilter filter) {
		return transactionHandler.runInTransaction(() -> repository.getPdpDownloadRecords(filter));
	}

	@Override
	public String ExportPdpDownloadPreviewRecords(PdpFilter filter) {

		String[] createQueries = StringUtils.splitByWholeSeparator(PdpDBQuery.createTempTable(filter), ";");
		String dropObsoleteTableQuery = createQueries[0] + ";";
		String createObsoleteTempTableQuery = createQueries[1]+ ";";
		String dropTableQuery = createQueries[2] + ";";
		String createTempTableQuery = createQueries[3]+ ";";
		String pdpDateQuery = PdpDBQuery.pdpDataQuery(filter);
		String separator = "!@#$%";

		String columnLabels = StringUtils.EMPTY;

		//Fetch all column labels
		if(filter.getSelectedColumns() != null && !filter.getSelectedColumns().isEmpty()) {

			List<PdpColumnModel> columnModels = columnRepository.getAllByValues(filter.getSelectedColumns());

			Map<String, String> valueToLabelMap = new HashMap<>();

			columnModels.forEach(x -> valueToLabelMap.putIfAbsent(x.getValue(), x.getLabel()));

			List<String> columns = new ArrayList<>();

			filter.getSelectedColumns().forEach(x -> columns.add(valueToLabelMap.getOrDefault(x, StringUtils.EMPTY)));

			columnLabels = StringUtils.join(columns,",");
		}
		
		String requestPayload = String.format("%s%s%s%s%s%s%s%s%s%s%s",
				dropObsoleteTableQuery,
				separator,
				createObsoleteTempTableQuery,
				separator,
				dropTableQuery,
				separator,
				createTempTableQuery,
				separator,
				pdpDateQuery,
				separator,
				columnLabels).
				replaceAll("\n", "").
				replaceAll("\r", "").
				replaceAll("\t", "");

		requestPayload = StringUtils.replace(requestPayload, "\"", "\\\"");
		
		ByteBuffer result = invokeLambda(exportPdpDownloadPreviewFunction,
				String.format("{\"query\":\"%s\"}", requestPayload));

		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);

		String fileUrl;
		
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