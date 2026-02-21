package com.flywheel.catalog.api.model.segmentation.asin;

import java.math.BigInteger;
import java.util.List;

import com.flywheel.catalog.api.model.segmentation.SegmentationDetailFragmentModel;

/**
 * @author akhawar
 */

public class AsinSegmentationModel {

	private Long asinId;

	private String asin;

	private String clientAccountName;

	private String latestTitle;

	private String platform;

	private String asinUrl;

	private List<SegmentationDetailFragmentModel> segmentationDetailFragments;

	public AsinSegmentationModel() {
	}

	private AsinSegmentationModel(Object[] objects) {

		super();

		this.asinId = objects[0] == null ? null : ((BigInteger) objects[0]).longValue();
		this.asin = objects[1] == null ? null : (String) objects[1];
		this.clientAccountName = objects[2] == null ? null : (String) objects[2];
		this.latestTitle = objects[3] == null ? null : (String) objects[3];
		this.platform = objects[4] == null ? null : (String) objects[4];
		this.asinUrl = objects[5] == null ? null : (String) objects[5];
	}

	public static AsinSegmentationModel build(Object[] objects) {
		return new AsinSegmentationModel(objects);
	}

	public List<SegmentationDetailFragmentModel> getSegmentationDetailFragments() {
		return segmentationDetailFragments;
	}

	public void setSegmentationDetailFragments(List<SegmentationDetailFragmentModel> segmentationDetailFragments) {
		this.segmentationDetailFragments = segmentationDetailFragments;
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
