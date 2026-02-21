package com.flywheel.catalog.persistence;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.asinavailability.AsinAvailabilityPriceInfoModel;
import com.flywheel.catalog.api.model.asinavailability.AsinAvailabilityPriceModel;
import com.flywheel.catalog.api.repository.AsinAvailabilityIssuesRepository;
import com.flywheel.commons.datatype.Order;
import com.flywheel.commons.datatype.PaginationList;
import com.flywheel.commons.dbquery.CatalogDBQuery;
import com.flywheel.commons.filter.ChangeReportFilter;
import com.flywheel.commons.filter.PagingAttributes;

/**
 * @author z.shahid
 *
 */

@Repository
public class AsinAvailabilityIssuesRepositoryImpl implements AsinAvailabilityIssuesRepository {

	@Autowired
	@Qualifier("redshiftJdbcTemplate")
	private JdbcTemplate redshiftTemplate;

	@Autowired
	@Qualifier("redshiftJdbcNamedTemplate")
	private NamedParameterJdbcTemplate redshiftNamedJdbcTemplate;

	@Override
	public PaginationList<AsinAvailabilityPriceModel> getAsinAvaiabilityIssues(ChangeReportFilter filter) {

		Long recordsCount = 0L;
		String platForm = "";

		PagingAttributes pagingAttributes = filter.getPagingAttributes();

		Integer limit = pagingAttributes.getPageSize();
		Integer offset = (pagingAttributes.getPage() - 1) * limit;

		if (filter.getPlatForm() != null) {
			platForm = filter.getPlatForm();
		}

//		boolean shouldAttachMetricWhereClause = filter.getMasterSetMetricFilters() != null
//				&& !filter.getMasterSetMetricFilters().isEmpty();

		Pair<String, MapSqlParameterSource> query = CatalogDBQuery.generateAsinAvailabilityIssuesQuery(filter.getShowMe(),
				filter.getBusinessUnitId(), filter.getAsinIds(), filter.getStartDate(), filter.getEndDate(), platForm,
				filter.getSegmentationFilters(), filter.getSegmentStatus(), filter.getObsoleteAsinTypeId(), pagingAttributes.getOrderAttribute(),
				pagingAttributes.getOrderAscending() ? Order.ASC : Order.DESC, limit, offset,
				filter.getAvailabilityGroup());

		List<AsinAvailabilityPriceModel> asinAvailabilityPriceModelList = new ArrayList<>();
		if (query != null) {
			List<Map<String, Object>> resultRows = redshiftNamedJdbcTemplate.queryForList(query.getLeft(), query.getRight());
			if (resultRows.size() > 0) {
				Object rowObject = resultRows.get(0).get("totalrows");
				recordsCount = rowObject == null ? null : (Long) rowObject;

				Map<Long, List<Map<String, Object>>> index = resultRows.stream()
						.collect(Collectors.groupingBy(x -> (Long) x.get("asinid")));

				for (Entry<Long, List<Map<String, Object>>> entry : index.entrySet()) {
					Long asinId = entry.getValue().get(0).get("asinid") == null ? null
							: (Long) entry.getValue().get(0).get("asinid");
					String region = entry.getValue().get(0).get("region") == null ? null
							: (String) entry.getValue().get(0).get("region");
					String asin = entry.getValue().get(0).get("asin") == null ? null
							: (String) entry.getValue().get(0).get("asin");
					String productImage = entry.getValue().get(0).get("product_image") == null ? null
							: (String) entry.getValue().get(0).get("product_image");
					String asinTitle = entry.getValue().get(0).get("asin_title") == null ? null
							: (String) entry.getValue().get(0).get("asin_title");
					BigDecimal lastMonthCogsPercentage = entry.getValue().get(0)
							.get("last_month_cogs_percentage") == null ? null
									: (BigDecimal) entry.getValue().get(0).get("last_month_cogs_percentage");
					Boolean isPriorityAsin = entry.getValue().get(0).get("ispriorityasin") == null ? null
							: (Boolean) entry.getValue().get(0).get("ispriorityasin");
					String uri = entry.getValue().get(0).get("uri") == null ? null
							: (String) entry.getValue().get(0).get("uri");
					String comment = entry.getValue().get(0).get("comment") == null ? null
							: (String) entry.getValue().get(0).get("comment");
					Boolean deletedAsin = entry.getValue().get(0).get("deletedasin") != null ? Boolean.TRUE
							: Boolean.FALSE;
					String clientAccountName = entry.getValue().get(0).get("clientaccountname") == null ? null
							: (String) entry.getValue().get(0).get("clientaccountname");

					List<AsinAvailabilityPriceInfoModel> infoModelList = new ArrayList<>();
					List<Map<String, Object>> rows = entry.getValue();

					rows.forEach(y -> {
						String date = (String) y.get("date");
						BigDecimal price = (BigDecimal) y.get("avgobservedprice");
						String availabilityGroup = (String) y.get("availabilitygroup");
						String consumerAvailability = (String) y.get("consumeravailability");
						Integer priceIncrease = (Integer) y.get("price_status");

						infoModelList.add(AsinAvailabilityPriceInfoModel.build(date, price, availabilityGroup,
								consumerAvailability, priceIncrease));
					});

					asinAvailabilityPriceModelList
							.add(AsinAvailabilityPriceModel.build(asinId, region, asin, productImage, asinTitle,
									lastMonthCogsPercentage, isPriorityAsin, uri, comment, deletedAsin, clientAccountName, infoModelList));
				}

				sortList(asinAvailabilityPriceModelList, pagingAttributes.getOrderAscending(),
						pagingAttributes.getOrderAttribute());

			}
		}

		return buildPaginationList(pagingAttributes.getPage(), pagingAttributes.getPageSize(), recordsCount,
				pagingAttributes.getOrderAttribute(), pagingAttributes.getOrderAscending(),
				asinAvailabilityPriceModelList);
	}

	private <M> PaginationList<AsinAvailabilityPriceModel> buildPaginationList(Integer page, Integer pageSize,
			Long count, String orderAttribute, Boolean orderAscending, List<AsinAvailabilityPriceModel> pageData) {

		Long pageCount = (count / pageSize) + ((count % pageSize) > 0 ? 1 : 0);
		PaginationList<AsinAvailabilityPriceModel> paginationList = new PaginationList<>();
		paginationList.setItems(pageData);
		paginationList.getMeta().setTotalCount(count);
		paginationList.getMeta().setCurrentPage(page);
		paginationList.getMeta().setPageSize(pageSize);
		paginationList.getMeta().setSortAscending(orderAscending);
		paginationList.getMeta().setSortAttribute(orderAttribute);
		paginationList.getMeta().setPageCount(pageCount.intValue());
		return paginationList;
	}

	private void sortList(List<AsinAvailabilityPriceModel> asinAvailabilityPriceModelList, Boolean orderAscending, String orderAttribute) 
	{
		if(orderAscending)
		{
			if(orderAttribute.equals("lastMonthCogsPercentage"))
				asinAvailabilityPriceModelList.sort(Comparator.comparing(AsinAvailabilityPriceModel::getLastMonthCogsPercentage, Comparator.nullsLast(Comparator.naturalOrder())));
			else if(orderAttribute.equals("asinTitle"))
				asinAvailabilityPriceModelList.sort(Comparator.comparing(AsinAvailabilityPriceModel::getAsinTitle, Comparator.nullsLast(Comparator.naturalOrder())));
			else if(orderAttribute.equals("asin"))
				asinAvailabilityPriceModelList.sort(Comparator.comparing(AsinAvailabilityPriceModel::getAsin, Comparator.nullsLast(Comparator.naturalOrder())));
			else if(orderAttribute.equals("comment"))
				asinAvailabilityPriceModelList.sort(Comparator.comparing(AsinAvailabilityPriceModel::getComment, Comparator.nullsLast(Comparator.naturalOrder())));
		}
	    else
	    {
	    	if(orderAttribute.equals("lastMonthCogsPercentage"))
				asinAvailabilityPriceModelList.sort(Comparator.comparing(AsinAvailabilityPriceModel::getLastMonthCogsPercentage, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
			else if(orderAttribute.equals("asinTitle"))
				asinAvailabilityPriceModelList.sort(Comparator.comparing(AsinAvailabilityPriceModel::getAsinTitle, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
			else if(orderAttribute.equals("asin"))
				asinAvailabilityPriceModelList.sort(Comparator.comparing(AsinAvailabilityPriceModel::getAsin, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
			else if(orderAttribute.equals("comment"))
				asinAvailabilityPriceModelList.sort(Comparator.comparing(AsinAvailabilityPriceModel::getComment, Comparator.nullsFirst(Comparator.naturalOrder())).reversed());
	    }
	}

}
