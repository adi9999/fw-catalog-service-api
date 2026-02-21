package com.flywheel.catalog.persistence.entity;

import com.flywheel.commons.entity.AbstractEntity;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "T_SELLING_PARTNER_API_CLIENT_ACCOUNTS")
@NamedQueries({ @NamedQuery(query = "SELECT spca FROM SellingPartnerAuthEntity spca " + "WHERE  "
        + " spca.clientAccountID = :clientAccountID", name = SellingPartnerAuthEntity.GET_SELLING_PARTNER_CLIENT_ACCOUNTS) })

public class SellingPartnerAuthEntity {

    public static final String GET_SELLING_PARTNER_CLIENT_ACCOUNTS = "GET_SELLING_PARTNER_CLIENT_ACCOUNTS";

    private String sellingPartnerId;

    private String authCode;

    private String refreshToken;

    public Long id;

    public String clientAccountName;

    public Long clientAccountID;

    public String emailAddress;

    public Timestamp createdOn;

    public Timestamp modifiedOn;

    @Id
    @Column(name = "ID")
    @GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
    @GenericGenerator(name = "native", strategy = "native")
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Column(name = "SELLING_PARTNER_ID", unique = true, nullable = false)
    public String getSellingPartnerId() {
        return sellingPartnerId;
    }

    public void setSellingPartnerId(String sellingPartnerId) {
        this.sellingPartnerId = sellingPartnerId;
    }

    @Column(name = "AUTH_CODE", unique = true, nullable = false)
    public String getAuthCode() {
        return authCode;
    }

    public void setAuthCode(String authCode) {
        this.authCode = authCode;
    }

    @Column(name = "REFRESH_TOKEN", unique = true, nullable = false)
    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    @Column(name = "CLIENT_ACCOUNT_NAME", nullable = false)
    public String getClientAccountName() {
        return clientAccountName;
    }

    public void setClientAccountName(String clientAccountName) {
        this.clientAccountName = clientAccountName;
    }

    @Column(name = "CLIENT_ACCOUNT_ID", nullable = false)
    public Long getClientAccountID() {
        return clientAccountID;
    }

    public void setClientAccountID(Long clientAccountID) {
        this.clientAccountID = clientAccountID;
    }

    @Column(name = "EMAIL_ADDRESS", nullable = false)
    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    @Column(name = "CREATED_ON", nullable = true)
    public Timestamp getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(Timestamp createdOn) {
        this.createdOn = createdOn;
    }

    @Column(name = "MODIFIED_ON", nullable = true)
    public Timestamp getModifiedOn() {
        return modifiedOn;
    }

    public void setModifiedOn(Timestamp modifiedOn) {
        this.modifiedOn = modifiedOn;
    }
}
