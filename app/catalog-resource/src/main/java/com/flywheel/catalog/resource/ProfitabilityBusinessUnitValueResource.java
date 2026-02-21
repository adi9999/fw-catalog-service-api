package com.flywheel.catalog.resource;

import com.flywheel.catalog.api.model.profitability.ProfitabilityBusinessUnitValueModel;
import com.flywheel.catalog.api.service.ProfitabilityBusinessUnitValueService;
import com.flywheel.catalog.resource.mapper.profitability.ProfitabilityBusinessUnitValueResourceMapper;
import com.flywheel.catalog.resource.model.profitability.ProfitabilityBusinessUnitValueResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

/**
 *
 * @author z.tariq
 *
 */

@RestController
@RequestMapping(ProfitabilityBusinessUnitValueResource.RESOURCE_PATH)
public class ProfitabilityBusinessUnitValueResource {

    public static final String RESOURCE_PATH = "/profitability";

    @Autowired
    private ProfitabilityBusinessUnitValueService profitabilityBusinessUnitValueService;

    @Autowired
    private ProfitabilityBusinessUnitValueResourceMapper profitabilityBusinessUnitValueResourceMapper;


    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public ResponseEntity<?> updateBusinessUnitLevelValue(
            @RequestBody ProfitabilityBusinessUnitValueResourceModel profitabilityBusinessUnitValueResourceModel,
            @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

        userDetails.validateBusinessUnit(profitabilityBusinessUnitValueResourceModel.getBusinessUnitId());
        ProfitabilityBusinessUnitValueModel model = profitabilityBusinessUnitValueResourceMapper.toModel(profitabilityBusinessUnitValueResourceModel);
        model = profitabilityBusinessUnitValueService.updateBusinessUnitValue(model,profitabilityBusinessUnitValueResourceModel.getBusinessUnitId(),
        userDetails.getUserId());

        return new ResponseEntity<>(profitabilityBusinessUnitValueResourceMapper.toResourceModel(model), HttpStatus.OK);
    }

    @GetMapping(value = "/businessunit/{businessUnitId}")
    public ResponseEntity<?> getProfitabilityStatusUpdates(@PathVariable Long businessUnitId,
                                                           @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails)
    {
        userDetails.validateBusinessUnit(businessUnitId);
        ProfitabilityBusinessUnitValueModel model = profitabilityBusinessUnitValueService.getBusinessUnitValues(businessUnitId);
        ProfitabilityBusinessUnitValueResourceModel resourceModel = profitabilityBusinessUnitValueResourceMapper.toResourceModel(model);
        if(resourceModel !=null) {
            if (resourceModel.getNetPpmBasePercentage() != null)
                resourceModel.setNetPpmBasePercentage(Math.round(resourceModel.getNetPpmBasePercentage() * 100 * 100.0) /100.0);
            if (resourceModel.getNetPpmFreightPercentage() != null)
                resourceModel.setNetPpmFreightPercentage(Math.round(resourceModel.getNetPpmFreightPercentage() * 100 * 100.0) /100.0);
            if (resourceModel.getNetPpmDAPercentage() != null)
                resourceModel.setNetPpmDAPercentage(Math.round(resourceModel.getNetPpmDAPercentage() * 100 * 100.0) /100.0);
            if (resourceModel.getNetPpmEstimateShipping() != null)
                resourceModel.setNetPpmEstimateShipping(Math.round(resourceModel.getNetPpmEstimateShipping() * 100.0) /100.0);
            if (resourceModel.getContributionProfitBasePercentage() != null)
                resourceModel.setContributionProfitBasePercentage(Math.round(resourceModel.getContributionProfitBasePercentage() * 100 * 100.0) /100.0);
            if (resourceModel.getContributionProfitFreightPercentage() != null)
                resourceModel.setContributionProfitFreightPercentage(Math.round(resourceModel.getContributionProfitFreightPercentage() * 100 * 100.0) /100.0);
            if (resourceModel.getContributionProfitDAPercentage() != null)
                resourceModel.setContributionProfitDAPercentage(Math.round(resourceModel.getContributionProfitDAPercentage() * 100 * 100.0) /100.0);
            if(resourceModel.getContributionProfitEstimateShipping() !=null)
                resourceModel.setContributionProfitEstimateShipping(Math.round(resourceModel.getContributionProfitEstimateShipping() * 100.0) /100.0);
        }
        return new ResponseEntity<>(resourceModel, HttpStatus.OK);
    }

}
