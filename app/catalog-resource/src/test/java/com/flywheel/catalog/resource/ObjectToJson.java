package com.flywheel.catalog.resource;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.resource.model.changereport.ChangeReportListResourceModel;
import com.flywheel.catalog.resource.model.changereport.ChangeReportResourceModel;
import com.flywheel.commons.datatype.Status;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.filter.PagingAttributes;

/**
 * @author mhameed
 *
 */
public class ObjectToJson {

	public static void main(String[] args) {

//		ChangeReportFilter();
		 ChangeReportListResourceModel();
	}

	public static void ChangeReportFilter() {

		ChangeReportFilter filter = new ChangeReportFilter();
		filter.setAsinIds(Arrays.asList(1L, 2L, 3L));
		filter.setPriorityASIN(0);
		filter.setStartDate("2018-03-15");
		filter.setEndDate("2018-03-20");

		PagingAttributes pagingAttributes = new PagingAttributes();
		pagingAttributes.setPage(1);
		pagingAttributes.setPageSize(25);
		pagingAttributes.setOrderAttribute("Asin");
		pagingAttributes.setOrderAscending(Boolean.TRUE);
		filter.setPagingAttributes(pagingAttributes);

		ObjectMapper objectMapper = new ObjectMapper();
		try {
			Object json = objectMapper.readValue(objectMapper.writeValueAsString(filter), Object.class);
			System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(json));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private static void ChangeReportListResourceModel() {

		List<ChangeReportResourceModel> resourceModels = new ArrayList<>();
		ChangeReportResourceModel resourceModel = new ChangeReportResourceModel();

		resourceModel = new ChangeReportResourceModel();
		resourceModel.setAsin("Asin 1");
		resourceModel.setChangeDate(LocalDateTime.now().toString());
		resourceModel.setChangeType("Change Type 1");
		resourceModel.setNewValue("New Value 1");
		resourceModel.setOldValue("Old Value 1");
		resourceModel.setProductTitle("Product Title 1");
		resourceModel.setStatus("Status 1");
		resourceModels.add(resourceModel);

		resourceModel = new ChangeReportResourceModel();
		resourceModel.setAsin("Asin 2");
		resourceModel.setChangeDate(LocalDateTime.now().toString());
		resourceModel.setChangeType("Change Type 2");
		resourceModel.setNewValue("New Value 2");
		resourceModel.setOldValue("Old Value 2");
		resourceModel.setProductTitle("Product Title 2");
		resourceModel.setStatus("Status 2");
		resourceModels.add(resourceModel);

		ChangeReportListResourceModel resourceModelList = ChangeReportListResourceModel.build(resourceModels);

		ObjectMapper objectMapper = new ObjectMapper();
		try {
			Object json = objectMapper.readValue(objectMapper.writeValueAsString(resourceModelList), Object.class);
			System.out.println(objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(json));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

}
