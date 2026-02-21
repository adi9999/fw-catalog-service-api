package com.flywheel.catalog.api.repository;

import java.util.List;
import com.flywheel.catalog.api.model.pdp.PdpDownloadPreviewModel;
import com.flywheel.commons.filter.PdpFilter;

/**
 * @author z.shahid
 * 
 */

public interface PdpDownloadPreviewRepository {

	/**
	 * Retrieves pdp download preview records based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<PdpDownloadPreviewModel> getPdpDownloadRecords(PdpFilter filter);
}
