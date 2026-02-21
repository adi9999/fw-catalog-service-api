package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.slicer.*;
import com.flywheel.catalog.api.model.summarytable.SummaryTableModel;
import com.flywheel.catalog.api.repository.RetailSlicerRepository;
import com.flywheel.catalog.api.service.RetailSlicerService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.datatype.SliceType;
import com.flywheel.commons.filter.RetailSlicerFilter;
import com.flywheel.commons.filter.RetailSummaryFilter;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.util.FlywheelUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author akhawar
 */

@Service
public class RetailSlicerServiceImpl implements RetailSlicerService {

	@Autowired
	@Qualifier("RedshiftTransactionHandler")
	private TransactionHandler transactionHandler;

	@Autowired
	private RetailSlicerRepository retailSlicerRepository;

	@Override
	public PaginationList<SlicerAsinGroupValuesModel> getPaginatedAsinDataByFilter(RetailSlicerFilter filter) {

		//TODO: forced to use a Transaction due to dependency on temp table - needs to switch to CTE
		final Pair<Long, List<SlicerDataModel>> countAndRecords =
				transactionHandler.runInTransaction(() -> retailSlicerRepository.getAggregatedAsinDataByFilter(filter));

		final List<SlicerAsinGroupValuesModel> resultModels = new ArrayList<>();

		List<String> dateKeys = new ArrayList<>();
		countAndRecords.getValue().forEach(slicerDataModel -> {
			SlicerAsinGroupValuesModel model = new SlicerAsinGroupValuesModel();
			model.setAsinId(slicerDataModel.getAsinId());
			model.setAsin(slicerDataModel.getAsin());
			model.setAsinTitle(slicerDataModel.getAsinTitle());
			model.setClientAccountName(slicerDataModel.getClientAccountName());
			List<SlicerValuePercentageModel> dateValues = new ArrayList<>();
			slicerDataModel.getDateValues()
					.forEach((key, value) -> {
						dateValues.add(new SlicerValuePercentageModel(key, value));
						dateKeys.add(key);
					});
			model.setData(dateValues);
			resultModels.add(model);
		});

		List<String> uniqueDateKeys = dateKeys.stream().distinct().
				sorted(Comparator.comparing(x -> LocalDate.parse(x, DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
				.collect(Collectors.toList());

		if(resultModels != null && resultModels.size()>0)
		{
			resultModels.get(0).setDateKeys(uniqueDateKeys);
		}

		return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(),
				filter.getPagingAttributes().getPageSize(), countAndRecords.getLeft(),
				filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending(),
				resultModels);
	}

	@Override
	public PaginationList<SlicerAsinGroupValuesModel> getPaginatedAsinDataByFilterAggBU(RetailSlicerFilter filter, String aggBUIds) {

		//TODO: forced to use a Transaction due to dependency on temp table - needs to switch to CTE
		final Pair<Long, List<SlicerDataModel>> countAndRecords =
				transactionHandler.runInTransaction(() -> retailSlicerRepository.getAggregatedAsinDataByFilterAggBU(filter, aggBUIds));

		final List<SlicerAsinGroupValuesModel> resultModels = new ArrayList<>();

		List<String> dateKeys = new ArrayList<>();
		countAndRecords.getValue().forEach(slicerDataModel -> {
			SlicerAsinGroupValuesModel model = new SlicerAsinGroupValuesModel();
			model.setAsinId(slicerDataModel.getAsinId());
			model.setBusinessUnitId(slicerDataModel.getBusinessUnitId());
			model.setBusinessUnitName(slicerDataModel.getBusinessUnitName());
			model.setAsin(slicerDataModel.getAsin());
			model.setAsinTitle(slicerDataModel.getAsinTitle());
			model.setClientAccountName(slicerDataModel.getClientAccountName());
			List<SlicerValuePercentageModel> dateValues = new ArrayList<>();
			slicerDataModel.getDateValues()
					.forEach((key, value) -> {
						dateValues.add(new SlicerValuePercentageModel(key, value));
						dateKeys.add(key);
					});
			model.setData(dateValues);
			resultModels.add(model);
		});

		List<String> uniqueDateKeys = dateKeys.stream().distinct().
				sorted(Comparator.comparing(x -> LocalDate.parse(x, DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
				.collect(Collectors.toList());

		if(resultModels != null && resultModels.size()>0)
		{
			resultModels.get(0).setDateKeys(uniqueDateKeys);
		}

		return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(),
				filter.getPagingAttributes().getPageSize(), countAndRecords.getLeft(),
				filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending(),
				resultModels);
	}

	@Override
	public SlicerAggregateResponseModel getSegmentAggregatedData(RetailSlicerFilter filter) {

		//TODO: forced to use a Transaction due to dependency on temp table - needs to switch to CTE
		final List<SlicerDataModel> slicerDataModels =
				transactionHandler.runInTransaction(() -> retailSlicerRepository.getAggregatedMetricDataByFilter(filter));

		final SlicerAggregateResponseModel slicerAggregateResponseModel = new SlicerAggregateResponseModel();

		slicerAggregateResponseModel.setDateKeys(slicerDataModels.stream().map(SlicerDataModel::getDateKey).distinct()
				.sorted(Comparator.comparing(x -> LocalDate.parse(x, DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
				.collect(Collectors.toList()));

		slicerAggregateResponseModel.setSlicerData(new ArrayList<>());

		attachSlicerData
				(
						slicerAggregateResponseModel,
						slicerDataModels,
						filter.getSliceBy(),
						filter.isValueOnlyMetric()
				);

		return slicerAggregateResponseModel;
	}

	@Override
	public SlicerAggregateResponseModel getSegmentAggregatedDataAggBU(RetailSlicerFilter filter, String aggBUIds) {

		//TODO: forced to use a Transaction due to dependency on temp table - needs to switch to CTE
		final List<SlicerDataModel> slicerDataModels =
				transactionHandler.runInTransaction(() -> retailSlicerRepository.getAggregatedMetricDataByFilterAggBU(filter, aggBUIds));

		final SlicerAggregateResponseModel slicerAggregateResponseModel = new SlicerAggregateResponseModel();

		slicerAggregateResponseModel.setDateKeys(slicerDataModels.stream().map(SlicerDataModel::getDateKey).distinct()
				.sorted(Comparator.comparing(x -> LocalDate.parse(x, DateTimeFormatter.ofPattern("yyyy-MM-dd"))))
				.collect(Collectors.toList()));

		slicerAggregateResponseModel.setSlicerData(new ArrayList<>());

		attachSlicerDataAggBU
				(
						slicerAggregateResponseModel,
						slicerDataModels,
						filter.getSliceBy(),
						filter.isValueOnlyMetric()
				);

		return slicerAggregateResponseModel;
	}

	@Override
	public List<SummaryTableModel>  getRetailSummaryTableData(RetailSummaryFilter filter) {
		//TODO: forced to use a Transaction due to dependency on temp table - needs to switch to CTE
		return transactionHandler.runInTransaction(() -> retailSlicerRepository.getRetailSummaryTableData(filter));
	}


	@Override
	public List<SummaryTableModel>  getRetailSummaryTableDataAggBU(RetailSummaryFilter filter, String aggBUIds) {
		//TODO: forced to use a Transaction due to dependency on temp table - needs to switch to CTE
		return transactionHandler.runInTransaction(() -> retailSlicerRepository.getRetailSummaryTableDataAggBU(filter,aggBUIds));
	}

	private void attachSlicerData(final SlicerAggregateResponseModel responseModel,
								  final List<SlicerDataModel> slicerDataModels,
								  final SliceType sliceBy,
								  final Boolean isViewOnlyMetric) {

		Map<Triple<SliceType, Long, String>, List<SlicerDataModel>> dataMap;

		switch (sliceBy) {
			case BY_DISTRIBUTOR_VIEW: //case when grouped on Distributor View
				dataMap = slicerDataModels.
						stream().
						map(t -> {
							if(StringUtils.isBlank(t.getDistributorView()))
								t.setDistributorView("distributorView");
							return t;
						}).
						collect(
								Collectors.groupingBy(
										x -> Triple.of
												(
														SliceType.BY_DISTRIBUTOR_VIEW,
														Integer.valueOf(x.getDistributorView().hashCode()).longValue(),
														x.getDistributorView()
												),
										LinkedHashMap::new,
										Collectors.toList())
						);
				break;

			case BY_ASIN: //case when grouped on ASIN
				dataMap = slicerDataModels.
						stream().
						map(t -> {
							if(StringUtils.isBlank(t.getAsin()))
								t.setAsin("ASIN");

							if(t.getAsinId() == null)
								t.setAsinId(Integer.valueOf(t.getAsin().hashCode()).longValue());

							return t;
						}).
						collect(
								Collectors.groupingBy(
										x -> Triple.of
												(
														SliceType.BY_ASIN,
														x.getAsinId(),
														x.getAsin()
												),
										LinkedHashMap::new,
										Collectors.toList())
						);
				break;

			default: //case when grouped on Segmentation
				dataMap = slicerDataModels.
						stream().
						collect(
								Collectors.groupingBy(
										x -> Triple.of
												(
														SliceType.BY_SEGMENTATION,
														x.getSegmentationValueId(),
														x.getSegmentationValue()
												),
										LinkedHashMap::new,
										Collectors.toList()));
				break;
		}

		if(dataMap != null) {

			dataMap.forEach((key, values) -> {
				final SlicerGroupValuePercentagesModel slicerGroupValuePercentagesModel = new SlicerGroupValuePercentagesModel();

				if(key.getLeft().equals(SliceType.BY_SEGMENTATION)) {
					slicerGroupValuePercentagesModel.setSegmentationValueId(key.getMiddle());
					slicerGroupValuePercentagesModel.setSegmentationValue(key.getRight());
				} else if(key.getLeft().equals(SliceType.BY_DISTRIBUTOR_VIEW)) {
					slicerGroupValuePercentagesModel.setDistributorView(key.getRight());
				} else if(key.getLeft().equals(SliceType.BY_ASIN)) {
					slicerGroupValuePercentagesModel.setAsin(key.getRight());
				}

				slicerGroupValuePercentagesModel.setData(new ArrayList<>());

				// Iterating on sorted list of dates to ensure each node in SlicerValuePercentageModel list
				// corresponds to the correct date for the segment
				responseModel.getDateKeys().forEach(dateKey -> {
					SlicerValuePercentageModel slicerValuePercentageModel = new SlicerValuePercentageModel();
					slicerValuePercentageModel.setDate(dateKey);

					values.stream().filter(x -> x.getDateKey().equals(dateKey)).findFirst()
							.ifPresent(model -> {
								slicerValuePercentageModel.setValue(model.getValue());

								// Line graph/value only metrics to be excluded from percentage calculation
								if (!isViewOnlyMetric) {
									slicerValuePercentageModel.setPercentage(model.getPercentage());
								}
							});

					slicerGroupValuePercentagesModel.getData().add(slicerValuePercentageModel);
				});

				responseModel.getSlicerData().add(slicerGroupValuePercentagesModel);
			});
		}
	}


	private void attachSlicerDataAggBU(final SlicerAggregateResponseModel responseModel,
								  final List<SlicerDataModel> slicerDataModels,
								  final SliceType sliceBy,
								  final Boolean isViewOnlyMetric) {

		Map<Triple< SliceType, Pair<Long, String>, Pair<Long, String>> , List<SlicerDataModel>> dataMap;

		switch (sliceBy) {
			case BY_DISTRIBUTOR_VIEW: //case when grouped on Distributor View
				dataMap = slicerDataModels.
						stream().
						map(t -> {
							if(StringUtils.isBlank(t.getDistributorView()))
								t.setDistributorView("distributorView");
							return t;
						}).
						collect(
								Collectors.groupingBy(
										x -> Triple.of
												(
														SliceType.BY_DISTRIBUTOR_VIEW,
														Pair.of(Integer.valueOf(x.getDistributorView().hashCode()).longValue(),x.getDistributorView()),
														Pair.of(x.getBusinessUnitId(),x.getBusinessUnitName())
												),
										LinkedHashMap::new,
										Collectors.toList())
						);
				break;
			case BY_BUSINESS_UNIT:
				dataMap = slicerDataModels.
						stream().
						collect(
								Collectors.groupingBy(
										x -> Triple.of
												(
														SliceType.BY_BUSINESS_UNIT,
														Pair.of(x.getBusinessUnitId(),x.getBusinessUnitName()),
														Pair.of(null,null)
												),
										LinkedHashMap::new,
										Collectors.toList()));
				break;

			case BY_ASIN: //case when grouped on ASIN
				dataMap = slicerDataModels.
						stream().
						map(t -> {
							if(StringUtils.isBlank(t.getAsin()))
								t.setAsin("ASIN");

							if(t.getAsinId() == null)
								t.setAsinId(Integer.valueOf(t.getAsin().hashCode()).longValue());

							return t;
						}).
						collect(
								Collectors.groupingBy(
										x -> Triple.of
												(
														SliceType.BY_ASIN,
														Pair.of(x.getAsinId(),x.getAsin()),
														Pair.of(x.getBusinessUnitId(),x.getBusinessUnitName())
												),
										LinkedHashMap::new,
										Collectors.toList())
						);
				break;

			default: //case when grouped on Segmentation
				dataMap = slicerDataModels.
						stream().
						collect(
								Collectors.groupingBy(
										x -> Triple.of
												(
														SliceType.BY_SEGMENTATION,
														Pair.of(x.getSegmentationValueId(),x.getSegmentationValue()),
														Pair.of(x.getBusinessUnitId(),x.getBusinessUnitName())
												),
										LinkedHashMap::new,
										Collectors.toList()));
				break;
		}

		if(dataMap != null) {

			dataMap.forEach((key, values) -> {
				final SlicerGroupValuePercentagesModel slicerGroupValuePercentagesModel = new SlicerGroupValuePercentagesModel();

				if(key.getLeft().equals(SliceType.BY_SEGMENTATION)) {
					slicerGroupValuePercentagesModel.setSegmentationValueId(key.getMiddle().getLeft());
					slicerGroupValuePercentagesModel.setSegmentationValue(key.getMiddle().getRight());
					slicerGroupValuePercentagesModel.setBusinessUnitId(key.getRight().getLeft());
					slicerGroupValuePercentagesModel.setBusinessUnitName(key.getRight().getRight());
				} else if(key.getLeft().equals(SliceType.BY_DISTRIBUTOR_VIEW)) {
					slicerGroupValuePercentagesModel.setDistributorView(key.getMiddle().getRight());
					slicerGroupValuePercentagesModel.setBusinessUnitId(key.getRight().getLeft());
					slicerGroupValuePercentagesModel.setBusinessUnitName(key.getRight().getRight());
				} else if(key.getLeft().equals(SliceType.BY_ASIN)) {
					slicerGroupValuePercentagesModel.setAsin(key.getMiddle().getRight());
					slicerGroupValuePercentagesModel.setBusinessUnitId(key.getRight().getLeft());
					slicerGroupValuePercentagesModel.setBusinessUnitName(key.getRight().getRight());
				} else if(key.getLeft().equals(SliceType.BY_BUSINESS_UNIT)) {
					slicerGroupValuePercentagesModel.setBusinessUnitId(key.getMiddle().getLeft());
					slicerGroupValuePercentagesModel.setBusinessUnitName(key.getMiddle().getRight());
				}

				slicerGroupValuePercentagesModel.setData(new ArrayList<>());

				// Iterating on sorted list of dates to ensure each node in SlicerValuePercentageModel list
				// corresponds to the correct date for the segment
				responseModel.getDateKeys().forEach(dateKey -> {
					SlicerValuePercentageModel slicerValuePercentageModel = new SlicerValuePercentageModel();
					slicerValuePercentageModel.setDate(dateKey);

					values.stream().filter(x -> x.getDateKey().equals(dateKey)).findFirst()
							.ifPresent(model -> {
								slicerValuePercentageModel.setValue(model.getValue());

								// Line graph/value only metrics to be excluded from percentage calculation
								if (!isViewOnlyMetric) {
									slicerValuePercentageModel.setPercentage(model.getPercentage());
								}
							});

					slicerGroupValuePercentagesModel.getData().add(slicerValuePercentageModel);
				});

				responseModel.getSlicerData().add(slicerGroupValuePercentagesModel);
			});
		}
	}
}
