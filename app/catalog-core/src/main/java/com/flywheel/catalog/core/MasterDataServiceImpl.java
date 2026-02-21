package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.masterdata.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.segmentation.SegmentationDetailFragmentModel;
import com.flywheel.catalog.api.model.segmentation.SegmentationValueFragmentModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.repository.*;
import com.flywheel.catalog.api.service.MasterDataService;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import com.flywheel.commons.filter.MasterDataFilter;
import com.flywheel.commons.filter.MasterDataVcInformationFilter;
import com.flywheel.commons.io.IOUtility;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.util.FlywheelUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

import static com.flywheel.commons.util.FlywheelAWSUtils.invokeLambda;
import static com.flywheel.commons.util.FlywheelAWSUtils.uploadFileToS3Bucket;
import static com.flywheel.commons.util.FlywheelUtils.byteBufferToString;

/**
 * @author z.shahid
 *
 */
@Service
public class MasterDataServiceImpl implements MasterDataService {

	private final static Logger LOGGER = LoggerFactory.getLogger(MasterDataServiceImpl.class);

	private final String CSV_FILE = "master_data";

	@Autowired
	@Qualifier("MySqlTransactionHandler")
	private TransactionHandler transactionHandler;

	@Value("${aws.s3.endpointUrl}")
	private String endpointUrl;

	@Value("${aws.s3.bucket.csvFiles}")
	private String bucketName;

	@Value("${lambda.import.master.data}")
	private String masterDataImportLambda;

	@Value("${lambda.export.master.data}")
	private String masterDataExportLambda;

	@Value("${lambda.import.variation.data}")
	private String variationDataImportLambda;

	@Autowired
	private AsinSegmentationDetailRepository asinSegmentationDetailRepository;

	@Autowired
	private MasterDataRepository masterDataRepository;

	@Autowired
	private AsinRepository asinRepository;

	@Autowired
	private AsinSegmentationTypeRepository asinSegmentationTypeRepository;

	/**
	 * REQUIRES Transaction, do not mark as READ-ONLY
	 *
	 * @param filter
	 * @return
	 */
	@Override
	/*
	 * Forced to use Transactional annotation here due to underlying dependency on Hibernate.
	 * Hibernate requires a single session to be preserved to be able to lazy load the relevant entities later.
	 * Using Transactional annotation only to ensure that the session is preserved for any lazy loading later.
	 * Consider refactoring by either using native queries in favor of Hibernate/JPA or use explicit DTO Projection
	 * in JPA query to avoid having to use a Transactional annotation redundantly here.
	 * As an Example DTO Projection, please check BudgetRepositoryImpl#getMaxFlightEndByBudgetarySegment method.
	 * */
	@Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED, readOnly = true)
	public PaginationList<MasterDataSegmentationModel> findAll(MasterDataFilter filter) {

		boolean isFilteredUnsegmented = false;

		Pair<Long, List<MasterDataSegmentationModel>> countAndRecords = asinSegmentationDetailRepository
				.findAllMasterData(filter, Boolean.TRUE);

		List<Long> asinIds = countAndRecords.getRight().stream().map(MasterDataSegmentationModel::getAsinId)
				.collect(Collectors.toList());

		if (!isFilteredUnsegmented && !countAndRecords.getRight().isEmpty()) {

			Map<Long, List<AsinSegmentationDetailModel>> mapping = asinSegmentationDetailRepository
					.getAsinSegmentationDetailMap(asinIds, filter.getBusinessUnitId(), Boolean.FALSE);

			attachAsinSegmentationDetail(countAndRecords.getRight(), mapping);
		}

		return FlywheelUtils.createPaginationList(filter.getPagingAttributes().getPage(),
				filter.getPagingAttributes().getPageSize(), countAndRecords.getLeft(),
				filter.getPagingAttributes().getOrderAttribute(), filter.getPagingAttributes().getOrderAscending(),
				countAndRecords.getRight());

	}

	@Override
	/*
	 * Forced to use Transactional annotation here due to underlying dependency on Hibernate.
	 * Hibernate requires a single session to be preserved to be able to lazy load the relevant entities later.
	 * Using Transactional annotation only to ensure that the session is preserved for any lazy loading later.
	 * Consider refactoring by either using native queries in favor of Hibernate/JPA or use explicit DTO Projection
	 * in JPA query to avoid having to use a Transactional annotation redundantly here.
	 * As an Example DTO Projection, please check BudgetRepositoryImpl#getMaxFlightEndByBudgetarySegment method.
	 * */
	@Transactional(transactionManager = "mySqlReplicaTransactionManager", propagation = Propagation.NOT_SUPPORTED, readOnly = true)
	public MasterDataModel getMasterDataByAsinId(Long asinId) {

		return masterDataRepository.getMasterDataByAsinId(asinId);
	}

	private void attachAsinSegmentationDetail(List<MasterDataSegmentationModel> asinSegmentationList,
											  Map<Long, List<AsinSegmentationDetailModel>> recordsFetched) {

		asinSegmentationList.forEach(paginatedItem -> {

			List<SegmentationDetailFragmentModel> asinSegmentDetailList = new ArrayList<>();

			if (recordsFetched.containsKey(paginatedItem.getAsinId())) {

				recordsFetched.get(paginatedItem.getAsinId()).forEach(filteredDetailItem -> {

					AsinSegmentationValueModel segmentationValue = filteredDetailItem.getAsinSegmentationValue();
					AsinSegmentationTypeModel segmentationType = segmentationValue.getAsinSegmentation();

					SegmentationValueFragmentModel segmentationValueFragment = new SegmentationValueFragmentModel();
					segmentationValueFragment.setSegmentationValueId(segmentationValue.getId());
					segmentationValueFragment.setSegmentationValue(segmentationValue.getSegmentationValue());

					SegmentationDetailFragmentModel segmentationDetailFragmentModel = new SegmentationDetailFragmentModel();
					segmentationDetailFragmentModel.setId(filteredDetailItem.getId());
					segmentationDetailFragmentModel.setSegmentationTypeId(segmentationType.getId());
					segmentationDetailFragmentModel.setSegmentationLabel(segmentationType.getSegmentationLabel());
					segmentationDetailFragmentModel.setSegmentationValue(segmentationValueFragment);
					segmentationDetailFragmentModel.setActive(filteredDetailItem.getActive());

					asinSegmentDetailList.add(segmentationDetailFragmentModel);

				});
			}

			paginatedItem.setSegmentationDetailFragments(asinSegmentDetailList);

		});
	}

	//TODO: this need refactoring - likely to cause locking - needs to split read and write - get rid of hibernate
	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public void updateByFilter(MasterDataFilter filter, Long userId) {


			List<Long> asinIds = null;

			if ((filter.getAsinIds() != null && filter.getAsinIds().size() > 0)) {
				asinIds = filter.getAsinIds();
			} else {
				Pair<Long, List<MasterDataSegmentationModel>> countAndRecords = asinSegmentationDetailRepository
						.findAllMasterData(filter, Boolean.FALSE );

				asinIds = countAndRecords.getRight().stream().map(MasterDataSegmentationModel::getAsinId)
						.collect(Collectors.toList());
			}

			List<MasterDataModel> modelList = new ArrayList<MasterDataModel>();
			Map<Long, MasterDataModel> masterDataExistingModels = masterDataRepository.getMasterDataMap(asinIds);

			asinIds.stream().forEach(x -> {
				if (masterDataExistingModels.containsKey(x)) // update existing record
				{
					MasterDataModel model = masterDataExistingModels.get(x);
					if(filter.getProductTitle() != null)
						model.setProductTitle(filter.getProductTitle());
					else if (model.getProductTitle()!=null && filter.getProductTitle()==null)
						model.setProductTitle(filter.getProductTitle());
					if(filter.getParentAsin() != null)
						model.setParentAsin(filter.getParentAsin());
					else if (model.getParentAsin()!=null && filter.getParentAsin()==null)
						model.setParentAsin(filter.getParentAsin());
					if(filter.getParentAsinTitle() != null)
						model.setParentAsinTitle(filter.getParentAsinTitle());
					else if (model.getParentAsinTitle()!=null && filter.getParentAsinTitle()==null)
						model.setParentAsinTitle(filter.getParentAsinTitle());
					if(filter.getUpc() != null)
						model.setUpc(filter.getUpc());
					else if (model.getUpc()!=null && filter.getUpc()==null)
						model.setUpc(filter.getUpc());
					if(filter.getEan() != null)
						model.setEan(filter.getEan());
					else if (model.getEan()!=null && filter.getEan()==null)
						model.setEan(filter.getEan());
					if(filter.getColor() !=null)
						model.setColor(filter.getColor());
					else if (model.getColor()!=null && filter.getColor()==null)
						model.setColor(filter.getColor());
					if(filter.getSize() !=null)
						model.setSize(filter.getSize());
					else if (model.getSize()!=null && filter.getSize()==null)
						model.setSize(filter.getSize());
					if(filter.getStyle() !=null)
						model.setStyle(filter.getStyle());
					else if (model.getStyle()!=null && filter.getStyle()==null)
						model.setStyle(filter.getStyle());
					if(filter.getFlavor() !=null)
						model.setFlavor(filter.getFlavor());
					else if (model.getFlavor()!=null && filter.getFlavor()==null)
						model.setFlavor(filter.getFlavor());
					if(filter.getWholeSalePrice() !=null)
						model.setWholeSalePrice(filter.getWholeSalePrice());
					else if (model.getWholeSalePrice()!=null && filter.getWholeSalePrice()==null)
						model.setWholeSalePrice(filter.getWholeSalePrice());
					if(filter.getAmazonCost() != null)
						model.setAmazonCost(filter.getAmazonCost());
					else if (model.getAmazonCost()!=null && filter.getAmazonCost()==null)
						model.setAmazonCost(filter.getAmazonCost());
					if(filter.getPgdCost() != null)
						model.setPgdCost(filter.getPgdCost());
					else if (model.getPgdCost()!=null && filter.getPgdCost()==null)
						model.setPgdCost(filter.getPgdCost());
					if(filter.getMsrp() != null)
						model.setMsrp(filter.getMsrp());
					else if (model.getMsrp()!=null && filter.getMsrp()==null)
						model.setMsrp(filter.getMsrp());
					if(filter.getMap() != null)
						model.setMap(filter.getMap());
					else if (model.getMap()!=null && filter.getMap()==null)
						model.setMap(filter.getMap());
					if(filter.getDirectFulfillment() != null)
						model.setDirectFulfillment(filter.getDirectFulfillment());
					else if (model.getDirectFulfillment()!=null && filter.getDirectFulfillment()==null)
						model.setDirectFulfillment(filter.getDirectFulfillment());
					if(filter.getDirectImportCost() != null)
						model.setDirectImportCost(filter.getDirectImportCost());
					else if (model.getDirectImportCost()!=null && filter.getDirectImportCost()==null)
						model.setDirectImportCost(filter.getDirectImportCost());
					if(filter.getBullet1() != null)
						model.setBullet1(filter.getBullet1());
					else if (model.getBullet1()!=null && filter.getBullet1()==null)
						model.setBullet1(filter.getBullet1());
					if(filter.getBullet2() != null)
						model.setBullet2(filter.getBullet2());
					else if (model.getBullet2()!=null && filter.getBullet2()==null)
						model.setBullet2(filter.getBullet2());
					if(filter.getBullet3() != null)
						model.setBullet3(filter.getBullet3());
					else if (model.getBullet3()!=null && filter.getBullet3()==null)
						model.setBullet3(filter.getBullet3());
					if(filter.getBullet4() != null)
						model.setBullet4(filter.getBullet4());
					else if (model.getBullet4()!=null && filter.getBullet4()==null)
						model.setBullet4(filter.getBullet4());
					if(filter.getBullet5() != null)
						model.setBullet5(filter.getBullet5());
					else if (model.getBullet5()!=null && filter.getBullet5()==null)
						model.setBullet5(filter.getBullet5());
					if(filter.getDescription() != null)
						model.setDescription(filter.getDescription());
					else if (model.getDescription()!=null && filter.getDescription()==null)
						model.setDescription(filter.getDescription());
					if(filter.getKeywords() != null)
						model.setKeywords(filter.getKeywords());
					else if (model.getKeywords()!=null && filter.getKeywords()==null)
						model.setKeywords(filter.getKeywords());
					if(filter.getIngredients() != null)
						model.setIngredients(filter.getIngredients());
					else if (model.getIngredients()!=null && filter.getIngredients()==null)
						model.setIngredients(filter.getIngredients());
					if(filter.getShelfLife() != null)
						model.setShelfLife(filter.getShelfLife());
					else if (model.getShelfLife()!=null && filter.getShelfLife()==null)
						model.setShelfLife(filter.getShelfLife());
					if(filter.getDirections() != null)
						model.setDirections(filter.getDirections());
					else if (model.getDirections()!=null && filter.getDirections()==null)
						model.setDirections(filter.getDirections());
					if(filter.getaPlus() != null)
						model.setaPlus(filter.getaPlus());
					else if (model.getaPlus()!=null && filter.getaPlus()==null)
						model.setaPlus(filter.getaPlus());
					if(filter.getVideo() != null)
						model.setVideo(filter.getVideo());
					else if (model.getVideo()!=null && filter.getVideo()==null)
						model.setVideo(filter.getVideo());
					if(filter.getImage360() != null)
						model.setImage360(filter.getImage360());
					else if (model.getImage360()!=null && filter.getImage360()==null)
						model.setImage360(filter.getImage360());
					if(filter.getHazmat() != null)
						model.setHazmat(filter.getHazmat());
					else if (model.getHazmat()!=null && filter.getHazmat()==null)
						model.setHazmat(filter.getHazmat());
					if(filter.getProp65() != null)
						model.setProp65(filter.getProp65());
					else if (model.getProp65()!=null && filter.getProp65()==null)
						model.setProp65(filter.getProp65());
					if(filter.getCoo() != null)
						model.setCoo(filter.getCoo());
					else if (model.getCoo()!=null && filter.getCoo()==null)
						model.setCoo(filter.getCoo());
					if(filter.getHtsCode() != null)
						model.setHtsCode(filter.getHtsCode());
					else if (model.getHtsCode()!=null && filter.getHtsCode()==null)
						model.setHtsCode(filter.getHtsCode());
					if(filter.getPreparationType() != null)
						model.setPreparationType(filter.getPreparationType());
					else if (model.getPreparationType()!=null && filter.getPreparationType()==null)
						model.setPreparationType(filter.getPreparationType());
					if(filter.getProductLength() != null)
						model.setProductLength(filter.getProductLength());
					else if (model.getProductLength()!=null && filter.getProductLength()==null)
						model.setProductLength(filter.getProductLength());
					if(filter.getProductWidth() != null)
						model.setProductWidth(filter.getProductWidth());
					else if (model.getProductWidth()!=null && filter.getProductWidth()==null)
						model.setProductWidth(filter.getProductWidth());
					if(filter.getProductHeight() != null)
						model.setProductHeight(filter.getProductHeight());
					else if (model.getProductHeight()!=null && filter.getProductHeight()==null)
						model.setProductHeight(filter.getProductHeight());
					if(filter.getProductWeight() != null)
						model.setProductWeight(filter.getProductWeight());
					else if (model.getProductWeight()!=null && filter.getProductWeight()==null)
						model.setProductWeight(filter.getProductWeight());
					if(filter.getPackagedLength() != null)
						model.setPackagedLength(filter.getPackagedLength());
					else if (model.getPackagedLength()!=null && filter.getPackagedLength()==null)
						model.setPackagedLength(filter.getPackagedLength());
					if(filter.getPackagedWidth() != null)
						model.setPackagedWidth(filter.getPackagedWidth());
					else if (model.getPackagedWidth()!=null && filter.getPackagedWidth()==null)
						model.setPackagedWidth(filter.getPackagedWidth());
					if(filter.getPackagedHeight() != null)
						model.setPackagedHeight(filter.getPackagedHeight());
					else if (model.getPackagedHeight()!=null && filter.getPackagedHeight()==null)
						model.setPackagedHeight(filter.getPackagedHeight());
					if(filter.getPackagedWeight() != null)
						model.setPackagedWeight(filter.getPackagedWeight());
					else if (model.getPackagedWeight()!=null && filter.getPackagedWeight()==null)
						model.setPackagedWeight(filter.getPackagedWeight());
					if(filter.getCaseLength() != null)
						model.setCaseLength(filter.getCaseLength());
					else if (model.getCaseLength()!=null && filter.getCaseLength()==null)
						model.setCaseLength(filter.getCaseLength());
					if(filter.getCaseWidth() != null)
						model.setCaseWidth(filter.getCaseWidth());
					else if (model.getCaseWidth()!=null && filter.getCaseWidth()==null)
						model.setCaseWidth(filter.getCaseWidth());
					if(filter.getCaseHeight() != null)
						model.setCaseHeight(filter.getCaseHeight());
					else if (model.getCaseHeight()!=null && filter.getCaseHeight()==null)
						model.setCaseHeight(filter.getCaseHeight());
					if(filter.getCaseWeight() != null)
						model.setCaseWeight(filter.getCaseWeight());
					else if (model.getCaseWeight()!=null && filter.getCaseWeight()==null)
						model.setCaseWeight(filter.getCaseWeight());
					if(filter.getCaseQuantity() != null)
						model.setCaseQuantity(filter.getCaseQuantity());
					else if (model.getCaseQuantity()!=null && filter.getCaseQuantity()==null)
						model.setCaseQuantity(filter.getCaseQuantity());
					if(filter.getCaseGtin14() != null)
						model.setCaseGtin14(filter.getCaseGtin14());
					else if (model.getCaseGtin14()!=null && filter.getCaseGtin14()==null)
						model.setCaseGtin14(filter.getCaseGtin14());
					if(filter.getInnerGtin14() != null)
						model.setInnerGtin14(filter.getInnerGtin14());
					else if (model.getInnerGtin14()!=null && filter.getInnerGtin14()==null)
						model.setInnerGtin14(filter.getInnerGtin14());
					if(filter.getInnerGtinQuantity() != null)
						model.setInnerGtinQuantity(filter.getInnerGtinQuantity());
					else if (model.getInnerGtinQuantity()!=null && filter.getInnerGtinQuantity()==null)
						model.setInnerGtinQuantity(filter.getInnerGtinQuantity());
					if(filter.getItk() != null)
						model.setItk(filter.getItk());
					else if (model.getItk()!=null && filter.getItk()==null)
						model.setItk(filter.getItk());
					if(filter.getPrimaryBrowseNode() != null)
						model.setPrimaryBrowseNode(filter.getPrimaryBrowseNode());
					else if (model.getPrimaryBrowseNode()!=null && filter.getPrimaryBrowseNode()==null)
						model.setPrimaryBrowseNode(filter.getPrimaryBrowseNode());
					if(filter.getSecondaryBrowseNode() != null)
						model.setSecondaryBrowseNode(filter.getSecondaryBrowseNode());
					else if (model.getSecondaryBrowseNode()!=null && filter.getSecondaryBrowseNode()==null)
						model.setSecondaryBrowseNode(filter.getSecondaryBrowseNode());
					if(filter.getPantryAsin() != null)
						model.setPantryAsin(filter.getPantryAsin());
					else if (model.getPantryAsin()!=null && filter.getPantryAsin()==null)
						model.setPantryAsin(filter.getPantryAsin());
					if(filter.getVariatedAsins() != null)
						model.setVariatedAsins(filter.getVariatedAsins());
					else if (model.getVariatedAsins()!=null && filter.getVariatedAsins()==null)
						model.setVariatedAsins(filter.getVariatedAsins());
					if(filter.getVariatedBy() != null)
						model.setVariatedBy(filter.getVariatedBy());
					else if (model.getVariatedBy()!=null && filter.getVariatedBy()==null)
						model.setVariatedBy(filter.getVariatedBy());
					if(filter.getActive() != null)
						model.setActive(filter.getActive());
					else if (model.getActive()!=null && filter.getActive()==null)
						model.setActive(filter.getActive());
					if(filter.getProfitability() != null)
						model.setProfitability(filter.getProfitability());
					else if (model.getProfitability()!=null && filter.getProfitability()==null)
						model.setProfitability(filter.getProfitability());
					if(filter.getScent() != null)
						model.setScent(filter.getScent());
					else if (model.getScent()!=null && filter.getScent()==null)
					    model.setScent(filter.getScent());
					if(filter.getVariationGroup() != null)
						model.setVariationGroup(filter.getVariationGroup());
					else if (model.getVariationGroup()!=null && filter.getVariationGroup()==null)
						model.setVariationGroup(filter.getVariationGroup());
					if(filter.getItemTypeKeyword() != null)
						model.setItemTypeKeyword(filter.getItemTypeKeyword());
					else if (model.getItemTypeKeyword()!=null && filter.getItemTypeKeyword()==null)
						model.setItemTypeKeyword(filter.getItemTypeKeyword());
					if(filter.getItemTypeName() != null)
						model.setItemTypeName(filter.getItemTypeName());
					else if (model.getItemTypeName()!=null && filter.getItemTypeName()==null)
						model.setItemTypeName(filter.getItemTypeName());
					if(filter.getModelName() != null)
						model.setModelName(filter.getModelName());
					else if (model.getModelName()!=null && filter.getModelName()==null)
						model.setModelName(filter.getModelName());
					if(filter.getProductType() != null)
						model.setProductType(filter.getProductType());
					else if (model.getProductType()!=null && filter.getProductType()==null)
						model.setProductType(filter.getProductType());
					if(filter.getDepartment() != null)
						model.setDepartment(filter.getDepartment());
					else if (model.getDepartment()!=null && filter.getDepartment()==null)
						model.setDepartment(filter.getDepartment());
					if(filter.getModelNameOpt() != null)
						model.setModelNameOpt(filter.getModelNameOpt());
					else if (model.getModelNameOpt()!=null && filter.getModelNameOpt()==null)
						model.setModelNameOpt(filter.getModelNameOpt());
					if(filter.getStyleOptGrouping() != null)
						model.setStyleOptGrouping(filter.getStyleOptGrouping());
					else if (model.getStyleOptGrouping()!=null && filter.getStyleOptGrouping()==null)
						model.setStyleOptGrouping(filter.getStyleOptGrouping());
					if(filter.getClosureType() != null)
						model.setClosureType(filter.getClosureType());
					else if (model.getClosureType()!=null && filter.getClosureType()==null)
						model.setClosureType(filter.getClosureType());
					if(filter.getItemForm() != null)
						model.setItemForm(filter.getItemForm());
					else if (model.getItemForm()!=null && filter.getItemForm()==null)
						model.setItemForm(filter.getItemForm());
					if(filter.getModelNumber() != null)
						model.setModelNumber(filter.getModelNumber());
					else if (model.getModelNumber()!=null && filter.getModelNumber()==null)
						model.setModelNumber(filter.getModelNumber());
					if(filter.getBullet6() != null)
						model.setBullet6(filter.getBullet6());
					else if (model.getBullet6()!=null && filter.getBullet6()==null)
						model.setBullet6(filter.getBullet6());

					model.setModifiedBy(userId);
					model.setModifiedOn(new Timestamp(System.currentTimeMillis()));

					modelList.add(model);
				} else { // insert new record

					MasterDataModel model = new MasterDataModel();
					model.setAsin(asinRepository.findById(x));

					model.setProductTitle(filter.getProductTitle());
					model.setParentAsin(filter.getParentAsin());
					model.setParentAsinTitle(filter.getParentAsinTitle());
					model.setUpc(filter.getUpc());
					model.setEan(filter.getEan());
					model.setColor(filter.getColor());
					model.setSize(filter.getSize());
					model.setStyle(filter.getStyle());
					model.setFlavor(filter.getFlavor());
					model.setWholeSalePrice(filter.getWholeSalePrice());
					model.setAmazonCost(filter.getAmazonCost());
					model.setPgdCost(filter.getPgdCost());
					model.setMsrp(filter.getMsrp());
					model.setMap(filter.getMap());
					model.setDirectFulfillment(filter.getDirectFulfillment());
					model.setDirectImportCost(filter.getDirectImportCost());
					model.setBullet1(filter.getBullet1());
					model.setBullet2(filter.getBullet2());
					model.setBullet3(filter.getBullet3());
					model.setBullet4(filter.getBullet4());
					model.setBullet5(filter.getBullet5());
					model.setDescription(filter.getDescription());
					model.setKeywords(filter.getKeywords());
					model.setIngredients(filter.getIngredients());
					model.setShelfLife(filter.getShelfLife());
					model.setDirections(filter.getDirections());
					model.setaPlus(filter.getaPlus());
					model.setVideo(filter.getVideo());
					model.setImage360(filter.getImage360());
					model.setHazmat(filter.getHazmat());
					model.setProp65(filter.getProp65());
					model.setCoo(filter.getCoo());
					model.setHtsCode(filter.getHtsCode());
					model.setPreparationType(filter.getPreparationType());
					model.setProductLength(filter.getProductLength());
					model.setProductWidth(filter.getProductWidth());
					model.setProductHeight(filter.getProductHeight());
					model.setProductWeight(filter.getProductWeight());
					model.setPackagedLength(filter.getPackagedLength());
					model.setPackagedWidth(filter.getPackagedWidth());
					model.setPackagedHeight(filter.getPackagedHeight());
					model.setPackagedWeight(filter.getPackagedWeight());
					model.setCaseLength(filter.getCaseLength());
					model.setCaseWidth(filter.getCaseWidth());
					model.setCaseHeight(filter.getCaseHeight());
					model.setCaseWeight(filter.getCaseWeight());
					model.setCaseQuantity(filter.getCaseQuantity());
					model.setCaseGtin14(filter.getCaseGtin14());
					model.setInnerGtin14(filter.getInnerGtin14());
					model.setInnerGtinQuantity(filter.getInnerGtinQuantity());
					model.setItk(filter.getItk());
					model.setPrimaryBrowseNode(filter.getPrimaryBrowseNode());
					model.setSecondaryBrowseNode(filter.getSecondaryBrowseNode());
					model.setPantryAsin(filter.getPantryAsin());
					model.setVariatedAsins(filter.getVariatedAsins());
					model.setVariatedBy(filter.getVariatedBy());
					model.setProfitability(filter.getProfitability());
					model.setScent(filter.getScent());
					model.setVariationGroup(filter.getVariationGroup());
					model.setItemTypeKeyword(filter.getItemTypeKeyword());
					model.setItemTypeName(filter.getItemTypeName());
					model.setModelName(filter.getModelName());
					model.setProductType(filter.getProductType());
					model.setDepartment(filter.getDepartment());
					model.setModelNameOpt(filter.getModelNameOpt());
					model.setStyleOptGrouping(filter.getStyleOptGrouping());
					model.setClosureType(filter.getClosureType());
					model.setItemForm(filter.getItemForm());
					model.setModelNumber(filter.getModelNumber());
					model.setBullet6(filter.getBullet6());
					model.setActive(Boolean.TRUE);
					model.setCreatedBy(userId);

					modelList.add(model);
				}
			});

			masterDataRepository.bulkUpdate(modelList, 500);
	}

	@Override
	public String exportMasterData(MasterDataFilter filter) {
		final ObjectMapper objectMapper = new ObjectMapper();

		String resultUrl;
		final String json;
		try {
			json = objectMapper.writeValueAsString(filter);
		} catch (JsonProcessingException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}
		resultUrl  = invokingLambda(json);
		return resultUrl;
	}

	/**
	 *
	 * @param inputStream
	 * @param businessUnitId
	 * @param userId
	 * @return
	 */
	@Override
	public String importMasterData(InputStream inputStream, Long businessUnitId, Long userId) {
		File csvFile = null;
		String csvFileUrl = StringUtils.EMPTY;
		String resultFileUrl = StringUtils.EMPTY;
		String csvFileName = CSV_FILE + "_" + new Date().getTime() + ".csv";

		csvFileName = String.format("%d_%d_%s", businessUnitId, userId, csvFileName);

		try {
			csvFile = new File(csvFileName);
			IOUtility.copyStreamToFile(inputStream, csvFile);

			String datePathKey = String.format("%d/%d/%d", LocalDate.now().getYear(),
					LocalDate.now().getMonth().getValue(), LocalDate.now().getDayOfMonth());

			String folderStructure = String.format("/master-data/qa/import/%s", datePathKey);

			csvFileUrl = uploadImportFileToS3(csvFile, csvFileName, endpointUrl, bucketName, folderStructure);

			String requestPayload = String.format(
					"{ \"userId\": %d, \"businessUnitId\": %d, \"type\": \"ASIN\", \"fileName\": \"%s\", \"datePathKey\" : \"%s\" }",
					userId, businessUnitId, csvFileName, datePathKey);

			resultFileUrl = invokingImportLambda(requestPayload);
		} catch (IOException e) {
			LOGGER.error(e.getMessage(), e);
		} finally {
			if (csvFile != null && csvFile.exists()) {
				csvFile.delete();
			}
		}
		return resultFileUrl;
	}

	/**
	 *
	 * @param inputStream
	 * @param businessUnitId
	 * @param userId
	 * @param generateCases
	 * @return
	 */
	//@Override
	public String importVariationData(InputStream inputStream, String fileName, Long businessUnitId, Long userId, Boolean generateCases) {
		String fileExtension = fileName.substring(fileName.indexOf('.'));
		File xlsFile = null;
		String xlsFileUrl = StringUtils.EMPTY;
		String resultFileUrl = StringUtils.EMPTY;
		String xlsFileName = CSV_FILE + "_" + new Date().getTime() + fileExtension;

		xlsFileName = String.format("%d_%d_%s", businessUnitId, userId, xlsFileName);

		try {
			xlsFile = new File(xlsFileName);
			IOUtility.copyStreamToFile(inputStream, xlsFile);

			String datePathKey = String.format("%d/%d/%d", LocalDate.now().getYear(),
					LocalDate.now().getMonth().getValue(), LocalDate.now().getDayOfMonth());

			String folderStructure = String.format("/master-data/qa/import/%s", datePathKey);

			xlsFileUrl = uploadImportFileToS3(xlsFile, xlsFileName, endpointUrl, bucketName, folderStructure);

			String requestPayload = String.format(
					"{ \"userId\": %d, \"businessUnitId\": %d, \"type\": \"ASIN\", \"fileName\": \"%s\", " +
					 "\"datePathKey\" : \"%s\", \"generateCases\" : \"%b\" }",
					userId, businessUnitId, xlsFileName, datePathKey, generateCases);

			resultFileUrl = invokingVariationDataImportLambda(requestPayload);
		} catch (IOException e) {
			LOGGER.error(e.getMessage(), e);
		} finally {
			if (xlsFile != null && xlsFile.exists()) {
				xlsFile.delete();
			}
		}
		return resultFileUrl;
	}

	@Override
	public String fetchLastUpdateTime(Long businessUnitId) {
		return masterDataRepository.fetchLastUpdateTime(businessUnitId);
	}

	@Override
	public List<MasterDataFileLogsModel> fetchMasterDataHistoryFiles(Long businessUnitId) {
		List<MasterDataFileLogsModel> masterDataHistoryFiles = masterDataRepository.fetchMasterDataHistoryFiles(businessUnitId);
		return masterDataHistoryFiles;
	}

	@Override
	public List<MasterDataAsinLogModel> fetchMasterDataAsinHistory(Long businessUnitId, List<Long> asinIds) {
		List<MasterDataAsinLogModel> masterDataHistoryFiles = masterDataRepository.fetchMasterDataAsinHistory(businessUnitId, asinIds);
		return masterDataHistoryFiles;
	}

	public String invokingLambda(String json)
	{
		String resultUrl;
		try {
			final ByteBuffer result = invokeLambda(masterDataExportLambda, json);
			final CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
			resultUrl = byteBufferToString(byteBuffer.get(), StandardCharsets.UTF_8).replace("\"", StringUtils.EMPTY);
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}
		return resultUrl;
	}

	public String uploadImportFileToS3(final File csvFile, final String csvFileName, final String endpointUrl, final String bucketName, final String folderStructure)
	{
		String uploadedUrl = uploadFileToS3Bucket(csvFile, csvFileName, endpointUrl, bucketName, folderStructure);
		return uploadedUrl;
	}

	public String invokingImportLambda(String requestPayload)
	{
		String resultFileUrl;
		ByteBuffer result = invokeLambda(masterDataImportLambda, requestPayload);

		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
		try {
			resultFileUrl = byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}

		return resultFileUrl;
	}

	public String invokingVariationDataImportLambda(String requestPayload)
	{
		String resultFileUrl;
		ByteBuffer result = invokeLambda(variationDataImportLambda, requestPayload);

		CompletableFuture<ByteBuffer> byteBuffer = CompletableFuture.completedFuture(result);
		try {
			resultFileUrl = byteBufferToString(byteBuffer.get(), Charset.forName("UTF-8"));
		} catch (InterruptedException | ExecutionException e) {
			LOGGER.error(e.getMessage(), e);
			throw new FlywheelTechnicalException(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.TECHNICAL_EXCEPTION,
					FlywheelErrorMessages.TECHNICAL_EXCEPTION);
		}

		return resultFileUrl;
	}

	public Boolean getProfitabilityStatusByBU(Long businessUnitId)
	{
		Long count = masterDataRepository.getAsinCountWithoutProfitabiltyValue(businessUnitId);

		if(count > 0) {
			return true;
		} else {
			return false;
		}
	}

	public Boolean getProfitabilityStatusByAggBUs(String aggBUIds)
	{
		Long count = masterDataRepository.getAsinCountWithoutProfitabiltyValueAggBUs(aggBUIds);

		if(count > 0) {
			return true;
		} else {
			return false;
		}
	}

	@Override
	public List<MasterDataVcClientAccountInformationModel> getVcAccountData(Long businessUnitId) {
		return masterDataRepository.getVcAccountData(businessUnitId);
	}

	@Override
	public void updateVcClientAccountInformation(MasterDataVcInformationFilter filter, Long userId) {
		List<String> clientAccountIds = masterDataRepository.getClientAccountByBu(filter.getBusinessUnitId());

		if(clientAccountIds.contains(filter.getClientAccountName())){
			// update existing data
			transactionHandler.runInTransaction(() -> masterDataRepository.updateVcClientAccountInformation(filter,userId));
		}
		else{
			//insert a new row

			transactionHandler.runInTransaction(() -> masterDataRepository.insertVcClientAccountInformation(filter,userId));
		}
	}
}
