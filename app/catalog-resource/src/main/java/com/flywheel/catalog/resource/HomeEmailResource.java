package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.service.HomeEmailService;
import com.flywheel.commons.email.EmailRequest;
import com.flywheel.commons.model.MonthlyTargetRequest;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;

@RestController
@RequestMapping(HomeEmailResource.RESOURCE_PATH)
public class HomeEmailResource {

    public static final String RESOURCE_PATH = "/email";

    @Autowired
    private HomeEmailService homeEmailService;

    Logger LOGGER = LoggerFactory.getLogger(HomeEmailResource.class);


    @RequestMapping(value = "/sendEmail", method = RequestMethod.POST)
    public ResponseEntity<?> sendEmail(@RequestBody EmailRequest emailRequest, @RequestParam("emailType") String emailType,
                                       @NotNull @AuthenticationPrincipal FlywheelUserDetails userDetails) {
        emailRequest.setEmail(userDetails.getEmail());
        emailRequest.setName(userDetails.getFullName());
        LOGGER.info("Login User Name :: {}", userDetails.getFullName());
        Boolean isEmailSend = homeEmailService.sendEmail(emailRequest,emailType);
        return  ResponseEntity.ok(isEmailSend);
    }

}
