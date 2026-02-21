package com.flywheel.catalog.resource.mapper.homepagedashboard;

import com.flywheel.catalog.api.model.homepagedashboard.HomepageDashboardModel;
import com.flywheel.catalog.resource.model.homepagedashboard.HomepageDashboardResourceModel;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface HomepageDashboardResourceMapper {

    HomepageDashboardModel toModel(HomepageDashboardResourceModel resourceModel);

    HomepageDashboardResourceModel toResourceModel(HomepageDashboardModel model);

    List<HomepageDashboardResourceModel> toResourceModels(List<HomepageDashboardModel> models);

}
