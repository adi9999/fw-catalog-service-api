package com.flywheel.catalog.resource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;
import com.flywheel.catalog.api.model.roundup.AsinInfoModel;
import com.flywheel.catalog.api.model.scratchpad.RetailAsinLevelScratchpadModel;
import com.flywheel.catalog.api.model.scratchpad.RetailScratchpadDataModel;
import com.flywheel.catalog.api.model.scratchpad.SummaryChangeModel;
import com.flywheel.catalog.api.model.slicer.SlicerAggregateResponseModel;
import com.flywheel.catalog.api.model.slicer.SlicerAsinGroupValuesModel;
import com.flywheel.catalog.api.model.summarytable.SummaryTableModel;
import com.flywheel.catalog.api.model.summarytable.SummaryTableResponseModel;
import com.flywheel.catalog.api.service.RetailSlicerService;
import com.flywheel.catalog.resource.mapper.retailscratchpad.RetailScratchpadDataResourceMapper;
import com.flywheel.catalog.resource.mapper.retailscratchpad.SummaryTableResponseResourceMapper;
import com.flywheel.catalog.resource.mapper.slicer.SlicerAggregateResponseResourceMapper;
import com.flywheel.catalog.resource.mapper.slicer.SlicerAsinGroupValuesResourceMapper;
import com.flywheel.catalog.resource.model.scratchpad.RetailAsinLevelScratchpadResourceModel;
import com.flywheel.catalog.resource.model.slicer.SlicerAggregateResponseResourceModel;
import com.flywheel.catalog.resource.model.slicer.SlicerAsinGroupValuesResourceModel;
import com.flywheel.commons.context.TransactionContextFilter;
import com.flywheel.commons.datatype.ComparisonType;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.filter.MetricFilter;
import com.flywheel.commons.filter.RetailSlicerFilter;
import com.flywheel.commons.filter.RetailSummaryFilter;
import com.flywheel.commons.model.MonthlyTargetRequest;
import com.flywheel.commons.model.MonthlyTargetResponse;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.concurrent.ConcurrentTaskExecutor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.flywheel.catalog.api.service.RetailScratchPadService;
import com.flywheel.commons.filter.RetailScratchPadFilter;
import com.flywheel.commons.security.FlywheelUserDetails;
import springfox.documentation.annotations.ApiIgnore;

/**
 * @author fmushtaq
 *
 */
@RestController
@RequestMapping(RetailScratchPadResource.RESOURCE_PATH)
public class RetailScratchPadResource {

	public static final String RESOURCE_PATH = "/scratchpad";

	@Autowired
	private RetailScratchPadService scratchPadService;

	@Autowired
	private RetailScratchpadDataResourceMapper scratchpadMapper;

	@Autowired
	private RetailSlicerService retailSlicerService;

	@Autowired
	private SlicerAggregateResponseResourceMapper slicerAggregateResponseResourceMapper;

	@Autowired
	private SummaryTableResponseResourceMapper summaryTableResponseResourceMapper;

	@Autowired
	private SlicerAsinGroupValuesResourceMapper slicerAsinGroupValuesResourceMapper;

	@Autowired
	@Qualifier("asynchWebConcurrentTaskExecutor")
	private ConcurrentTaskExecutor asynchWebConcurrentTaskExecutor;

	/**
	 * Retrieves Retail Slicer data aggregated on ASIN as per provided filter attributes.
	 * The result is paginated as per provided paging attributes.
	 *
	 * @param filter The filter of type RetailSlicerFilter
	 *
	 * @return ResponseEntity<>
	 */
	@RequestMapping(value = "/slicer/grid", method = RequestMethod.POST)
	public ResponseEntity<?> getPaginatedRetailSlicerData(@RequestBody RetailSlicerFilter filter,
														  @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());

		PaginationList<SlicerAsinGroupValuesModel> models = retailSlicerService.getPaginatedAsinDataByFilter(filter);

		PaginationList<SlicerAsinGroupValuesResourceModel> paginationList = new PaginationList<>();
		paginationList.setItems(slicerAsinGroupValuesResourceMapper.toResourceModels(models.getItems()));
		paginationList.setMeta(models.getMeta());

		return new ResponseEntity<>(paginationList, HttpStatus.OK);
	}

	/**
	 * Retrieves Retail Slicer data aggregated on ASIN as per provided filter attributes.
	 * The result is paginated as per provided paging attributes.
	 *
	 * @param filter The filter of type RetailSlicerFilter
	 *
	 * @return ResponseEntity<>
	 */
	@RequestMapping(value = "/slicer/grid/aggbus", method = RequestMethod.POST)
	public ResponseEntity<?> getPaginatedRetailSlicerDataAggBU(@RequestBody RetailSlicerFilter filter) {

		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
		String currencyCode = TransactionContextFilter.getUserContext().getCurrencyContext();
		filter.setCurrencyCode(currencyCode);

		PaginationList<SlicerAsinGroupValuesModel> models = retailSlicerService.getPaginatedAsinDataByFilterAggBU(filter, aggBUIds);

		PaginationList<SlicerAsinGroupValuesResourceModel> paginationList = new PaginationList<>();
		paginationList.setItems(slicerAsinGroupValuesResourceMapper.toResourceModels(models.getItems()));
		paginationList.setMeta(models.getMeta());

		return new ResponseEntity<>(paginationList, HttpStatus.OK);
	}


	/**
	 * Retrieves Retail Slicer data as per provided filter attributes
	 *
	 * @param filter
	 *
	 * @return
	 */
	@RequestMapping(value = "/slicer/chart", method = RequestMethod.POST)
	public ResponseEntity<?> getRetailSlicerData(@RequestBody RetailSlicerFilter filter,
												 @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());

		SlicerAggregateResponseModel model = retailSlicerService.getSegmentAggregatedData(filter);

		SlicerAggregateResponseResourceModel resourceModel= slicerAggregateResponseResourceMapper.toResourceModel(model);

		return new ResponseEntity<>(resourceModel, HttpStatus.OK);
	}

	/**
	 * Retrieves Retail Slicer data for Multi BU as per provided filter attributes
	 *
	 * @param filter
	 *
	 * @return
	 */
	@RequestMapping(value = "/slicer/chart/aggbus", method = RequestMethod.POST)
	public ResponseEntity<?> getRetailSlicerDataAggBU(@RequestBody RetailSlicerFilter filter) {

		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
		String currencyCode = TransactionContextFilter.getUserContext().getCurrencyContext();
		filter.setCurrencyCode(currencyCode);

		SlicerAggregateResponseModel model = retailSlicerService.getSegmentAggregatedDataAggBU(filter, aggBUIds);

		SlicerAggregateResponseResourceModel resourceModel= slicerAggregateResponseResourceMapper.toResourceModel(model);

		return new ResponseEntity<>(resourceModel, HttpStatus.OK);
	}

	/**
	 * Retrieves asin chart data records based on provided filter attributes
	 *
	 * @param filter
	 *
	 * @return
	 */
	@RequestMapping(method = RequestMethod.POST)
	public ResponseEntity<?> getScratchPad(@RequestBody RetailScratchPadFilter filter,
										   @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());

		if(filter.getRequiresAsinLevel()) {
			List<RetailAsinLevelScratchpadModel> models = scratchPadService.getAsinLevelScratchpadData(filter);
			return new ResponseEntity<>(getAsinLevelResourceModels(models), HttpStatus.OK);
		} else {
			RetailScratchpadDataModel model = scratchPadService.getScratchPadData(filter);
			return new ResponseEntity<>(scratchpadMapper.toResourceModel(model), HttpStatus.OK);
		}
	}

	/**
	 * Retrieves asin chart data recordsn for Multi BU based on provided filter attributes
	 *
	 * @param filter
	 *
	 * @return
	 */

	@RequestMapping(value = "/aggbus", method = RequestMethod.POST)
	public ResponseEntity<?> getScratchPadAggBUs(@RequestBody RetailScratchPadFilter filter) {

		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
		String currencyCode = TransactionContextFilter.getUserContext().getCurrencyContext();
		filter.setCurrencyCode(currencyCode);

		if(filter.getRequiresAsinLevel()) {
			List<RetailAsinLevelScratchpadModel> models = scratchPadService.getAsinLevelScratchpadDataAggBU(filter, aggBUIds);
			return new ResponseEntity<>(getAsinLevelResourceModels(models), HttpStatus.OK);
		} else {
			RetailScratchpadDataModel model = scratchPadService.getScratchPadDataAggBUs(filter,aggBUIds);
			return new ResponseEntity<>(scratchpadMapper.toResourceModel(model), HttpStatus.OK);
		}
	}

	@RequestMapping(value = "/summary", method = RequestMethod.POST)
	public ResponseEntity<?> getRetailSummaryTableData(@RequestBody RetailSummaryFilter filter,
													   @ApiIgnore @AuthenticationPrincipal FlywheelUserDetails userDetails) throws ExecutionException, InterruptedException {

		userDetails.validateBusinessUnit(filter.getBusinessUnitId());

		RetailSummaryFilter prevFilter = filter.getPreviousFilter();

		CompletableFuture<List<SummaryTableModel>> currentYearFuture =
				CompletableFuture.supplyAsync(() -> retailSlicerService.getRetailSummaryTableData(filter), asynchWebConcurrentTaskExecutor);

		CompletableFuture<List<SummaryTableModel>> lastYearFuture =
				CompletableFuture.supplyAsync(() -> retailSlicerService.getRetailSummaryTableData(prevFilter), asynchWebConcurrentTaskExecutor);

		CompletableFuture<Pair<List<SummaryTableModel>, List<SummaryTableModel>>> aggFuture =
				CompletableFuture.allOf(new CompletableFuture[]{currentYearFuture, lastYearFuture}).thenApply(
						v -> Pair.of(currentYearFuture.join(), lastYearFuture.join())
				);
		Pair<List<SummaryTableModel>, List<SummaryTableModel>> summaries =
				aggFuture.get();

		List<SummaryTableResponseModel> summaryTableResponseModels = calculateChange(summaries.getLeft(),summaries.getRight(),filter);

		return new ResponseEntity<>(summaryTableResponseModels, HttpStatus.OK);
	}


	/**
	 * Retrieves Retail Scratchpad Summary data records for Multi BU based on provided filter attributes
	 *
	 * @param filter
	 *
	 * @return
	 */

	@RequestMapping(value = "/summary/aggbus", method = RequestMethod.POST)
	public ResponseEntity<?> getRetailSummaryTableDataAggBU(@RequestBody RetailSummaryFilter filter) throws ExecutionException, InterruptedException {


		String aggBUIds = TransactionContextFilter.getUserContext().getValidatedBusinessUnitsAsString();
		String currencyCode = TransactionContextFilter.getUserContext().getCurrencyContext();
		filter.setCurrencyCode(currencyCode);

		RetailSummaryFilter prevFilter = filter.getPreviousFilter();

		CompletableFuture<List<SummaryTableModel>> currentYearFuture =
				CompletableFuture.supplyAsync(() -> retailSlicerService.getRetailSummaryTableDataAggBU(filter,aggBUIds), asynchWebConcurrentTaskExecutor);

		CompletableFuture<List<SummaryTableModel>> lastYearFuture =
				CompletableFuture.supplyAsync(() -> retailSlicerService.getRetailSummaryTableDataAggBU(prevFilter,aggBUIds), asynchWebConcurrentTaskExecutor);

		CompletableFuture<Pair<List<SummaryTableModel>, List<SummaryTableModel>>> aggFuture =
				CompletableFuture.allOf(new CompletableFuture[]{currentYearFuture, lastYearFuture}).thenApply(
						v -> Pair.of(currentYearFuture.join(), lastYearFuture.join())
				);
		Pair<List<SummaryTableModel>, List<SummaryTableModel>> summaries =
				aggFuture.get();

		List<SummaryTableResponseModel> summaryTableResponseModels = calculateChangeAggBU(summaries.getLeft(),summaries.getRight(),filter);

		return new ResponseEntity<>(summaryTableResponseModels, HttpStatus.OK);
	}

	private List<SummaryTableResponseModel> calculateChange(List<SummaryTableModel> current, List<SummaryTableModel> prev, RetailSummaryFilter filter) {
		List<SummaryTableResponseModel> summaryTableResponseModels = new ArrayList<>();

		List<String> allGroupByValue = new ArrayList<>();

		for (SummaryTableModel currModel : current) {
			if(!allGroupByValue.contains(currModel.getGroupBy())){
				if(currModel.getGroupBy()!=null)
					allGroupByValue.add(currModel.getGroupBy());
				else {
					if(!allGroupByValue.contains("Unassigned"))
						allGroupByValue.add("Unassigned");
					currModel.setGroupBy("Unassigned");
				}

			}
		}

		for (SummaryTableModel currModel : prev) {
			if(!allGroupByValue.contains(currModel.getGroupBy())){
				if(currModel.getGroupBy()!=null)
					allGroupByValue.add(currModel.getGroupBy());
				else {
					if(!allGroupByValue.contains("Unassigned"))
						allGroupByValue.add("Unassigned");
					currModel.setGroupBy("Unassigned");
				}
			}
		}

		for(String value : allGroupByValue){
			SummaryTableModel currentSummary = getValueDetail(current,value);
			SummaryTableModel prevSummary = getValueDetail(prev,value);

			if(checkIfSummaryDataAvailable(currentSummary)){
				SummaryTableResponseModel summaryTableResponseModel = new SummaryTableResponseModel();
				summaryTableResponseModel.setSummary(currentSummary);
				if(checkIfSummaryDataAvailable(currentSummary) && checkIfSummaryDataAvailable(prevSummary)){
					summaryTableResponseModel.setPreviousSummary(prevSummary);
					summaryTableResponseModel.setChangeMap(changeMapCalculation(filter.getComparisonType(), currentSummary, prevSummary));
				}
				summaryTableResponseModels.add(summaryTableResponseModel);
			}
		}

		List<SummaryTableModel> filteredModels =
				applyMetricFilter(
						summaryTableResponseModels.stream().map(SummaryTableResponseModel::getSummary).collect(Collectors.toList()),
						filter);

		List<SummaryTableResponseModel> selectedAggregatedSummary =
				summaryTableResponseModels.stream().filter(t -> filteredModels.stream().anyMatch(k -> t.getSummary().correlatesWith(k))).collect(Collectors.toList());

		List<SummaryTableResponseModel> filteredAggregatedSummary = applyMetricFilterOnChanges(selectedAggregatedSummary, filter);

		filteredAggregatedSummary.add(getAggregatedTotal(filteredAggregatedSummary,filter));

		return filteredAggregatedSummary;
	}

	private List<SummaryTableResponseModel> calculateChangeAggBU(List<SummaryTableModel> current, List<SummaryTableModel> prev, RetailSummaryFilter filter) {
		List<SummaryTableResponseModel> summaryTableResponseModels = new ArrayList<>();

		List<Pair<String,String>> allGroupByValue = new ArrayList<>();

		for (SummaryTableModel currModel : current) {
			if(!allGroupByValue.contains(Pair.of(currModel.getGroupBy(),currModel.getBusinessUnitName()))){
				if(currModel.getGroupBy()!=null)
					allGroupByValue.add(Pair.of(currModel.getGroupBy(),currModel.getBusinessUnitName()));
				else {
					if(!allGroupByValue.contains(Pair.of("Unassigned","Unassigned")))
						allGroupByValue.add(Pair.of("Unassigned","Unassigned"));
					currModel.setGroupBy("Unassigned");
				}

			}
		}

		for (SummaryTableModel currModel : prev) {
			if(!allGroupByValue.contains(Pair.of(currModel.getGroupBy(),currModel.getBusinessUnitName()))){
				if(currModel.getGroupBy()!=null)
					allGroupByValue.add(Pair.of(currModel.getGroupBy(),currModel.getBusinessUnitName()));
				else {
					if(!allGroupByValue.contains(Pair.of("Unassigned","Unassigned")))
						allGroupByValue.add(Pair.of("Unassigned","Unassigned"));
					currModel.setGroupBy("Unassigned");
				}
			}
		}

		for(Pair<String,String> groupByAndBU : allGroupByValue){
			SummaryTableModel currentSummary = getValueDetailAggBU(current,groupByAndBU);
			SummaryTableModel prevSummary = getValueDetailAggBU(prev,groupByAndBU);

			if(checkIfSummaryDataAvailable(currentSummary)){
				SummaryTableResponseModel summaryTableResponseModel = new SummaryTableResponseModel();
				summaryTableResponseModel.setSummary(currentSummary);
				if(checkIfSummaryDataAvailable(currentSummary) && checkIfSummaryDataAvailable(prevSummary)){
					summaryTableResponseModel.setPreviousSummary(prevSummary);
					summaryTableResponseModel.setChangeMap(changeMapCalculation(filter.getComparisonType(), currentSummary, prevSummary));
				}
				summaryTableResponseModels.add(summaryTableResponseModel);
			}
		}

		List<SummaryTableModel> filteredModels =
				applyMetricFilter(
						summaryTableResponseModels.stream().map(SummaryTableResponseModel::getSummary).collect(Collectors.toList()),
						filter);

		List<SummaryTableResponseModel> selectedAggregatedSummary =
				summaryTableResponseModels.stream().filter(t -> filteredModels.stream().anyMatch(k -> t.getSummary().correlatesWith(k))).collect(Collectors.toList());

		List<SummaryTableResponseModel> filteredAggregatedSummary = applyMetricFilterOnChanges(selectedAggregatedSummary, filter);


		filteredAggregatedSummary.add(getAggregatedTotal(filteredAggregatedSummary,filter));

		return filteredAggregatedSummary;
	}

	private List<SummaryTableModel> applyMetricFilter(List<SummaryTableModel> currentSummary, RetailSummaryFilter filter) {
		if (filter.getMetricFilters() == null || filter.getMetricFilters().size() == 0) {
			return currentSummary;
		}
		Set<SummaryTableModel> filteredSummarySet = new HashSet<>();
		List<String> stringComparison = List.of("segmentationValue", "businessUnitName", "asinTitle");

		for (MetricFilter mf : filter.getMetricFilters()) {
			filteredSummarySet.clear();

			if (stringComparison.contains(mf.getColumn())) {

				for (SummaryTableModel summary : currentSummary) {

					if (mf.getColumn().equals("segmentationValue") && mf.filterStringComparison(summary.getGroupBy())) {
						filteredSummarySet.add(summary);
					} else if (mf.getColumn().equals("businessUnitName") && mf.filterStringComparison(summary.getBusinessUnitName())) {
						filteredSummarySet.add(summary);
					} else if (mf.getColumn().equals("asinTitle") && mf.filterStringComparison(summary.getAsinTitle())) {
						filteredSummarySet.add(summary);
					}
				}
			} else {
				for (SummaryTableModel summary : currentSummary) {
					Number filterValue = summary.getPropertyValue(mf.getColumn());
					if (mf.filterNumericComparison(filterValue)) {
						filteredSummarySet.add(summary);
					}
				}
			}
			currentSummary.removeIf(t ->
					!filteredSummarySet.contains(t));
		}
		return currentSummary;
	}

	private List<SummaryTableResponseModel> applyMetricFilterOnChanges(List<SummaryTableResponseModel> summaryTableResponseModel
			, RetailSummaryFilter filter) {
		if (filter.getMetricChangeFilters() == null || filter.getMetricChangeFilters().size() == 0) {
			return summaryTableResponseModel;
		}
		Set<SummaryTableResponseModel> filteredSet = new HashSet<>();
		List<String> stringComparison = List.of("segmentationValue","businessUnitName");

		for(MetricFilter mf: filter.getMetricChangeFilters())
		{
			if(!stringComparison.contains(mf.getColumn())
					&& !mf.getColumn().equals("segmentationValueId")
					&& !mf.getColumn().equals("businessUnitId")
			)
				filteredSet.clear();
			{
				summaryTableResponseModel.forEach(summary->
						{
							Map<String, SummaryChangeModel> percentageMap = summary.getChangeMap();
							SummaryChangeModel metricChangeModel = percentageMap.get(mf.getColumn());
							if(metricChangeModel == null ) {
								if (mf.getValue() != null) {
									double value = Double.parseDouble(mf.getValue());
									if (value == 0.0 && summary.getSummary() != null)
										filteredSet.add(summary);
								}
							}
							else
							{
								Number filterValue = metricChangeModel.getChangeValue();

								if (mf.filterNumericComparison(filterValue)) {
									filteredSet.add(summary);
								}
							}
						}
				);
			}
			summaryTableResponseModel.removeIf(t->
					!filteredSet.contains(t)
			);
		}

		return summaryTableResponseModel;
	}

	private List<SummaryTableResponseModel> calculateHomeChange(List<SummaryTableModel> current, List<SummaryTableModel> prev, RetailSummaryFilter filter) {
		List<SummaryTableResponseModel> summaryTableResponseModels = new ArrayList<>();
		summaryTableResponseModels.add(getHomeAggregatedTotal(current,prev,filter));
		return summaryTableResponseModels;
	}

	private SummaryTableResponseModel getAggregatedTotal(List<SummaryTableResponseModel> aggregatedSummary,RetailSummaryFilter filter)
	{
		SummaryTableResponseModel aggregatedSlicerSummaryModel= new SummaryTableResponseModel();

		List<SummaryTableModel> currentSummary = aggregatedSummary.stream().map(SummaryTableResponseModel::getSummary).collect(Collectors.toList());

		SummaryTableModel currTotal = getGrandTotal(currentSummary);

		aggregatedSlicerSummaryModel.setSummary(currTotal);

		List<SummaryTableModel> previousSummary = aggregatedSummary.stream().map(SummaryTableResponseModel::getPreviousSummary)
				.filter(Objects::nonNull).collect(Collectors.toList());
		SummaryTableModel prevTotal = getGrandTotal(previousSummary);

		aggregatedSlicerSummaryModel.setPreviousSummary(prevTotal);

		Map<String, SummaryChangeModel> changeMap = changeMapCalculation(filter.getComparisonType(),currTotal,prevTotal);
		aggregatedSlicerSummaryModel.setChangeMap(changeMap);

		return aggregatedSlicerSummaryModel;

	}

	private SummaryTableResponseModel getHomeAggregatedTotal(List<SummaryTableModel> currentSummary,List<SummaryTableModel> previousSummary, RetailSummaryFilter filter)
	{
		SummaryTableResponseModel aggregatedSlicerSummaryModel= new SummaryTableResponseModel();



		SummaryTableModel currTotal = getGrandTotal(currentSummary);

		aggregatedSlicerSummaryModel.setSummary(currTotal);


		SummaryTableModel prevTotal = getGrandTotal(previousSummary);

		aggregatedSlicerSummaryModel.setPreviousSummary(prevTotal);

		Map<String, SummaryChangeModel> changeMap = changeMapCalculation(filter.getComparisonType(),currTotal,prevTotal);
		aggregatedSlicerSummaryModel.setChangeMap(changeMap);

		return aggregatedSlicerSummaryModel;

	}

	public static SummaryTableModel getGrandTotal(List<SummaryTableModel> summaryModels ) {
		SummaryTableModel totalModel = getTotal(summaryModels);
		totalModel.setGroupBy("Grand Total");
		return totalModel;
	}

	public static SummaryTableModel getHomeGrandTotal(List<SummaryTableModel> summaryModels ) {
		SummaryTableModel totalModel = getHomeTotal(summaryModels);
		totalModel.setGroupBy("Grand Total");
		return totalModel;
	}

	public static SummaryTableModel getTotal(List<SummaryTableModel> summaryModels) {

		SummaryTableModel total = new SummaryTableModel();

		summaryModels.forEach(t -> {
			total.setGlanceViews((total.getGlanceViews() == null ? 0 : total.getGlanceViews()) + (t.getGlanceViews() == null ? 0 : t.getGlanceViews()));
			total.setShippedCogs((total.getShippedCogs() == null ? 0 : total.getShippedCogs()) + (t.getShippedCogs() == null ? 0 : t.getShippedCogs()));
			total.setOrderedRevenue((total.getOrderedRevenue() == null ? 0 : total.getOrderedRevenue()) + (t.getOrderedRevenue() == null ? 0 : t.getOrderedRevenue()));
			total.setOrderedUnits((total.getOrderedUnits() == null ? 0 : total.getOrderedUnits()) + (t.getOrderedUnits() == null ? 0 : t.getOrderedUnits()));
			total.setClicks((total.getClicks() == null ? 0 : total.getClicks()) + (t.getClicks() == null ? 0 : t.getClicks()));
			total.setWeightedRepOosNumerator((total.getWeightedRepOosNumerator() == null ? 0 : total.getWeightedRepOosNumerator()) + (t.getWeightedRepOosNumerator() == null ? 0 : t.getWeightedRepOosNumerator()));
			total.setWeightedRepOosDenominator((total.getWeightedRepOosDenominator() == null ? 0 : total.getWeightedRepOosDenominator()) + (t.getWeightedRepOosDenominator() == null ? 0 : t.getWeightedRepOosDenominator()));
			total.setLostOpportunity((total.getLostOpportunity() == null ? 0 : total.getLostOpportunity()) + (t.getLostOpportunity() == null ? 0 : t.getLostOpportunity()));
			total.setLbbLostOpportunity((total.getLbbLostOpportunity() == null ? 0 : total.getLbbLostOpportunity()) + (t.getLbbLostOpportunity() == null ? 0 : t.getLbbLostOpportunity()));
			total.setSpSpend((total.getSpSpend() == null ? 0 : total.getSpSpend()) + (t.getSpSpend() == null ? 0 : t.getSpSpend()));
			total.setShippedUnits((total.getShippedUnits() == null ? 0 : total.getShippedUnits()) + (t.getShippedUnits() == null ? 0 : t.getShippedUnits()));
			total.setShippedRevenue((total.getShippedRevenue() == null ? 0 : total.getShippedRevenue()) + (t.getShippedRevenue() == null ? 0 : t.getShippedRevenue()));
			total.setUnitsInStock((total.getUnitsInStock() == null ? 0 : total.getUnitsInStock()) + (t.getUnitsInStock() == null ? 0 : t.getUnitsInStock()));
			total.setAttributedSales14d((total.getAttributedSales14d() == null ? 0 : total.getAttributedSales14d()) + (t.getAttributedSales14d() == null ? 0 : t.getAttributedSales14d()));
			total.setAttributedUnits14d((total.getAttributedUnits14d() == null ? 0 : total.getAttributedUnits14d()) + (t.getAttributedUnits14d() == null ? 0 : t.getAttributedUnits14d()));
			total.setAttributedConversion((total.getAttributedConversion() == null ? 0 : total.getAttributedConversion()) + (t.getAttributedConversion() == null ? 0 : t.getAttributedConversion()));
			total.setTotalOrderItems((total.getTotalOrderItems() == null ? 0 : total.getTotalOrderItems()) + (t.getTotalOrderItems() == null ? 0 : t.getTotalOrderItems()));
			total.setTotalPageviews((total.getTotalPageviews() == null ? 0 : total.getTotalPageviews()) + (t.getTotalPageviews() == null ? 0 : t.getTotalPageviews()));
			total.setTotalSessions((total.getTotalSessions() == null ? 0 : total.getTotalSessions()) + (t.getTotalSessions() == null ? 0 : t.getTotalSessions()));
			total.setBuyBoxPercentage((total.getBuyBoxPercentage() == null ? 0 : total.getBuyBoxPercentage()) + (t.getBuyBoxPercentage() == null ? 0 : t.getBuyBoxPercentage()));

		});
		total.setSalesPercent(getRatio(total.getAttributedSales14d(),total.getOrderedRevenue())*100);
		total.setConversionRate(getRatio(total.getOrderedUnits(),total.getGlanceViews())*100);
		total.setAverageSellingPrice(getRatio(total.getShippedRevenue(),total.getShippedUnits()));
		total.setCpc(getRatio(total.getSpSpend(),total.getClicks()));
		total.setWeightedRepOos(getRatio(total.getWeightedRepOosNumerator(),total.getWeightedRepOosDenominator()));
		total.setCpa(getRatio(total.getSpSpend(),total.getAttributedConversion()));
		if(summaryModels.size()>0)
		{
			total.setBuyBoxPercentage((total.getBuyBoxPercentage() == null ? 0 : total.getBuyBoxPercentage())/summaryModels.size());
		}

		return total;

	}

	public static SummaryTableModel getHomeTotal(List<SummaryTableModel> summaryModels) {

		SummaryTableModel total = new SummaryTableModel();

		summaryModels.forEach(t -> {
			total.setGlanceViews((total.getGlanceViews() == null ? 0 : total.getGlanceViews()) + (t.getGlanceViews() == null ? 0 : t.getGlanceViews()));
			total.setOrderedUnits((total.getOrderedUnits() == null ? 0 : total.getOrderedUnits()) + (t.getOrderedUnits() == null ? 0 : t.getOrderedUnits()));
		});

		total.setConversionRate(getRatio(total.getOrderedUnits(),total.getGlanceViews())*100);

		return total;

	}

	private static Map<String, SummaryChangeModel> changeMapCalculation(ComparisonType periodComparison, SummaryTableModel currentTotal,
																		SummaryTableModel previousTotal) {

		Set<String> properties = SummaryTableModel.getComparisonProperties();
		Map<String, SummaryChangeModel> changeMap = new HashMap<>();
		for (String property : properties) {
			BigDecimal changeDecimal = SummaryTableModel.getChange(
					periodComparison,
					currentTotal,
					previousTotal,
					property
			);
			if (changeDecimal != null){
				SummaryChangeModel changeModel =
						new SummaryChangeModel(changeDecimal.doubleValue(),periodComparison,property);
				changeMap.put(property, changeModel);
			}
		}

		return changeMap;
	}

	private SummaryTableModel getValueDetail(List<SummaryTableModel> model, String value) {

		SummaryTableModel response = new SummaryTableModel();
		for(SummaryTableModel summaryTableModel : model){
			if(summaryTableModel.getGroupBy().equals(value)){
				response = summaryTableModel;
				break;
			}
		}
		return response;
	}

	private SummaryTableModel getValueDetailAggBU(List<SummaryTableModel> model, Pair<String,String> value) {

		SummaryTableModel response = new SummaryTableModel();
		for(SummaryTableModel summaryTableModel : model){
			if(summaryTableModel.getGroupBy().equals(value.getLeft())  && summaryTableModel.getBusinessUnitName().equals(value.getRight())){
				response = summaryTableModel;
				break;
			}
		}
		return response;
	}

	private List<RetailAsinLevelScratchpadResourceModel> getAsinLevelResourceModels(List<RetailAsinLevelScratchpadModel> models) {

		List<RetailAsinLevelScratchpadResourceModel> results = new ArrayList<>();

		models.stream().collect(Collectors.groupingBy(x ->
						new AsinInfoModel.AsinInfoModelBuilder(x.getAsinId(), x.getAsin(), x.getAsinTitle(), x.getClientAccountName())
								.setBusinessUNit(x.getBusinessUnit()).setBusinessUnitId(x.getBusinessUnitId()).build()
				)).
				forEach((key, value) -> {

					RetailAsinLevelScratchpadResourceModel resourceModel = new RetailAsinLevelScratchpadResourceModel();
					resourceModel.setAsinId(key.getAsinId());
					resourceModel.setAsin(key.getAsin());
					resourceModel.setTitle(key.getAsinTitle());
					resourceModel.setClientAccountName(key.getClientAccountName());
					resourceModel.setBusinessUnitId(key.getBusinessUnitId());
					resourceModel.setBusinessUnit(key.getBusinessUNit());
					value.sort(Comparator.comparing(x -> LocalDate.parse(x.getDownloadDate(),
							DateTimeFormatter.ofPattern("yyyy-MM-dd"))));

					resourceModel.getAsinScratchpadData().getAttributedPercentRetail().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getAttributedPercentRetail).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getAttributedSales14dOtherSku().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getAttributedSales14dOtherSku).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getAttributedSales14dSameSku().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getAttributedSales14dSameSku).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getAvgSellingOrObservedPrice().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getAverageSellingPrice).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getChangeConversion().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getChangeConversion).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getChangeGlanceViews().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getChangeGlanceViews).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getDownloadDate().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getDownloadDate).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getOrderedRevenue().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getOrderedRevenue).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getPcogs().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getShippedCogs).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getOrderedUnit().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getOrderedUnits).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getShippedUnit().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getShippedUnits).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getRepOOS().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getRepOos).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getLbbPrice().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getLbbPrice).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getClicks().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getClicks).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getSpend().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getSpend).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getCpa().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getCpa).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getCpc().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getCpc).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getAttributedUnits14d().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getAttributedUnits14d).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getShippedRevenue().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getShippedRevenue).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getUnitsInStock().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getUnitsInStock).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getGlanceViews().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getGlanceViews).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getLostOpportunity().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getLostOpportunity).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getWeightedRepOos().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getWeightedRepOos).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getLbbLostOpportunity().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getLbbLostOpportunity).collect(Collectors.toList()));
					resourceModel.getAsinScratchpadData().getProcurableOOS().
							addAll(value.stream().map(RetailAsinLevelScratchpadModel::getProcurableOOS).collect(Collectors.toList()));

					results.add(resourceModel);
				});

		return results;
	}
	public Boolean checkIfSummaryDataAvailable(SummaryTableModel summary) {
		if(summary.getGroupBy() == null && summary.getSegmentationValueId() == null)
		{
			return false;
		}else{
			return true;
		}
	}

	public static double getRatio(Double d1, Double d2) {
		if (d1 == null || d2 == null || d2.equals(0d)) {
			return 0;
		} else {
			return d1 / d2;
		}
	}


}
