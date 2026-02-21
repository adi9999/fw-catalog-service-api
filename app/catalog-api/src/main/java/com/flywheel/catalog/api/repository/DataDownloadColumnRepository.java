package com.flywheel.catalog.api.repository;

import java.util.List;

import com.flywheel.catalog.api.model.datadownload.DataDownloadColumnModel;
import com.flywheel.commons.datatype.DataDownloadType;
import com.flywheel.commons.repository.AbstractRepository;

/**
 * @author mhameed
 *
 */
public interface DataDownloadColumnRepository extends AbstractRepository<DataDownloadColumnModel> {

	/**
	 * Retrieves column labels based on provided data type and column values
	 * 
	 * @param type
	 * @param values
	 * @return
	 */
	List<DataDownloadColumnModel> getLabelsByValues(DataDownloadType type, List<String> values);
}