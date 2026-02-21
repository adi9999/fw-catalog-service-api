package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.changereport.ChangeReportEmailModel;

/**
 * @author oharoon
 *
 */

public interface ChangeReportEmailService
{
	public void sendEmail(ChangeReportEmailModel model);
}
