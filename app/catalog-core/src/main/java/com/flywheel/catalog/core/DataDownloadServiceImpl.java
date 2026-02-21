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
import java.util.stream.Collectors;

import com.flywheel.commons.service.TransactionHandler;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.model.datadownload.DataDownloadColumnModel;
import com.flywheel.catalog.api.model.datadownload.DataDownloadPreviewModel;
import com.flywheel.catalog.api.repository.DataDownloadColumnRepository;
import com.flywheel.catalog.api.repository.DataDownloadRepository;
import com.flywheel.catalog.api.service.DataDownloadService;
import com.flywheel.commons.datatype.DataDownloadType;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.DataDownloadFilter;
import com.flywheel.commons.filter.TypeValueFilter;
import com.flywheel.commons.message.FlywheelErrorMessages;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author mhameed
 *
 */
@Service
public class DataDownloadServiceImpl implements DataDownloadService {

	private final static Logger LOGGER = LoggerFactory.getLogger(DataDownloadServiceImpl.class);

	@Autowired
	private DataDownloadRepository repository;

	@Autowired
	private DataDownloadColumnRepository columnRepository;

	@Value("${lambda.export.sov.download.preview}")
	private String exportSovDownloadPreviewFunction;

	@Override
	/*
	 * Forced to use Transactional annotation here due to underlying dependency on Hibernate.
	 * Hibernate requires a single session to be preserved to be able to lazy load the relevant entities later.
	 * Using Transactional annotation only to ensure that the session is preserved for any lazy loading later.
	 * Consider refactoring by either using native queries in favor of Hibernate/JPA or use explicit DTO Projection
	 * in JPA query to avoid having to use a Transactional annotation redundantly here.
	 * As an Example DTO Projection, please check BudgetRepositoryImpl#getMaxFlightEndByBudgetarySegment method.
	 * */
	@Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED, readOnly = true)
	public List<DataDownloadColumnModel> getAllColumns(DataDownloadType type) {

		List<DataDownloadColumnModel> dataDownloadColumns = columnRepository.findAll();
		List<DataDownloadColumnModel> filteredColumns = dataDownloadColumns.stream()
				.filter(col -> col.getType().equals(type)).collect(Collectors.toList());
		return filteredColumns;
	}

	//TODO: Forced to run a read only method in Transaction due to temp table usage by
	// 		the underlying repository - needs to be shifted to CTE
	@Override
	@Transactional(transactionManager = "redshiftTransactionManager", propagation = Propagation.NOT_SUPPORTED)
	public List<DataDownloadPreviewModel> retrieveData(DataDownloadFilter filter) {
		return repository.retrieveData(filter);
	}

	//TODO: needs rewrite - too obscure
	@Override
	public String exportData(DataDownloadFilter filter) {

		String[] requestParams = new String[13];
		requestParams[0] = filter.getBusinessUnitId().toString();
		requestParams[1] = filter.getClientAccountId();
		requestParams[2] = filter.getStartDate();
		requestParams[3] = filter.getEndDate();

		String sovCols = StringUtils.SPACE;
		String dataType = filter.getDataType().name().toLowerCase();

		if (filter.getSelectedColumns() != null && filter.getSelectedColumns().size() > 0) {
			sovCols = StringUtils.join(filter.getSelectedColumns(), String.format(",%s.", dataType));
			sovCols = String.format("%s.", dataType) + sovCols;
		}
		requestParams[4] = sovCols;

		boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null
				&& !filter.getSegmentationFilters().isEmpty();

		boolean shouldOmitObsoleteAsins = filter.getObsoleteAsinTypeId() != null
				? requiresSegmentationFilters && filter.getSegmentationFilters().stream()
						.anyMatch(x -> x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())) ? Boolean.FALSE
								: Boolean.TRUE
				: Boolean.FALSE;
		requestParams[5] = String.valueOf(shouldOmitObsoleteAsins);

		String asinIds = StringUtils.SPACE;
		if (filter.getAsinIds() != null && filter.getAsinIds().size() > 0) {
			asinIds = filter.getAsinIds().stream().map(Object::toString).collect(Collectors.joining(","));
		}
		requestParams[6] = asinIds;

		if (requiresSegmentationFilters && filter.getObsoleteAsinTypeId() != null) {
			filter.setSegmentationFilters(filter.getSegmentationFilters().stream()
					.filter(x -> !x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId()))
					.collect(Collectors.toList()));

			requiresSegmentationFilters = filter.getSegmentationFilters() != null
					&& !filter.getSegmentationFilters().isEmpty();
		}

		int segmentationCount = 0;
		String segmentationTypeIds = StringUtils.SPACE;
		String segmentationValueIds = StringUtils.SPACE;

		if (requiresSegmentationFilters) {

			for (TypeValueFilter segmentationFilter : filter.getSegmentationFilters()) {
				segmentationTypeIds = segmentationTypeIds
						+ StringUtils.join(segmentationFilter.getSegmentationTypeId(), ",");
				segmentationValueIds = segmentationValueIds
						+ StringUtils.join(segmentationFilter.getSegmentationValues(), ",");

				if (segmentationFilter.getSegmentationValues() != null
						&& segmentationFilter.getSegmentationValues().size() > 0) {
					segmentationValueIds = segmentationValueIds + ",";
				}
			}
			segmentationTypeIds = segmentationTypeIds.substring(0, segmentationTypeIds.length() - 1);
			segmentationValueIds = segmentationValueIds.substring(0, segmentationValueIds.length() - 1);
			if (StringUtils.isNotBlank(segmentationTypeIds)) {
				segmentationCount = segmentationTypeIds.split(",").length;
			}
		}
		requestParams[7] = segmentationTypeIds;
		requestParams[8] = segmentationValueIds;
		requestParams[9] = String.valueOf(segmentationCount);
		requestParams[10] = String.valueOf(filter.getExportToCsv());

		String columnLabels = StringUtils.SPACE;
		if (filter.getSelectedColumns() != null && filter.getSelectedColumns().size() > 0) {

			List<DataDownloadColumnModel> allColumns = getAllColumns(filter.getDataType());

			List<DataDownloadColumnModel> selectedColumns = allColumns.stream()
					.filter(col -> filter.getSelectedColumns().contains(col.getValue())).collect(Collectors.toList());

			columnLabels = StringUtils.join(
					selectedColumns.stream().map(DataDownloadColumnModel::getLabel).collect(Collectors.toList()), ",");
		}
		requestParams[11] = columnLabels;
		requestParams[12] = dataType;

		String requestPayload = StringUtils.join(requestParams, "!@#$%").replaceAll("\n", "").replaceAll("\r", "")
				.replaceAll("\t", "");
		requestPayload = StringUtils.replace(requestPayload, "\"", "\\\"");

		ByteBuffer result = invokeLambda(exportSovDownloadPreviewFunction,
				String.format("{\"query\":\"%s\"}", requestPayload));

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
