package com.flywheel.catalog.api.model.changereport;

/**
 * @author oharoon
 *
 */

public class ChangeReportEmailModel
{
	private String recipients;

	private String subject;
	
	private String body;
	
	public static ChangeReportEmailModel build(String recipients, String subject,  String body) 
	{
		ChangeReportEmailModel model = new ChangeReportEmailModel();
		model.setRecipients(recipients);
		model.setSubject(subject);
		model.setBody(body);

		return model;
	}
	
	public String getRecipients()
	{
		return recipients;
	}

	public void setRecipients(String recipients)
	{
		this.recipients = recipients;
	}

	public String getSubject()
	{
		return subject;
	}

	public void setSubject(String subject)
	{
		this.subject = subject;
	}

	public String getBody()
	{
		return body;
	}

	public void setBody(String body)
	{
		this.body = body;
	}
}
