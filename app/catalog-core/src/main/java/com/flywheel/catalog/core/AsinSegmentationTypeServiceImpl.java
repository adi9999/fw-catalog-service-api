package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationDetailModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationTypeModel;
import com.flywheel.catalog.api.model.segmentation.asin.AsinSegmentationValueModel;
import com.flywheel.catalog.api.model.segmentation.competitiveasin.CompetitiveAsinSegmentationDetailModel;
import com.flywheel.catalog.api.repository.*;
import com.flywheel.catalog.api.service.AsinSegmentationTypeService;
import com.flywheel.commons.exception.business.UniquenessViolationException;
import com.flywheel.commons.message.FlywheelErrorMessages;
import com.flywheel.commons.repository.AbstractRepository;
import com.flywheel.commons.service.TransactionHandler;
import com.flywheel.commons.service.impl.AbstractServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author akhawar
 */

@Service
public class AsinSegmentationTypeServiceImpl extends AbstractServiceImpl<AsinSegmentationTypeModel>
		implements AsinSegmentationTypeService {

	@Autowired
	private BusinessUnitRepository businessUnitRepository;

	@Autowired
	private AsinSegmentationTypeRepository asinSegmentationTypeRepository;

	@Autowired
	private AsinSegmentationValueRepository asinSegmentationValueRepository;

	@Autowired
	private AsinSegmentationDetailRepository asinSegmentationDetailRepository;

	@Autowired
	private CompetitiveAsinSegmentationDetailRepository competitiveAsinSegmentationDetailRepository;

	@Autowired
	@Qualifier("MySqlTransactionHandler")
	private TransactionHandler transactionHandler;

	@Override
	public AbstractRepository<AsinSegmentationTypeModel> getRepository() {
		return asinSegmentationTypeRepository;
	}

	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public AsinSegmentationTypeModel create(AsinSegmentationTypeModel asinSegmentation, Long businessUnitId) {

		if (asinSegmentationTypeRepository
				.findAllByBusinessUnitIdAndLabel(businessUnitId, asinSegmentation.getSegmentationLabel()).size() > 0) {
			throw new UniquenessViolationException(
					FlywheelErrorMessages.SEGMENTATION_EXISTING_LABEL_FOR_SAME_BUSINESS_UNIT);
		}

		asinSegmentation.setBusinessUnit(businessUnitRepository.findById(businessUnitId));
		asinSegmentation.setDeleted(Boolean.FALSE);
		//This automatically manages the Transaction context
		return callSuperCreate(asinSegmentation);
	}

	//TODO: needs refactoring
	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public AsinSegmentationTypeModel updateByBusinessUnit(AsinSegmentationTypeModel asinSegmentation,
			Long businessUnitId, Long userId) {

		List<AsinSegmentationTypeModel> asinSegmentationTypeList = asinSegmentationTypeRepository
				.findAllByBusinessUnitIdAndLabel(businessUnitId, asinSegmentation.getSegmentationLabel());

		if (asinSegmentationTypeList.size() > 0
				&& asinSegmentationTypeList.stream().noneMatch(x -> x.getId().equals(asinSegmentation.getId()))) {
			throw new UniquenessViolationException(
					FlywheelErrorMessages.SEGMENTATION_EXISTING_LABEL_FOR_SAME_BUSINESS_UNIT);
		}

		asinSegmentation.setBusinessUnit(businessUnitRepository.findById(businessUnitId));

		asinSegmentation.setModifiedBy(userId);
		asinSegmentation.setModifiedOn(new Timestamp(System.currentTimeMillis()));

		List<AsinSegmentationValueModel> asinSegmentationValueModels = new ArrayList<>();
		List<AsinSegmentationDetailModel> asinSegmentationDetailModels = new ArrayList<>();
		List<CompetitiveAsinSegmentationDetailModel> competitiveAsinSegmentationDetailModels = new ArrayList<>();

		if (!asinSegmentation.getActive() || asinSegmentation.getDeleted()) {

			asinSegmentationValueModels.addAll(asinSegmentationValueRepository
					.getAllBySegmentationType(asinSegmentation.getId()).stream().map(x -> {
						x.setActive(Boolean.FALSE);
						x.setDeleted(Boolean.TRUE);
						x.setModifiedBy(userId);
						x.setModifiedOn(new Timestamp(System.currentTimeMillis()));
						return x;
					}).collect(Collectors.toList()));

			if (!asinSegmentationValueModels.isEmpty()) {

				asinSegmentationDetailModels.addAll(asinSegmentationDetailRepository
						.getAsinSegmentationDetailByValueIds(asinSegmentationValueModels.stream()
								.map(AsinSegmentationValueModel::getId).collect(Collectors.toList()))
						.stream().map(x -> {
							x.setActive(Boolean.FALSE);
							x.setDeleted(Boolean.TRUE);
							x.setModifiedBy(userId);
							x.setModifiedOn(new Timestamp(System.currentTimeMillis()));
							return x;
						}).collect(Collectors.toList()));

				competitiveAsinSegmentationDetailModels.addAll(competitiveAsinSegmentationDetailRepository
						.getCompetitiveAsinSegmentationDetailByValueIds(asinSegmentationValueModels.stream()
								.map(AsinSegmentationValueModel::getId).collect(Collectors.toList()))
						.stream().map(x -> {
							x.setActive(Boolean.FALSE);
							x.setDeleted(Boolean.TRUE);
							x.setModifiedBy(userId);
							x.setModifiedOn(new Timestamp(System.currentTimeMillis()));
							return x;
						}).collect(Collectors.toList()));

			}
		}

		if (asinSegmentation.getDeleted() && asinSegmentationValueModels.size() > 0)
			asinSegmentationValueRepository.bulkUpdate(asinSegmentationValueModels, 20);

		if(asinSegmentationDetailModels.size() > 0)
			asinSegmentationDetailRepository.bulkUpdate(asinSegmentationDetailModels, 20);

		if(competitiveAsinSegmentationDetailModels.size() > 0)
			competitiveAsinSegmentationDetailRepository.bulkUpdate(competitiveAsinSegmentationDetailModels, 20);

		return callSuperUpdate(asinSegmentation);
	}
	@Override
	@Transactional(transactionManager = "mySqlPrimaryTransactionManager")
	public List<AsinSegmentationTypeModel> findAllByBusinessUnit(Long businessUnitId) {

		List<AsinSegmentationTypeModel> modelList = asinSegmentationTypeRepository
				.findAllByBusinessUnitId(businessUnitId);

		for (AsinSegmentationTypeModel model : modelList) {
			if (model.getSegmentationName().equalsIgnoreCase("default priority asin segment")
					|| model.getSegmentationName().equalsIgnoreCase("default obsolete asin segment")) {
				model.setNeedToggleSegment(Boolean.TRUE);
			}
		}

		return modelList;
	}

	public AsinSegmentationTypeModel callSuperUpdate(AsinSegmentationTypeModel asinSegmentationTypeModel){

		return super.update(asinSegmentationTypeModel) ;
	}

	public AsinSegmentationTypeModel callSuperCreate(AsinSegmentationTypeModel asinSegmentationTypeModel){

		return super.create(asinSegmentationTypeModel) ;
	}
}
