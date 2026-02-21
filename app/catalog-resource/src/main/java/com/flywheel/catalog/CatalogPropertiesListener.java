package com.flywheel.catalog;

import com.flywheel.commons.application.BaseApplicationPropertiesListener;

/**
 * This class, through its superclass, loads properties from the DynamoDB document
 * configured in the bootstrap.yml file
 *
 */
public class CatalogPropertiesListener extends BaseApplicationPropertiesListener {

	// load application properties using one-to-one name mapping
	@Override
	public boolean loadAllApplicationProperties() {
		return true;
	}
}
