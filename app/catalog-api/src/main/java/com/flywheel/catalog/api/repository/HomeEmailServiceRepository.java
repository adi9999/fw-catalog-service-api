package com.flywheel.catalog.api.repository;

import com.flywheel.catalog.api.model.homeemail.CaseAutomationModel;

import java.util.List;

public interface HomeEmailServiceRepository {

    List<CaseAutomationModel> getCaseAutomationModelList(long businessUnitId);

}
