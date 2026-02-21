package com.flywheel.catalog.api.model.masterdata;

import com.fasterxml.jackson.annotation.JsonInclude;

public class MasterDataVcClientAccountInformationModel{

    private String clientAccountName;

    private String userName;

    private String password;

    private String QrCode;

    public MasterDataVcClientAccountInformationModel(String clientAccountName, String userName, String password, String QRCode) {
        this.clientAccountName = clientAccountName;
        this.userName = userName;
        this.password = password;
        this.QrCode = QRCode;
    }

    public String getClientAccountName() {
        return clientAccountName;
    }

    public void setClientAccountName(String clientAccountName) {
        this.clientAccountName = clientAccountName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getQrCode() {
        return QrCode;
    }

    public void setQrCode(String qrCode) {
        QrCode = qrCode;
    }
}
