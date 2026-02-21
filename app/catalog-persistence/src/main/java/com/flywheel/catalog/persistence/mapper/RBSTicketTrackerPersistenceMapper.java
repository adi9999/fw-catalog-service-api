package com.flywheel.catalog.persistence.mapper;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.rbstickettracker.RBSTicketTrackerModel;
import com.flywheel.catalog.persistence.entity.RBSTicketTrackerEntity;
import com.flywheel.commons.mapper.AbstractPersistenceMapper;

@Mapper(componentModel = "spring")
public interface RBSTicketTrackerPersistenceMapper extends AbstractPersistenceMapper<RBSTicketTrackerEntity, RBSTicketTrackerModel>{

}
