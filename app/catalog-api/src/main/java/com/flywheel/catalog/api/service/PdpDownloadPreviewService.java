package com.flywheel.catalog.api.service;

import java.util.List;

import com.flywheel.catalog.api.model.pdp.PdpDownloadPreviewModel;
import com.flywheel.commons.filter.PdpFilter;

/**
 * @author z.shahid
 * 
 */
public interface PdpDownloadPreviewService {

	/**
	 * Retrieves pdp download preview records based on provided filter attributes
	 * 
	 * @param filter
	 * @return
	 */
	List<PdpDownloadPreviewModel> getPdpDownloadRecords(PdpFilter filter);
	
	/**
	 * Exports pdp download preview records based on provided filter attributes to a csv file
	 * 
	 * @param filter
	 * @return
	 */
	String ExportPdpDownloadPreviewRecords(PdpFilter filter);
}
