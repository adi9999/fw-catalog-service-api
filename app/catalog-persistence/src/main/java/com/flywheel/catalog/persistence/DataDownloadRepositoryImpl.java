/**
 * 
 */
package com.flywheel.catalog.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.datadownload.DataDownloadColumnModel;
import com.flywheel.catalog.api.model.datadownload.DataDownloadPreviewModel;
import com.flywheel.catalog.api.repository.DataDownloadRepository;
import com.flywheel.commons.datatype.DataDownloadType;
import com.flywheel.commons.filter.DataDownloadFilter;
import com.flywheel.commons.filter.TypeValueFilter;

/**
 * @author mhameed
 *
 */
@Repository
public class DataDownloadRepositoryImpl implements DataDownloadRepository {

	@Autowired
	@Qualifier("redshiftJdbcTemplate")
	private JdbcTemplate redshiftTemplate;

	@Override
	public List<DataDownloadPreviewModel> retrieveData(DataDownloadFilter filter) {

		String sovCols = StringUtils.EMPTY;
		String dataType = filter.getDataType().name().toLowerCase();
		String spName = StringUtils.EMPTY;
		if (DataDownloadType.SOV.equals(filter.getDataType())) {
			spName = "\"fw\".\"sp_retrieve_sov_data\"";
		} else if (DataDownloadType.Q_AND_A.equals(filter.getDataType())) {
			spName = "\"ams\".\"sp_retrieve_qa_data\"";
		} else if (DataDownloadType.R_AND_R.equals(filter.getDataType())) {
			spName = "\"fw\".\"sp_retrieve_rr_data\"";
		}

		if (filter.getSelectedColumns() != null && filter.getSelectedColumns().size() > 0) {
			sovCols = StringUtils.join(filter.getSelectedColumns(), String.format(",%s.", dataType));
			sovCols = String.format("%s.", dataType) + sovCols;
		}

		boolean requiresSegmentationFilters = filter.getSegmentationFilters() != null
				&& !filter.getSegmentationFilters().isEmpty();

		boolean shouldOmitObsoleteAsins = filter.getObsoleteAsinTypeId() != null
				? requiresSegmentationFilters && filter.getSegmentationFilters().stream()
						.anyMatch(x -> x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId())) ? Boolean.FALSE
								: Boolean.TRUE
				: Boolean.FALSE;

		String asinIds = StringUtils.EMPTY;
		if (filter.getAsinIds() != null && filter.getAsinIds().size() > 0) {
			asinIds = filter.getAsinIds().stream().map(Object::toString).collect(Collectors.joining(","));
		}

		if (requiresSegmentationFilters && filter.getObsoleteAsinTypeId() != null) {
			filter.setSegmentationFilters(filter.getSegmentationFilters().stream()
					.filter(x -> !x.getSegmentationTypeId().equals(filter.getObsoleteAsinTypeId()))
					.collect(Collectors.toList()));

			requiresSegmentationFilters = filter.getSegmentationFilters() != null
					&& !filter.getSegmentationFilters().isEmpty();
		}

		int segmentationCount = 0;
		String segmentationTypeIds = StringUtils.EMPTY;
		String segmentationValueIds = StringUtils.EMPTY;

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

		String spCall = String.format("CALL %s(%d, %d, '%s', '%s', '%s', %b, '%s','%s','%s', %d, %b);", spName,
				filter.getBusinessUnitId(), Long.parseLong(filter.getClientAccountId()), filter.getStartDate(),
				filter.getEndDate(), sovCols, !shouldOmitObsoleteAsins, asinIds, segmentationTypeIds,
				segmentationValueIds, segmentationCount, filter.getExportToCsv());

		redshiftTemplate.execute(String.format("DROP TABLE IF EXISTS #temp_data_%s;", dataType));
		redshiftTemplate.execute(spCall);
		List<Map<String, Object>> rows = redshiftTemplate
				.queryForList(String.format("SELECT * FROM #temp_data_%s;", dataType));

		List<DataDownloadPreviewModel> dataDownloadPreviewModels = new ArrayList<>();
		for (Map<String, Object> row : rows) {

			List<DataDownloadColumnModel> columns = new ArrayList<>();
			if (filter.getSelectedColumns() != null) {
				for (String column : filter.getSelectedColumns()) {
					if (row.get(column) != null) {
						columns.add(DataDownloadColumnModel.build(column, row.get(column).toString(),
								filter.getDataType()));
					}
				}
			}

			dataDownloadPreviewModels.add(DataDownloadPreviewModel.build(
					row.get("asin") == null ? StringUtils.EMPTY : row.get("asin").toString(),
					row.get("asin_title") == null ? StringUtils.EMPTY : row.get("asin_title").toString(),
					row.get("client_account_name") == null ? StringUtils.EMPTY
							: row.get("client_account_name").toString(),
					row.get("category") == null ? StringUtils.EMPTY : row.get("category").toString(),
					row.get("subcategory") == null ? StringUtils.EMPTY : row.get("subcategory").toString(),
					row.get("segment") == null ? StringUtils.EMPTY : row.get("segment").toString(),
					row.get("download_date") == null ? StringUtils.EMPTY : row.get("download_date").toString(),
					columns));

		}
		return dataDownloadPreviewModels;
	}
}
