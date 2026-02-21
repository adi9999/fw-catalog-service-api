package com.flywheel.catalog.persistence;

import static org.junit.Assert.assertEquals;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import com.flywheel.commons.application.BaseApplicationPropertiesListener;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.transaction.annotation.Transactional;
import org.testng.annotations.Ignore;
import org.testng.annotations.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.masterdata.MasterDataAsinLogModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataFileLogsModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataModel;
import com.flywheel.catalog.api.model.masterdata.MasterDataSegmentationModel;
import com.flywheel.catalog.api.repository.AsinRepository;
import com.flywheel.catalog.api.repository.AsinSegmentationDetailRepository;
import com.flywheel.catalog.api.repository.MasterDataRepository;
import com.flywheel.catalog.config.IntegrationTestConfiguration;
import com.flywheel.catalog.persistence.mapper.MasterDataPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.MasterDataPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.asin.AsinPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.asin.AsinPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.client.BusinessUnitPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.client.BusinessUnitPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.client.ClientAccountPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.client.ClientAccountPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.client.ClientCountryPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.client.ClientCountryPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.client.ClientPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.client.ClientPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.client.DistributorViewLookupPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.client.DistributorViewLookupPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.region.CountryPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.region.CountryPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.segmentation.asin.AsinSegmentationDetailPersistenceMapper;
import com.flywheel.catalog.persistence.mapper.segmentation.asin.AsinSegmentationDetailPersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.segmentation.asin.AsinSegmentationTypePersistenceMapper;
import com.flywheel.catalog.persistence.mapper.segmentation.asin.AsinSegmentationTypePersistenceMapperImpl;
import com.flywheel.catalog.persistence.mapper.segmentation.asin.AsinSegmentationValuePersistenceMapper;
import com.flywheel.catalog.persistence.mapper.segmentation.asin.AsinSegmentationValuePersistenceMapperImpl;
import com.flywheel.commons.filter.MasterDataFilter;
import org.springframework.test.context.testng.AbstractTransactionalTestNGSpringContextTests;
import org.springframework.util.Assert;
import java.util.Arrays;
import java.util.Optional;

/**
 * @author z.shahid
 *
 */
@Ignore
@ContextConfiguration(classes={
		IntegrationTestConfiguration.class,
		MasterDataRepositoryImplIT.TestConfiguration.class})
@Transactional
public class MasterDataRepositoryImplIT extends AbstractTransactionalTestNGSpringContextTests {

	@Resource
	private AsinRepository asinRepository;

	@Resource
	private MasterDataRepository masterDataRepository;

	@Resource
	private AsinSegmentationDetailRepository asinSegmentationDetailRepository;

	@Configuration
	public static class TestConfiguration {
		@Bean
		public String activeProfile() {
			String result = "DEV";

			String activeProfileProperty = System.getenv("SPRING_PROFILES_ACTIVE");
			if (activeProfileProperty != null && !activeProfileProperty.isEmpty()) {
				String[] activeProfiles = activeProfileProperty.split(",");
				Optional<String> activeProfile = Arrays.stream(activeProfiles)
						.filter(profile -> BaseApplicationPropertiesListener.isKnownEnvironment(profile))
						.findFirst();
				result = activeProfile.orElse("DEV").toUpperCase();
			}

			return result;
		}

		@Bean
		public AsinRepository asinRepository() {
			return new AsinRepositoryImpl();
		}

		@Bean
		public MasterDataRepository masterDataRepository() {
			return new MasterDataRepositoryImpl();
		}

		@Bean
		public AsinSegmentationDetailRepository asinSegmentationDetailRepository() {
			return new AsinSegmentationDetailRepositoryImpl();
		}

		@Bean
		public AsinPersistenceMapper asinPersistenceMapper() {
			return new AsinPersistenceMapperImpl();
		}

		@Bean
		public ClientAccountPersistenceMapper clientAccountPersistenceMapper() {
			return new ClientAccountPersistenceMapperImpl();
		}

		@Bean
		public MasterDataPersistenceMapper masterDataPersistenceMapper() {
			return new MasterDataPersistenceMapperImpl();
		}

		@Bean
		public AsinSegmentationDetailPersistenceMapper asinSegmentationDetailPersistenceMapper() {
			return new AsinSegmentationDetailPersistenceMapperImpl();
		}

		@Bean
		public AsinSegmentationValuePersistenceMapper asinSegmentationValuePersistenceMapper() {
			return new AsinSegmentationValuePersistenceMapperImpl();
		}

		@Bean
		public AsinSegmentationTypePersistenceMapper asinSegmentationTypePersistenceMapper() {
			return new AsinSegmentationTypePersistenceMapperImpl();
		}

		@Bean
		public BusinessUnitPersistenceMapper businessUnitPersistenceMapper() {
			return new BusinessUnitPersistenceMapperImpl();
		}

		@Bean
		public ClientCountryPersistenceMapper clientCountryPersistenceMapper() {
			return new ClientCountryPersistenceMapperImpl();
		}

		@Bean
		public ClientPersistenceMapper clientPersistenceMapper() {
			return new ClientPersistenceMapperImpl();
		}

		@Bean
		public CountryPersistenceMapper countryPersistenceMapper() {
			return new CountryPersistenceMapperImpl();
		}

		@Bean
		public DistributorViewLookupPersistenceMapper distributorViewLookupPersistenceMapper() {
			return new DistributorViewLookupPersistenceMapperImpl();
		}
	}

	private static final String JSON_INPUT =
			"{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"releaseDate\"},\"businessUnitId\":26,\"clientCategory\":\"PREMIUM\",\"asinIds\":[],\"typeValueFilters\":[],\"obsoleteAsinTypeId\":4019}";

	private static final String JSON_INPUT_UPSERT =
			"{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"releaseDate\"},\"businessUnitId\":385,\"clientCategory\":\"PREMIUM\",\"asinIds\":[803431],\"typeValueFilters\":[],\"obsoleteAsinTypeId\":4019,\"asinId\":803431,\"asin\":\"B0008E4GWQ\",\"asinUrl\":\"https://www.amazon.com/Multi-Purpose-Professional-Increase-Circulation-Moisturizer/dp/B07GF9WZTT\",\"latestTitle\":\"Herbal Remedies' Multi-Purpose Massage Crème, Professional Massage Cream with Aloe Vera to Relax Sore Muscles, Increase Circulation & Repair Dry Skin, Full Body Massage Moisturizer Cream, 1/2 Gallon Jar\",\"clientAccountName\":\"Herbal Remedies\",\"countryOfOrigin\":\"US\",\"parentAsin\":\"ABC\",\"upc\":\"123\",\"productTitle\":\"aAbB\",\"amazonCost\":1,\"pgdCost\":2,\"msrp\":3,\"map\":4,\"directImportCost\":5,\"bullet1\":\"bullet 1\",\"bullet2\":\"bullet 2\",\"bullet3\":\"bullet 3 \",\"bullet4\":\"bullet 4\",\"bullet5\":\"bullet 5\",\"description\":\"description\",\"keywords\":\"keywords\",\"ingredients\":\"ingredients" +
					"\",\"shelfLife\":\"shelf life\",\"directions\":\"directions\",\"aPlus\":true,\"coo\":\"coo\",\"htsCode\":\"hts\",\"productLength\":123,\"productWidth\":321,\"productHeight\":11,\"productWeight\":22,\"packagedLength\":33,\"packagedWidth\":44,\"packagedHeight\":55,\"packagedWeight\":66,\"caseLength\":77,\"caseWidth\":88,\"caseHeight\":99,\"caseWeight\":22,\"caseQuantity\":32,\"caseGtin14\":\"45\",\"gtinCaseQuantity\":65,\"innerGtin14\":\"34\",\"innerGtinQuantity\":345,\"itk\":\"23\",\"primaryBrowseNode\":\"32\",\"secondaryBrowseNode\":\"55\",\"variatedAsins\":\"\",\"variatedBy\":\"Flavor\",\"active\":true,\"asinCreatedOn\":\"2019-04-30 11:11:30\",\"segmentationDetailFragments\":[{\"id\":1870107,\"segmentationTypeId\":3050,\"segmentationLabel\":\"Brand\",\"segmentationValue\":{\"segmentationValueId\":7845,\"segmentationValue\":\"Herbal Remedies\"}},{\"id\":1871489,\"segmentationTypeId\":3051,\"segmentationLabel\":\"Category\",\"segmentationValue\":{\"segmentationValueId\":7901,\"segmentationValue\":\"Oils\"}},{\"id\":1871806,\"segmentationTypeId\":3052,\"segmentationLabel\":\"Segment\",\"segmentationValue\":{\"segmentationValueId\":7902,\"segmentationValue\":\"Oils\"}},{\"id\":1872117,\"segmentationTypeId\":3053,\"segmentationLabel\":\"SubCategory\",\"segmentationValue\":{\"segmentationValueId\":7900,\"segmentationValue\":\"Oils\"}},{\"id\":4949735,\"segmentationTypeId\":3054,\"segmentationLabel\":\"Manufacturer\",\"segmentationValue\":{\"segmentationValueId\":18872,\"segmentationValue\":\"Herbal Remedies\"}},{\"id\":5542451,\"segmentationTypeId\":4937,\"segmentationLabel\":\"Active\",\"segmentationValue\":{\"segmentationValueId\":21947,\"segmentationValue\":\"Inactive\"}}],\"variatedByArr\":[\"Flavor\"],\"isPantryAsin\":true,\"preparationType\":\"None\",\"image360\":true}";

	private static final String JSON_INPUT_UPSERT_1 =
			"{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"releaseDate\"},\"businessUnitId\":385,\"clientCategory\":\"PREMIUM\",\"asinIds\":[803432],\"typeValueFilters\":[],\"obsoleteAsinTypeId\":4019,\"asinId\":803432,\"parentAsin\":\"ABC\",\"productTitle\":\"aAbB\"}";

	private static final String JSON_INPUT_UPSERT_2 =
			"{\"pagingAttributes\":{\"pageSize\":100,\"pageSizeList\":[5,10,25,50,100],\"totalRecords\":0,\"page\":1,\"orderAscending\":false,\"orderAttribute\":\"releaseDate\"},\"businessUnitId\":385,\"clientCategory\":\"PREMIUM\",\"asinIds\":[803432],\"typeValueFilters\":[],\"obsoleteAsinTypeId\":4019,\"asinId\":803432,\"parentAsin\":\"ABC123\",\"productTitle\":\"aAbB321\"}";


	private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
			.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

	@Ignore
	@Test(groups = "DBIntegration")
	public void testGetAllMasterData() throws JsonProcessingException {

		MasterDataFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT, MasterDataFilter.class);

		Pair<Long, List<MasterDataSegmentationModel>> countAndRecords = asinSegmentationDetailRepository.findAllMasterData(filter, Boolean.TRUE);
		assertEquals("Find All Master Data failed!", Boolean.TRUE, countAndRecords.getRight().size() > 0 );
	}

	@Ignore
	@Test(groups = "DBIntegration")
	public void testUpsertMasterData() throws JsonProcessingException {

		MasterDataFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_UPSERT, MasterDataFilter.class);
		List<Long> asinIds = filter.getAsinIds();

		List<MasterDataModel> modelList = new ArrayList<MasterDataModel>();
		Map<Long, MasterDataModel> masterDataExistingModels = masterDataRepository.getMasterDataMap(filter.getAsinIds());

		Map<Long, MasterDataModel> finalMasterDataExistingModels = masterDataExistingModels;
		asinIds.stream().forEach(x -> {
			if (finalMasterDataExistingModels.containsKey(x)) // update existing record
			{
				MasterDataModel model = finalMasterDataExistingModels.get(x);
				if(filter.getProductTitle() != null)
					model.setProductTitle(filter.getProductTitle());
				if(filter.getParentAsin() != null)
					model.setParentAsin(filter.getParentAsin());
				if(filter.getUpc() != null)
					model.setUpc(filter.getUpc());
				if(filter.getColor() !=null)
					model.setColor(filter.getColor());
				if(filter.getSize() !=null)
					model.setSize(filter.getSize());
				if(filter.getStyle() !=null)
					model.setStyle(filter.getStyle());
				if(filter.getFlavor() !=null)
					model.setFlavor(filter.getFlavor());
				if(filter.getWholeSalePrice() !=null)
					model.setWholeSalePrice(filter.getWholeSalePrice());
				if(filter.getAmazonCost() != null)
					model.setAmazonCost(filter.getAmazonCost());
				if(filter.getPgdCost() != null)
					model.setPgdCost(filter.getPgdCost());
				if(filter.getMsrp() != null)
					model.setMsrp(filter.getMsrp());
				if(filter.getMap() != null)
					model.setMap(filter.getMap());
				if(filter.getDirectFulfillment() != null)
					model.setDirectFulfillment(filter.getDirectFulfillment());
				if(filter.getDirectImportCost() != null)
					model.setDirectImportCost(filter.getDirectImportCost());
				if(filter.getBullet1() != null)
					model.setBullet1(filter.getBullet1());
				if(filter.getBullet2() != null)
					model.setBullet2(filter.getBullet2());
				if(filter.getBullet3() != null)
					model.setBullet3(filter.getBullet3());
				if(filter.getBullet4() != null)
					model.setBullet4(filter.getBullet4());
				if(filter.getBullet5() != null)
					model.setBullet5(filter.getBullet5());
				if(filter.getDescription() != null)
					model.setDescription(filter.getDescription());
				if(filter.getKeywords() != null)
					model.setKeywords(filter.getKeywords());
				if(filter.getIngredients() != null)
					model.setIngredients(filter.getIngredients());
				if(filter.getShelfLife() != null)
					model.setShelfLife(filter.getShelfLife());
				if(filter.getDirections() != null)
					model.setDirections(filter.getDirections());
				if(filter.getaPlus() != null)
					model.setaPlus(filter.getaPlus());
				if(filter.getVideo() != null)
					model.setVideo(filter.getVideo());
				if(filter.getImage360() != null)
					model.setImage360(filter.getImage360());
				if(filter.getHazmat() != null)
					model.setHazmat(filter.getHazmat());
				if(filter.getProp65() != null)
					model.setProp65(filter.getProp65());
				if(filter.getCoo() != null)
					model.setCoo(filter.getCoo());
				if(filter.getHtsCode() != null)
					model.setHtsCode(filter.getHtsCode());
				if(filter.getPreparationType() != null)
					model.setPreparationType(filter.getPreparationType());
				if(filter.getProductLength() != null)
					model.setProductLength(filter.getProductLength());
				if(filter.getProductWidth() != null)
					model.setProductWidth(filter.getProductWidth());
				if(filter.getProductHeight() != null)
					model.setProductHeight(filter.getProductHeight());
				if(filter.getProductWeight() != null)
					model.setProductWeight(filter.getProductWeight());
				if(filter.getPackagedLength() != null)
					model.setPackagedLength(filter.getPackagedLength());
				if(filter.getPackagedWidth() != null)
					model.setPackagedWidth(filter.getPackagedWidth());
				if(filter.getPackagedHeight() != null)
					model.setPackagedHeight(filter.getPackagedHeight());
				if(filter.getPackagedWeight() != null)
					model.setPackagedWeight(filter.getPackagedWeight());
				if(filter.getCaseLength() != null)
					model.setCaseLength(filter.getCaseLength());
				if(filter.getCaseWidth() != null)
					model.setCaseWidth(filter.getCaseWidth());
				if(filter.getCaseHeight() != null)
					model.setCaseHeight(filter.getCaseHeight());
				if(filter.getCaseWeight() != null)
					model.setCaseWeight(filter.getCaseWeight());
				if(filter.getCaseQuantity() != null)
					model.setCaseQuantity(filter.getCaseQuantity());
				if(filter.getCaseGtin14() != null)
					model.setCaseGtin14(filter.getCaseGtin14());
				if(filter.getGtinCaseQuantity() != null)
					model.setGtinCaseQuantity(filter.getGtinCaseQuantity());
				if(filter.getInnerGtin14() != null)
					model.setInnerGtin14(filter.getInnerGtin14());
				if(filter.getInnerGtinQuantity() != null)
					model.setInnerGtinQuantity(filter.getInnerGtinQuantity());
				if(filter.getItk() != null)
					model.setItk(filter.getItk());
				if(filter.getPrimaryBrowseNode() != null)
					model.setPrimaryBrowseNode(filter.getPrimaryBrowseNode());
				if(filter.getSecondaryBrowseNode() != null)
					model.setSecondaryBrowseNode(filter.getSecondaryBrowseNode());
				if(filter.getPantryAsin() != null)
					model.setPantryAsin(filter.getPantryAsin());
				if(filter.getVariatedAsins() != null)
					model.setVariatedAsins(filter.getVariatedAsins());
				if(filter.getVariatedBy() != null)
					model.setVariatedBy(filter.getVariatedBy());
				if(filter.getActive() != null)
					model.setActive(filter.getActive());
				if(filter.getScent() != null)
					model.setScent(filter.getScent());
				if(filter.getVariationGroup() != null)
					model.setVariationGroup(filter.getVariationGroup());



				model.setModifiedBy(1L);
				model.setModifiedOn(new Timestamp(System.currentTimeMillis()));

				modelList.add(model);
			} else { // insert new record

				MasterDataModel model = new MasterDataModel();
				model.setAsin(asinRepository.findById(x));

				model.setProductTitle(filter.getProductTitle());
				model.setParentAsin(filter.getParentAsin());
				model.setUpc(filter.getUpc());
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
				model.setGtinCaseQuantity(filter.getGtinCaseQuantity());
				model.setInnerGtin14(filter.getInnerGtin14());
				model.setInnerGtinQuantity(filter.getInnerGtinQuantity());
				model.setItk(filter.getItk());
				model.setPrimaryBrowseNode(filter.getPrimaryBrowseNode());
				model.setSecondaryBrowseNode(filter.getSecondaryBrowseNode());
				model.setPantryAsin(filter.getPantryAsin());
				model.setVariatedAsins(filter.getVariatedAsins());
				model.setVariatedBy(filter.getVariatedBy());
				model.setScent(filter.getScent());
				model.setVariationGroup(filter.getVariationGroup());

				model.setActive(Boolean.TRUE);
				model.setCreatedBy(2L);

				modelList.add(model);
			}
		});

		masterDataRepository.bulkUpdate(modelList, modelList.size());

		masterDataExistingModels = masterDataRepository.getMasterDataMap(filter.getAsinIds());

		MasterDataModel model = masterDataExistingModels.get(803431L);

		assertEquals("Parent ASIN did not match", Boolean.TRUE, model.getParentAsin().equals("ABC"));
		assertEquals("UPC did not match", Boolean.TRUE, model.getUpc().equals("123"));
		assertEquals("Product title did not match", Boolean.TRUE, model.getProductTitle().equals("aAbB"));
		assertEquals("Amazon cost did not match", Boolean.TRUE, model.getAmazonCost().equals(1.0));
		assertEquals("Pgd cost did not match", Boolean.TRUE, model.getPgdCost().equals(2.0));
		assertEquals("Msrp did not match", Boolean.TRUE, model.getMsrp().equals(3.0));
		assertEquals("Map did not match", Boolean.TRUE, model.getMap().equals(4.0));
		assertEquals("Direct import cost did not match", Boolean.TRUE, model.getDirectImportCost().equals(5.0));
		assertEquals("bullet 1 did not match", Boolean.TRUE, model.getBullet1().equals("bullet 1"));
		assertEquals("bullet 2 did not match", Boolean.TRUE, model.getBullet2().equals("bullet 2"));
		assertEquals("bullet 3 did not match", Boolean.TRUE, model.getBullet3().equals("bullet 3 "));
		assertEquals("bullet 4 did not match", Boolean.TRUE, model.getBullet4().equals("bullet 4"));
		assertEquals("bullet 5 did not match", Boolean.TRUE, model.getBullet5().equals("bullet 5"));
		assertEquals("Description did not match", Boolean.TRUE, model.getDescription().equals("description"));
		assertEquals("Keywords did not match", Boolean.TRUE, model.getKeywords().equals("keywords"));
		assertEquals("Ingredients did not match", Boolean.TRUE, model.getIngredients().equals("ingredients"));
		assertEquals("Shelf life did not match", Boolean.TRUE, model.getShelfLife().equals("shelf life"));
		assertEquals("Directions did not match", Boolean.TRUE, model.getDirections().equals("directions"));
		assertEquals("Aplus did not match", Boolean.TRUE, model.getaPlus());
		assertEquals("Coo did not match", Boolean.TRUE, model.getCoo().equals("coo"));
		assertEquals("Hts code did not match", Boolean.TRUE, model.getHtsCode().equals("hts"));

		assertEquals("did not match", Boolean.TRUE, model.getProductLength().equals(123.0));
		assertEquals("Product width did not match", Boolean.TRUE, model.getProductWidth().equals(321.0));
		assertEquals("did not match", Boolean.TRUE, model.getProductHeight().equals(11.0));
		assertEquals("Product weight did not match", Boolean.TRUE, model.getProductWeight().equals(22.0));
		assertEquals("Packaged length did not match", Boolean.TRUE, model.getPackagedLength().equals(33.0));
		assertEquals("Packaged width did not match", Boolean.TRUE, model.getPackagedWidth().equals(44.0));
		assertEquals("Packaged height did not match", Boolean.TRUE, model.getPackagedHeight().equals(55.0));
		assertEquals("Packaged weight did not match", Boolean.TRUE, model.getPackagedWeight().equals(66.0));
		assertEquals("Case length did not match", Boolean.TRUE, model.getCaseLength().equals(77.0));
		assertEquals("Case width did not match", Boolean.TRUE, model.getCaseWidth().equals(88.0));
		assertEquals("Case height did not match", Boolean.TRUE, model.getCaseHeight().equals(99.0));
		assertEquals("Case weight did not match", Boolean.TRUE, model.getCaseWeight().equals(22.0));
		assertEquals("Case quantity did not match", Boolean.TRUE, model.getCaseQuantity().equals(32));

		assertEquals("CaseGtin14 did not match", Boolean.TRUE, model.getCaseGtin14().equals("45"));
		assertEquals("InnerGtin14 did not match", Boolean.TRUE, model.getInnerGtin14().equals("34"));
		assertEquals("InnerGtinQuantity did not match", Boolean.TRUE, model.getInnerGtinQuantity().equals(345));
		assertEquals("Itk did not match", Boolean.TRUE, model.getItk().equals("23"));
		assertEquals("PrimaryBrowseNode did not match", Boolean.TRUE, model.getPrimaryBrowseNode().equals("32"));
		assertEquals("SecondaryBrowseNode did not match", Boolean.TRUE, model.getSecondaryBrowseNode().equals("55"));
		assertEquals("VariatedBy did not match", Boolean.TRUE, model.getVariatedBy().equals("Flavor"));
		assertEquals("Active did not match", Boolean.TRUE, model.getActive());
	}

	@Ignore
	@Test(groups = "DBIntegration")
	public void testMasterData() throws JsonProcessingException {

		MasterDataFilter filter = OBJECT_MAPPER.readValue(JSON_INPUT_UPSERT_1, MasterDataFilter.class);
		List<Long> asinIds = filter.getAsinIds();

		List<MasterDataModel> modelList = new ArrayList<MasterDataModel>();
		Map<Long, MasterDataModel> masterDataExistingModels = masterDataRepository.getMasterDataMap(filter.getAsinIds());

		Boolean isNewlyCreated = Boolean.FALSE;
		Map<Long, MasterDataModel> finalMasterDataExistingModels = masterDataExistingModels;
		MasterDataFilter finalFilter = filter;
		asinIds.stream().forEach(x -> {
			if (finalMasterDataExistingModels.containsKey(x)) // update existing record
			{
				MasterDataModel model = finalMasterDataExistingModels.get(x);
				if(finalFilter.getProductTitle() != null)
					model.setProductTitle(finalFilter.getProductTitle());
				if(finalFilter.getParentAsin() != null)
					model.setParentAsin(finalFilter.getParentAsin());

				model.setModifiedBy(1L);
				model.setModifiedOn(new Timestamp(System.currentTimeMillis()));

				modelList.add(model);
			} else { // insert new record

				MasterDataModel model = new MasterDataModel();
				model.setAsin(asinRepository.findById(x));

				model.setProductTitle(finalFilter.getProductTitle());
				model.setParentAsin(finalFilter.getParentAsin());

				model.setActive(Boolean.TRUE);
				model.setCreatedBy(2L);

				modelList.add(model);
			}
		});

		masterDataRepository.bulkUpdate(modelList, modelList.size());

		filter = OBJECT_MAPPER.readValue(JSON_INPUT_UPSERT_2, MasterDataFilter.class);

		MasterDataModel model =null;
		if(finalMasterDataExistingModels!= null && finalMasterDataExistingModels.size()>0)
		{
			model = finalMasterDataExistingModels.get(filter.getAsinIds().get(0));
		}
		else
		{
			Map<Long, MasterDataModel> masterDataNewModels = masterDataRepository.getMasterDataMap(filter.getAsinIds());
			model = masterDataNewModels.get(filter.getAsinIds().get(0));
			isNewlyCreated = Boolean.TRUE;
		}

		if(filter.getProductTitle() != null)
			model.setProductTitle(filter.getProductTitle());
		if(filter.getParentAsin() != null)
			model.setParentAsin(filter.getParentAsin());

		model.setModifiedBy(1L);
		model.setModifiedOn(new Timestamp(System.currentTimeMillis()));

		modelList.add(model);

		List<MasterDataAsinLogModel> masterDataModels = masterDataRepository.fetchMasterDataAsinHistory(filter.getBusinessUnitId(), filter.getAsinIds());
		//MasterDataModel model = masterDataExistingModels.get(803432L);

		if(isNewlyCreated)
		{
			assertEquals("Asin history should not be updated for newly added asins", Boolean.TRUE, masterDataModels.size() == 0); // means record is not there in log table against given asin
		}
		else {
			assertEquals("Asin history should be maintained", Boolean.TRUE, masterDataModels.size() > 0) ; // means record is there in log table against given asin
		}
	}

	@Ignore
	@Test(groups = "DBIntegration")
	public void testMasterDataFileHistory() throws JsonProcessingException {

		List<MasterDataFileLogsModel> models = masterDataRepository.fetchMasterDataHistoryFiles(385L);

		Assert.notNull(models,"file logs can not be null");
	}

	@Ignore
	@Test(groups = "DBIntegration")
	public void testMasterDataASINLevelHistory() throws JsonProcessingException {

		List<MasterDataModel> modelList = new ArrayList<MasterDataModel>();
		MasterDataModel masterDataExistingModel = masterDataRepository.getMasterDataByAsinId(803431L);

		Boolean isNewlyCreated = Boolean.FALSE;

		if (masterDataExistingModel == null)
		{ // insert new record

			MasterDataModel model = new MasterDataModel();
			model.setAsin(asinRepository.findById(803431L));

			model.setProductTitle("test title");
			model.setParentAsin("test parent asin");

			model.setActive(Boolean.TRUE);
			model.setCreatedBy(2L);

			modelList.add(model);

			isNewlyCreated = Boolean.TRUE;
		}
		masterDataRepository.bulkUpdate(modelList, modelList.size());
		List<MasterDataAsinLogModel> results = masterDataRepository.fetchMasterDataAsinHistory(385L,new ArrayList<>(Arrays.asList(803431L)));

		if(isNewlyCreated)
		{
			assertEquals("Asin history should not be updated for newly added asins", Boolean.TRUE, results.size() == 0); // means record is not there in log table against given asin
		}
		else {
			assertEquals("Asin history should be maintained", Boolean.TRUE, results.size() > 0) ; // means record is there in log table against given asin
		}
	}

	@Ignore
	@Test(groups = "DBIntegration")
	public void testMasterDataASINUpdateTime() throws JsonProcessingException {

		List<MasterDataModel> modelList = new ArrayList<MasterDataModel>();
		MasterDataModel masterDataExistingModel = masterDataRepository.getMasterDataByAsinId(803431L);

		if (masterDataExistingModel == null)
		{ // insert new record
			MasterDataModel model = new MasterDataModel();
			model.setAsin(asinRepository.findById(803431L));

			model.setProductTitle("test title");
			model.setParentAsin("test parent asin");

			model.setActive(Boolean.TRUE);
			model.setCreatedBy(2L);

			modelList.add(model);
		}
		masterDataRepository.bulkUpdate(modelList, modelList.size());
		String lastUpdateTime = masterDataRepository.fetchLastUpdateTime(385L);

		Assert.notNull(lastUpdateTime,"last update time can not be null");
	}

	@Test
	public void testASINHistoryQuery() {

		final String EXPECTED_QUERY = "SELECT distinct logs.ASIN_ID, TA.asin, CA.NAME CLIENT_ACCOUNT_NAME, CA.REGION, logs.PRODUCT_TITLE, logs.PARENT_ASIN, logs.UPC, logs.COLOR, logs.SIZE, logs.STYLE, logs.FLAVOR, logs.WHOLE_SALE_PRICE, logs.IS_ACTIVE, logs.AMAZON_COST, logs.PGD_COST, logs.MSRP, logs.MAP, logs.DIRECT_FULFILLMENT,\n" +
				"logs.DIRECT_IMPORT_COST, logs.BULLET_1, logs.BULLET_2, logs.BULLET_3, logs.BULLET_4, logs.BULLET_5, logs.DESCRIPTION, logs.KEYWORDS, logs.INGREDIENTS, logs.SHELF_LIFE,\n" +
				"logs.DIRECTIONS, logs.A_PLUS, logs.VIDEO, logs.IMAGE_360, logs.HAZMAT, logs.PROP_65, logs.COO, logs.HTS_CODE, logs.PREPARATION_TYPE, logs.PRODUCT_LENGTH, logs.PRODUCT_WIDTH,\n" +
				"logs.PRODUCT_HEIGHT, logs.PRODUCT_WEIGHT, logs.PACKAGED_LENGTH, logs.PACKAGED_WIDTH, logs.PACKAGED_HEIGHT, logs.PACKAGED_WEIGHT, logs.CASE_LENGTH, logs.CASE_WIDTH,\n" +
				"logs.CASE_HEIGHT, logs.CASE_WEIGHT, logs.CASE_QTY, logs.CASE_GTIN_14, logs.INNER_GTIN_14, logs.INNER_GTIN_QTY, logs.ITK, logs.PRIMARY_BROWSE_NODE,\n" +
				"logs.SECONDARY_BROWSE_NODE, logs.IS_PANTRY_ASIN, logs.VARIATED_ASINS, logs.VARIATED_BY, logs.CREATED_ON 'ASIN_CREATED_ON',\n" +
				"user.FIRST_NAME 'USER', logs.PROFITABILITY, TA.asin_title 'LATEST_TITLE', logs.PARENT_ASIN_TITLE, logs.EAN, logs.SCENT, logs.VARIATION_GROUP, logs.ITEM_TYPE_KEYWORD, logs.ITEM_TYPE_NAME,\n" +
				"logs.MODEL_NAME, logs.PRODUCT_TYPE, logs.DEPARTMENT, logs.MODEL_NAME_OPT, logs.STYLE_OPT_GROUPING, logs.CLOSURE_TYPE,\n" +
				"logs.ITEM_FORM, logs.MODEL_NUMBER, logs.BULLET_6 from T_PRODUCT_DETAILS_ASIN_LOGS logs \n" +
				" INNER Join T_USER user ON logs.User_ID= user.ID \n" +
				" JOIN T_ASIN TA ON TA.ID = logs.ASIN_ID AND TA.is_active = 'Y' AND TA.is_deleted = 'N' \n" +
				" JOIN T_CLIENT_ACCOUNT CA ON CA.ID = TA.client_account_id AND CA.IS_ACTIVE = 'Y'\n" +
				" JOIN T_PRODUCT_DETAILS TPD ON TPD.ASIN_ID = logs.ASIN_ID\n" +
				" JOIN T_BUSINESS_UNIT_CLIENT_ACCOUNT BCA ON BCA.CLIENT_ACCOUNT_ID = TA.client_account_id\n" +
				" WHERE BCA.BUSINESS_UNIT_ID = :bu AND TA.ID in :Ids ORDER BY logs.CREATED_ON ;";

		MasterDataRepositoryImpl repository = new MasterDataRepositoryImpl();

		String query = repository.fetchMasterDataAsinHistoryQuery();

		assertEquals(EXPECTED_QUERY, query);
	}

	@Test
	public void testFileHistoryQuery() {

		final String EXPECTED_QUERY = "SELECT logs.ID,logs.FILE_NAME,logs.S3_PATH,logs.CREATED_ON,user.FIRST_NAME 'USER', logs.UPDATED_FILE_S3_PATH from T_PRODUCT_DETAILS_FILE_LOGS logs INNER Join T_USER user ON logs.User_ID= user.ID WHERE BUSINESS_UNIT_ID = :bu ORDER BY CREATED_ON DESC LIMIT 3;";
		MasterDataRepositoryImpl repository = new MasterDataRepositoryImpl();

		String query = repository.fetchMasterDataHistoryFilesQuery();

		assertEquals(EXPECTED_QUERY, query);
	}

	@Test
	public void testLastUpdateTimeQuery() {

		final String EXPECTED_QUERY = "SELECT logs.ID,logs.FILE_NAME,logs.S3_PATH,logs.CREATED_ON,user.FIRST_NAME 'USER', logs.UPDATED_FILE_S3_PATH from T_PRODUCT_DETAILS_FILE_LOGS logs INNER Join T_USER user ON logs.User_ID= user.ID WHERE BUSINESS_UNIT_ID = :bu ORDER BY CREATED_ON DESC LIMIT 3;";
		MasterDataRepositoryImpl repository = new MasterDataRepositoryImpl();

		String query = repository.fetchMasterDataHistoryFilesQuery();

		assertEquals(EXPECTED_QUERY, query);
	}
}
