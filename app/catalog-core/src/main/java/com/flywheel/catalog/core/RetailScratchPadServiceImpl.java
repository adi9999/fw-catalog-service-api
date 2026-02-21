package com.flywheel.catalog.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.flywheel.catalog.api.model.scratchpad.*;
import com.flywheel.commons.model.MonthlyTargetRequest;
import com.flywheel.commons.model.MonthlyTargetResponse;
import com.flywheel.commons.service.TransactionHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.flywheel.catalog.api.repository.RetailScratchPadRepository;
import com.flywheel.catalog.api.service.RetailScratchPadService;
import com.flywheel.commons.filter.RetailScratchPadFilter;

/**
 * @author fmushtaq
 *
 */
@Service
public class RetailScratchPadServiceImpl implements RetailScratchPadService {

	private final static Logger LOGGER = LoggerFactory.getLogger(RetailScratchPadServiceImpl.class);

	@Autowired
	@Qualifier("RedshiftTransactionHandler")
	private TransactionHandler transactionHandler;

	@Autowired
	private RetailScratchPadRepository scratchpadRepository;

	//TODO: forced to use a Transaction here due to underlying repository using a Temp table - Needs to shift to CTE
	@Override
	public RetailScratchpadDataModel getScratchPadData(RetailScratchPadFilter filter) {

		List<RetailScratchPadModel> models = transactionHandler.runInTransaction(() -> scratchpadRepository.getScratchPadData(filter));

		List<RetailScratchpadMetricDateValueModel> metricDateValueModels = new ArrayList<>();

		List<String> metrics = Arrays.asList("orderedRevenue", "orderedUnits", "shippedCogs", "shippedUnits", "shippedRevenue",
				"averageSellingPrice", "unitsInStock", "attributedSales14d", "attributedUnits14d", "salesPercent", "clicks", "spend",
				"cpc", "cpa", "glanceViews", "sbSales", "sbSpend", "sdSales", "sdSpend",
				"conversionRate", "totalOrderItems", "totalSessions", "totalPageviews", "buyBoxPercentage");

		metrics.forEach(metric -> {
			RetailScratchpadMetricDateValueModel metricDateValueModel = new RetailScratchpadMetricDateValueModel();
			metricDateValueModel.setMetric(metric);
			metricDateValueModel.setDatesAndValues(new ArrayList<>());
			models.forEach(model -> {
				try {
					//TODO unnecessary use of Reflection - needs refactoring
					String value = (String) RetailScratchPadModel.class.getField(metric).get(model);
					metricDateValueModel.getDatesAndValues().add(new DateAndValueModel(model.getDownloadDate(), value));
				} catch (NoSuchFieldException | IllegalAccessException e) {
					LOGGER.error(e.getMessage(), e);
				}
			});
			metricDateValueModels.add(metricDateValueModel);
		});

		RetailScratchpadDataModel retailScratchpadDataModel = new RetailScratchpadDataModel();
		retailScratchpadDataModel.setChartData(RetailScratchPadModel.generateCsvModel(models));
		retailScratchpadDataModel.setMetricDateValues(metricDateValueModels);

		return retailScratchpadDataModel;
	}

	//TODO: forced to use a Transaction here due to underlying repository using a Temp table - Needs to shift to CTE
	@Override
	public RetailScratchpadDataModel getScratchPadDataAggBUs(RetailScratchPadFilter filter, String aggBUIds) {

		List<RetailScratchPadModel> models = transactionHandler.runInTransaction(() -> scratchpadRepository.getScratchPadDataAggBU(filter,aggBUIds));

		List<RetailScratchpadMetricDateValueModel> metricDateValueModels = new ArrayList<>();

		List<String> metrics = Arrays.asList("orderedRevenue", "orderedUnits", "shippedCogs", "shippedUnits", "shippedRevenue",
				"averageSellingPrice", "unitsInStock", "attributedSales14d", "attributedUnits14d", "salesPercent", "clicks", "spend",
				"cpc", "cpa", "glanceViews", "sbSales", "sbSpend", "sdSales", "sdSpend",
				"conversionRate");

		metrics.forEach(metric -> {
			RetailScratchpadMetricDateValueModel metricDateValueModel = new RetailScratchpadMetricDateValueModel();
			metricDateValueModel.setMetric(metric);
			metricDateValueModel.setDatesAndValues(new ArrayList<>());
			models.forEach(model -> {
				try {
					String value = (String) RetailScratchPadModel.class.getField(metric).get(model);
					metricDateValueModel.getDatesAndValues().add(new DateAndValueModel(model.getDownloadDate(), value));
				} catch (NoSuchFieldException | IllegalAccessException e) {
					LOGGER.error(e.getMessage(), e);
				}
			});
			metricDateValueModels.add(metricDateValueModel);
		});

		RetailScratchpadDataModel retailScratchpadDataModel = new RetailScratchpadDataModel();
		retailScratchpadDataModel.setChartData(RetailScratchPadModel.generateCsvModel(models));
		retailScratchpadDataModel.setMetricDateValues(metricDateValueModels);

		return retailScratchpadDataModel;
	}

	//TODO: forced to use a Transaction here due to underlying repository using a Temp table - Needs to shift to CTE
	@Override
	public List<RetailAsinLevelScratchpadModel> getAsinLevelScratchpadData(RetailScratchPadFilter filter) {
		return transactionHandler.runInTransaction(() -> scratchpadRepository.getAsinScratchpadData(filter));
	}

	//TODO: forced to use a Transaction here due to underlying repository using a Temp table - Needs to shift to CTE
	@Override
	public List<RetailAsinLevelScratchpadModel> getAsinLevelScratchpadDataAggBU(RetailScratchPadFilter filter, String aggBU) {
		return transactionHandler.runInTransaction(() -> scratchpadRepository.getAsinScratchpadDataAggBU(filter, aggBU));
	}

}