package com.flywheel.catalog.resource.mapper.pdp;

import java.util.List;

import org.mapstruct.Mapper;

import com.flywheel.catalog.api.model.pdp.PdpDownloadPreviewModel;
import com.flywheel.catalog.resource.model.pdp.PdpDownloadPreviewResourceModel;

/**
 * @author z.shahid
 *
 */

@Mapper(componentModel = "spring", uses = {PdpColumnResourceMapper.class})
public interface PdpDownloadPreviewResourceMapper {

	public PdpDownloadPreviewResourceModel toResourcemodel(PdpDownloadPreviewModel model);
	
	public List<PdpDownloadPreviewResourceModel> toResourcemodels(List<PdpDownloadPreviewModel> models);
}
