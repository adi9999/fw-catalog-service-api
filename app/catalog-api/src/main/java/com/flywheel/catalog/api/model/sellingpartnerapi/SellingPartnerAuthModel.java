package com.flywheel.catalog.api.model.sellingpartnerapi;

import javax.persistence.Column;
import java.sql.Timestamp;

public class SellingPartnerAuthModel {

    private String sellingPartnerId;

    private String authCode;

    private String refreshToken;

    public Long id;

    public String clientAccountName;

    public Long clientAccountID;

    public String emailAddress;

    public Timestamp createdOn;

    public Timestamp modifiedOn;


    public String getSellingPartnerId() {
        return sellingPartnerId;
    }

    public void setSellingPartnerId(String sellingPartnerId) {
        this.sellingPartnerId = sellingPartnerId;
    }

    public String getAuthCode() {
        return authCode;
    }

    public void setAuthCode(String authCode) {
        this.authCode = authCode;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClientAccountName() {
        return clientAccountName;
    }

    public void setClientAccountName(String clientAccountName) {
        this.clientAccountName = clientAccountName;
    }

    public Long getClientAccountID() {
        return clientAccountID;
    }

    public void setClientAccountID(Long clientAccountID) {
        this.clientAccountID = clientAccountID;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public Timestamp getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(Timestamp createdOn) {
        this.createdOn = createdOn;
    }

    public Timestamp getModifiedOn() {
        return modifiedOn;
    }

    public void setModifiedOn(Timestamp modifiedOn) {
        this.modifiedOn = modifiedOn;
    }
}
