package com.flywheel.catalog.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.pdp.PdpColumnModel;
import com.flywheel.catalog.api.model.pdp.PdpDownloadPreviewModel;
import com.flywheel.catalog.api.repository.PdpDownloadPreviewRepository;
import com.flywheel.commons.dbquery.PdpDBQuery;
import com.flywheel.commons.filter.PdpFilter;

/**
 * @author z.shahid
 * 
 */

@Repository
public class PdpDownloadPreviewRepositoryImpl implements PdpDownloadPreviewRepository {

	@Autowired
	@Qualifier("redshiftJdbcTemplate")
	private JdbcTemplate redshiftTemplate;

	@Override
	public List<PdpDownloadPreviewModel> getPdpDownloadRecords(PdpFilter filter) {

		List<PdpDownloadPreviewModel> pdpDownloadPreviewModelList = new ArrayList<>();
		String sql = PdpDBQuery.createTempTable(filter);
		redshiftTemplate.execute(sql);

		sql = PdpDBQuery.pdpDataQuery(filter);
		List<Map<String, Object>> rows = redshiftTemplate.queryForList(sql);

		for (Map<String, Object> row : rows) {

			List<PdpColumnModel> columns = new ArrayList<>();
			if (filter.getSelectedColumns() != null) {
				for (String column : filter.getSelectedColumns()) {
					if (row.get(column) != null) {
						columns.add(PdpColumnModel.build(column, row.get(column).toString()));
					}
				}
			}

			pdpDownloadPreviewModelList
					.add(PdpDownloadPreviewModel.build(row.get("asin") == null ? "" : row.get("asin").toString(),
							row.get("asin_title") == null ? "" : row.get("asin_title").toString(),
							row.get("client_account_name") == null ? "" : row.get("client_account_name").toString(),
							row.get("category") == null ? "" : row.get("category").toString(),
							row.get("subcategory") == null ? "" : row.get("subcategory").toString(),
							row.get("segment") == null ? "" : row.get("segment").toString(),
							row.get("download_date") == null ? "" : row.get("download_date").toString(), columns));

		}

		return pdpDownloadPreviewModelList;
	}

}
