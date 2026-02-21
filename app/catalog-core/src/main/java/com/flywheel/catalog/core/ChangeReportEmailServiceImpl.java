package com.flywheel.catalog.core;

import java.util.Arrays;
import java.util.List;

import com.flywheel.commons.email.AbstractEmailModel;
import com.flywheel.commons.service.impl.AbstractEmailServiceImpl;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.model.changereport.ChangeReportEmailModel;
import com.flywheel.catalog.api.service.ChangeReportEmailService;

/**
 * @author oharoon
 *
 */

@Service
public class ChangeReportEmailServiceImpl
		extends AbstractEmailServiceImpl<AbstractEmailModel> implements ChangeReportEmailService {

	@Override
	public void sendEmail(ChangeReportEmailModel model) {
		List<String> recipients = Arrays.asList(model.getRecipients().split(","));
		if(!recipients.isEmpty()) {
			super.sendEmail(new AbstractEmailModel() {
				@Override
				public List<String> getRecipients() {
					return recipients;
				}

				@Override
				public String getSubject() {
					return model.getSubject();
				}

				@Override
				public String getBody() {
					return model.getBody();
				}
			});
		}
	}

}
