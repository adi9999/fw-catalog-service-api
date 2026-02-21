package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.client.ClientAccountModel;
import com.flywheel.catalog.api.model.sellingpartnerapi.SellingPartnerAuthModel;
import com.flywheel.catalog.api.repository.ClientAccountRepository;
import com.flywheel.catalog.api.repository.SellingPartnerAuthRepository;
import com.flywheel.catalog.api.service.SellingPartnerService;
import com.flywheel.commons.filter.SellingPartnerFilter;
import com.flywheel.commons.service.TransactionHandler;
import org.codehaus.jackson.map.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.BadRequestException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Timestamp;
import java.util.*;

@Service
public class SellingPartnerServiceImpl implements SellingPartnerService {

    @Autowired
    @Qualifier("MySqlTransactionHandler")
    private TransactionHandler transactionHandler;

    @Value("${amazon.api.selling.partners.clientId}")
    private String clientId;

    @Value("${amazon.api.selling.partners.clientSecret}")
    private String clientSecret;
    
    private final static Logger LOGGER = LoggerFactory.getLogger(SellingPartnerServiceImpl.class);

    @Autowired
    private SellingPartnerAuthRepository sellingPartnerAuthRepository;

    @Autowired
    private ClientAccountRepository clientAccountRepository;

    //TODO: openly specifying secrets in code - needs to be removed
    @Override
    public void updateAuthorization(SellingPartnerFilter filter) throws IOException, InterruptedException {

        var values = new LinkedHashMap<String, String>() {{
            put("grant_type", "authorization_code");
            put("code", filter.getAuthCode());
            put("client_id", clientId);
            put("client_secret", clientSecret);
            put("redirect_uri", "https://privateqabackend.iloveasinsflywheel.com/gateway/catalog/seller/api");
        }};

        var objectMapper = new ObjectMapper();
        String requestBody;
        requestBody = objectMapper.writeValueAsString(values);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .setHeader("Content-Type", "application/json")
                .uri(URI.create("https://api.amazon.com/auth/o2/token"))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        String responseBody = response.body();
        String refreshToken = responseBody.split(":")[2];


        if (response.statusCode() == 200) {

            Map<Long, SellingPartnerAuthModel> existingSeller = sellingPartnerAuthRepository.getSellingPartnerAuthMap(filter.getClientAccountId());

            if (existingSeller.containsKey(filter.getClientAccountId())) // update existing record
            {
                SellingPartnerAuthModel model = existingSeller.get(filter.getClientAccountId());
                model.setSellingPartnerId(filter.getSellingPartnerId());
                model.setAuthCode(filter.getAuthCode());
                model.setRefreshToken(refreshToken.replaceAll("\"", "").split(",")[0]);
                model.setClientAccountID(filter.getClientAccountId());
                model.setClientAccountName(filter.getClientAccountName());
                model.setEmailAddress(filter.getEmailAddress());
                model.setModifiedOn(new Timestamp(System.currentTimeMillis()));

                transactionHandler.runInTransaction(() -> sellingPartnerAuthRepository.update(model));
            } else { // insert new record

                SellingPartnerAuthModel model = new SellingPartnerAuthModel();
                model.setSellingPartnerId(filter.getSellingPartnerId());
                model.setAuthCode(filter.getAuthCode());
                model.setRefreshToken(refreshToken.replaceAll("\"", "").split(",")[0]);
                model.setClientAccountID(filter.getClientAccountId());
                model.setClientAccountName(filter.getClientAccountName());
                model.setEmailAddress(filter.getEmailAddress());
                model.setCreatedOn(new Timestamp(System.currentTimeMillis()));

                transactionHandler.runInTransaction(() -> sellingPartnerAuthRepository.create(model));
            }
        } else {
            LOGGER.error("Amazon API returned status ({}) - body ({}) for authCode ({})",
                    response.statusCode(), response.body(), filter.getAuthCode());
            throw new BadRequestException();
        }
    }

    @Override
    public Boolean findByClientAccountId(Long clientAccountId, String name) {

        ClientAccountModel accountModel = clientAccountRepository.findById(clientAccountId);

        if (accountModel != null && accountModel.getName().equals(name)) {
            return true;
        } else {
            return false;
        }
    }
}
