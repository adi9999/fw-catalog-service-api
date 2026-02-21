package com.flywheel.catalog.resource.mapper.pdp;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.pdp.PdpColumnModel;
import com.flywheel.catalog.resource.model.pdp.PdpColumnResourceModel;

/**
 * @author z.shahid
 *
 */
@Mapper(componentModel = "spring")
public interface PdpColumnResourceMapper {

	public PdpColumnModel tomodel(PdpColumnResourceModel resourceModel);
	
	public PdpColumnResourceModel toResourcemodel(PdpColumnModel model);
	
	public List<PdpColumnResourceModel> toResourcemodels(List<PdpColumnModel> model);
		   
}
