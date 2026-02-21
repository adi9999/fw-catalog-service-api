/**
 * 
 */
package com.flywheel.catalog.api.model.retaildashboard;

/**
 * @author fmushtaq
 *
 */
public class ChangesLevelASINSummaryModel {

	private String changeGroup;

	private String changeTypeId;

	private String changeType;

	private String priorityLevel;

	private String asinCount;

	private String actionRequired;

	private String converted;

	private String crap;

	private String discontinued;

	private String fixed;

	private String inProgress;

	private String noActionRequired;

	private String opportunity;

	private String raisedwithClient;

	public static ChangesLevelASINSummaryModel build(String changeGroup, String changeTypeId, String changeType,
			String priorityLevel, String asinCount, String actionRequired, String converted, String crap,
			String discontinued, String fixed, String inProgress, String noActionRequired, String opportunity,
			String raisedwithClient) {

		ChangesLevelASINSummaryModel model = new ChangesLevelASINSummaryModel();
		model.setChangeGroup(changeGroup);
		model.setChangeTypeId(changeTypeId);
		model.setChangeType(changeType);
		model.setPriorityLevel(priorityLevel);
		model.setAsinCount(asinCount);
		model.setActionRequired(actionRequired);
		model.setConverted(converted);
		model.setCrap(crap);
		model.setDiscontinued(discontinued);
		model.setFixed(fixed);
		model.setInProgress(inProgress);
		model.setNoActionRequired(noActionRequired);
		model.setOpportunity(opportunity);
		model.setRaisedwithClient(raisedwithClient);

		return model;
	}

	public String getChangeGroup() {
		return changeGroup;
	}

	public void setChangeGroup(String changeGroup) {
		this.changeGroup = changeGroup;
	}

	public String getChangeTypeId() {
		return changeTypeId;
	}

	public void setChangeTypeId(String changeTypeId) {
		this.changeTypeId = changeTypeId;
	}

	public String getChangeType() {
		return changeType;
	}

	public void setChangeType(String changeType) {
		this.changeType = changeType;
	}

	public String getPriorityLevel() {
		return priorityLevel;
	}

	public void setPriorityLevel(String priorityLevel) {
		this.priorityLevel = priorityLevel;
	}

	public String getAsinCount() {
		return asinCount;
	}

	public void setAsinCount(String asinCount) {
		this.asinCount = asinCount;
	}

	public String getActionRequired() {
		return actionRequired;
	}

	public void setActionRequired(String actionRequired) {
		this.actionRequired = actionRequired;
	}

	public String getConverted() {
		return converted;
	}

	public void setConverted(String converted) {
		this.converted = converted;
	}

	public String getCrap() {
		return crap;
	}

	public void setCrap(String crap) {
		this.crap = crap;
	}

	public String getDiscontinued() {
		return discontinued;
	}

	public void setDiscontinued(String discontinued) {
		this.discontinued = discontinued;
	}

	public String getFixed() {
		return fixed;
	}

	public void setFixed(String fixed) {
		this.fixed = fixed;
	}

	public String getInProgress() {
		return inProgress;
	}

	public void setInProgress(String inProgress) {
		this.inProgress = inProgress;
	}

	public String getNoActionRequired() {
		return noActionRequired;
	}

	public void setNoActionRequired(String noActionRequired) {
		this.noActionRequired = noActionRequired;
	}

	public String getOpportunity() {
		return opportunity;
	}

	public void setOpportunity(String opportunity) {
		this.opportunity = opportunity;
	}

	public String getRaisedwithClient() {
		return raisedwithClient;
	}

	public void setRaisedwithClient(String raisedwithClient) {
		this.raisedwithClient = raisedwithClient;
	}

}
