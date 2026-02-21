package com.flywheel.catalog.api.model.masterdata;

/**
 * @author nauzeb.akhtar
 */
public class MasterDataFileLogsModel {
    private Long id;
    private String fileName;
    private String s3Path;
    private String user;
    private String createdOn;
    private String updatedFileS3Path;

    public MasterDataFileLogsModel() {
    }

    public MasterDataFileLogsModel(Long id, String fileName, String s3Path, String createdOn,String user, String updatedFileS3Path) {
        this.id = id;
        this.fileName = fileName;
        this.s3Path = s3Path;
        this.user = user;
        this.createdOn = createdOn;
        this.updatedFileS3Path = updatedFileS3Path;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getS3Path() {
        return s3Path;
    }

    public void setS3Path(String s3Path) {
        this.s3Path = s3Path;
    }

    public String getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(String createdOn) {
        this.createdOn = createdOn;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getUpdatedFileS3Path() {
        return updatedFileS3Path;
    }

    public void setUpdatedFileS3Path(String updatedFileS3Path) {
        this.updatedFileS3Path = updatedFileS3Path;
    }
}
