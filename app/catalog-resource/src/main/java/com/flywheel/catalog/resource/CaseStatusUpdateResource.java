package com.flywheel.catalog.resource;


import com.flywheel.catalog.api.model.casegroup.CaseStatusUpdateModel;
import com.flywheel.catalog.api.service.CaseStatusUpdateService;
import com.flywheel.catalog.resource.mapper.casecreator.CaseStatusUpdateResourceMapper;
import com.flywheel.catalog.resource.model.casecreator.AutomatedCaseResourceModel;
import com.flywheel.catalog.resource.model.casecreator.CaseStatusUpdateResourceModel;
import com.flywheel.commons.security.FlywheelUserDetails;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * @author nauzeb.akhtar
 */
@RestController
@RequestMapping(CaseStatusUpdateResource.RESOURCE_PATH)
public class CaseStatusUpdateResource {

    public static final String RESOURCE_PATH = "/case/status";

    @Autowired
    private CaseStatusUpdateService service;

    @Autowired
    CaseStatusUpdateResourceMapper mapper;


    @RequestMapping(value = "/save", method = RequestMethod.POST)
    public ResponseEntity<?> saveCaseStatusUpdate(@RequestBody List<CaseStatusUpdateResourceModel> csRMs,
                                                  @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails){
        Long businessUnitId= csRMs.get(0).getBusinessUnitId();

        for(int i = 0 ; i<csRMs.size(); i++){
            if(!csRMs.get(i).getBusinessUnitId().equals(businessUnitId))
            {
                //throw new Exception("Business Unit or Client Account is Not Consistent");
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
        };
        List<CaseStatusUpdateModel> models = mapper.toModels(csRMs);
        service.saveCaseStatusUpdate(models,businessUnitId,userDetails.getUserId());

        return new ResponseEntity<>(HttpStatus.OK);
    }

    @RequestMapping(value = "/businessunit/{businessUnitId}", method = RequestMethod.GET)
    public ResponseEntity<?> getAutomatedCases(@PathVariable Long businessUnitId,
                                               @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {
        userDetails.validateBusinessUnit(businessUnitId);
        List<CaseStatusUpdateModel> models = service.getCaseStatusUpdates(businessUnitId);
        List<CaseStatusUpdateResourceModel> resourceModels = mapper.toResourceModels(models);
        return new ResponseEntity<>(resourceModels, HttpStatus.OK);
    }
}
