package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.service.SellingPartnerService;
import com.flywheel.commons.filter.SellingPartnerFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author z.shahid
 */
@RestController
@RequestMapping("/seller")
public class VendorApiResource {

    @Autowired
    private SellingPartnerService sellingPartnerService;

    @RequestMapping(value = "/api", method = RequestMethod.POST)
    public ResponseEntity<?> getSample(@RequestBody SellingPartnerFilter filter) throws IOException, InterruptedException {

        if (sellingPartnerService.findByClientAccountId(filter.getClientAccountId(), filter.getClientAccountName())) {
            sellingPartnerService.updateAuthorization(filter);
            Map<String, String> responseResult = new HashMap<>();
            responseResult.put("Result", "Authorized Successfully.");
            return new ResponseEntity<>(responseResult, HttpStatus.OK);
        } else {
            Map<String, String> responseResult = new HashMap<>();
            responseResult.put("Result", "The “Client ID” or “Client Account Name” value entered is invalid. Please reference the API authorization email that Ascential sent to you and update this value.");
            return new ResponseEntity<>(responseResult, HttpStatus.NOT_FOUND);
        }
    }
}
