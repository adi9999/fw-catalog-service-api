package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.profitability.ProfitabilityStatusUpdateModel;
import com.flywheel.catalog.api.service.ProfitabilityStatusUpdateService;
import com.flywheel.catalog.resource.mapper.profitability.ProfitabilityStatusUpdateResourceMapper;
import com.flywheel.catalog.resource.model.profitability.ProfitabilityStatusUpdateResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @author nauzeb.akhtar
 */

@RestController
@RequestMapping(ProfitabilityStatusUpdateResource.RESOURCE_PATH)
public class ProfitabilityStatusUpdateResource {

    public static final String RESOURCE_PATH = "/profitability/status";

    @Autowired
    private ProfitabilityStatusUpdateService service;

    @Autowired
    private ProfitabilityStatusUpdateResourceMapper mapper;

    @GetMapping(value = "/businessunit/{businessUnitId}")
    public ResponseEntity<?> getProfitabilityStatusUpdates(@PathVariable Long businessUnitId,
                                                           @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails)
    {
        userDetails.validateBusinessUnit(businessUnitId);
        ProfitabilityStatusUpdateModel model = service.getProfitabilityStatusUpdates(businessUnitId);
        ProfitabilityStatusUpdateResourceModel resourceModel = mapper.toResourceModel(model);

        return new ResponseEntity<>(resourceModel, HttpStatus.OK);
    }

    @PostMapping(value = "/save")
    public ResponseEntity<?> saveProfitabilityStatusUpdate(@RequestBody ProfitabilityStatusUpdateResourceModel resourceModel,
                                                           @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails)
    {
        userDetails.validateBusinessUnit(resourceModel.getBusinessUnitId());
        ProfitabilityStatusUpdateModel model = mapper.toModel(resourceModel);
        model = service.saveProfitabilityStatusUpdate(model, resourceModel.getBusinessUnitId(), userDetails.getUserId());
        resourceModel = mapper.toResourceModel(model);

        return new ResponseEntity<>(resourceModel,HttpStatus.CREATED);
    }
}
