package com.flywheel.catalog.api.model.poandinventorytracker;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/**
 * @author nauzeb.akhtar
 *
 */
public class PoIssuesDetailModel {

    private long asinId;

    private String asin;

    private String asinUrl;

    private String latestTitle;

    private String oldValue;

    private String newValue;

    private String changeType;

    private String downloadDate;

    private String country;

    public static PoIssuesDetailModel build(ResultSet resultSet) throws SQLException {
        PoIssuesDetailModel poIssuesDetailModel = new PoIssuesDetailModel();

        poIssuesDetailModel.setAsinId(resultSet.getLong("asinid"));
        poIssuesDetailModel.setAsin(resultSet.getString("asin"));
        poIssuesDetailModel.setAsinUrl(resultSet.getString("asinUrl"));
        poIssuesDetailModel.setLatestTitle(resultSet.getString("asin_title"));
        poIssuesDetailModel.setOldValue(resultSet.getString("oldValue"));
        poIssuesDetailModel.setNewValue(resultSet.getString("newValue"));
        poIssuesDetailModel.setChangeType(resultSet.getString("changetype"));
        poIssuesDetailModel.setDownloadDate(resultSet.getString("download_date"));
        poIssuesDetailModel.setCountry(resultSet.getString("country"));

        return poIssuesDetailModel;
    }

    public static PoIssuesDetailModel buildFromMap(Map<String,Object> map){
        PoIssuesDetailModel poIssuesDetailModel = new PoIssuesDetailModel();

        poIssuesDetailModel.setAsinId(Long.valueOf(map.get("asinid").toString()));
        poIssuesDetailModel.setAsin((String)map.get("asin"));
        poIssuesDetailModel.setAsinUrl((String)map.get("asinUrl"));
        poIssuesDetailModel.setLatestTitle((String)map.get("asin_title"));
        poIssuesDetailModel.setOldValue((String)map.get("oldValue"));
        poIssuesDetailModel.setNewValue((String)map.get("newValue"));
        poIssuesDetailModel.setChangeType((String)map.get("changetype"));
        poIssuesDetailModel.setDownloadDate(map.get("download_date").toString());
        poIssuesDetailModel.setCountry((String)map.get("country"));

        return poIssuesDetailModel;
    }

    public long getAsinId() {
        return asinId;
    }

    public void setAsinId(long asinId) {
        this.asinId = asinId;
    }

    public String getAsin() {
        return asin;
    }

    public void setAsin(String asin) {
        this.asin = asin;
    }

    public String getAsinUrl() {
        return asinUrl;
    }

    public void setAsinUrl(String asinUrl) {
        this.asinUrl = asinUrl;
    }

    public String getLatestTitle() {
        return latestTitle;
    }

    public void setLatestTitle(String latestTitle) {
        this.latestTitle = latestTitle;
    }

    public String getOldValue() {
        return oldValue;
    }

    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public String getDownloadDate() {
        return downloadDate;
    }

    public void setDownloadDate(String downloadDate) {
        this.downloadDate = downloadDate;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
