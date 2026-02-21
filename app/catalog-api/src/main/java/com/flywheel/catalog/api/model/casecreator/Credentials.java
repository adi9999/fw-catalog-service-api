package com.flywheel.catalog.api.model.casecreator;

import java.util.Map;

public class Credentials {

    private String userName;
    private String password;
    private String qrCode;

    public Credentials(String userName, String password, String qrCode) {
        this.userName = userName;
        this.password = password;
        this.qrCode = qrCode;
    }

    public Credentials() {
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
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

}
