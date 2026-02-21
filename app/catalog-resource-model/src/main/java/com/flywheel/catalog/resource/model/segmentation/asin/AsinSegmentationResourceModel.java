package com.flywheel.catalog.resource.model.segmentation.asin;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.flywheel.catalog.resource.model.segmentation.SegmentationDetailFragmentResourceModel;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */

@JsonInclude(JsonInclude.Include.NON_NULL)
public class AsinSegmentationResourceModel {

	private Long asinId;

	private String asin;

	private String clientAccountName;

	private String latestTitle;

	private String platform;

	private String asinUrl;

	private List<SegmentationDetailFragmentResourceModel> segmentationDetailFragments;

	public void setSegmentationDetailFragments(
			List<SegmentationDetailFragmentResourceModel> segmentationDetailFragments) {
		this.segmentationDetailFragments = segmentationDetailFragments;
	}

	public List<SegmentationDetailFragmentResourceModel> getSegmentationDetailFragments() {
		return segmentationDetailFragments;
	}

	public Long getAsinId() {
		return asinId;
	}

	public void setAsinId(Long asinId) {
		this.asinId = asinId;
	}

	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	public String getClientAccountName() {
		return clientAccountName;
	}

	public void setClientAccountName(String clientAccountName) {
		this.clientAccountName = clientAccountName;
	}

	public String getLatestTitle() {
		return latestTitle;
	}

	public void setLatestTitle(String latestTitle) {
		this.latestTitle = latestTitle;
	}

	public String getPlatform() {
		return platform;
	}

	public void setPlatform(String platform) {
		this.platform = platform;
	}

	public String getAsinUrl() {
		return asinUrl;
	}

	public void setAsinUrl(String asinUrl) {
		this.asinUrl = asinUrl;
	}

}
