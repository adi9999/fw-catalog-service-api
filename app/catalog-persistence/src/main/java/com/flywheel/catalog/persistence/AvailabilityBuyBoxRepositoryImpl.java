
package com.flywheel.catalog.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.flywheel.catalog.api.model.availabilitybuybox.ASINHealthWidgetModel;
import com.flywheel.catalog.api.model.availabilitybuybox.ASINLevelCommentModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityHealthModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityStatusPanelModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityTrendModel;
import com.flywheel.catalog.api.model.availabilitybuybox.AvailabilityWidgetModel;
import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxOwnershipTrendModel;
import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxOwnershipWidgetModel;
import com.flywheel.catalog.api.model.availabilitybuybox.BuyBoxWinnersModel;
import com.flywheel.catalog.api.repository.AvailabilityBuyBoxRepository;
import com.flywheel.commons.dbquery.AvailabilityBuyBoxDBQuery;
import com.flywheel.commons.filter.ChangeReportFilter;

/**
 * @author fmushtaq
 *
 */
@Repository
public class AvailabilityBuyBoxRepositoryImpl implements AvailabilityBuyBoxRepository {

	@Autowired
	@Qualifier("redshiftJdbcTemplate")
	private JdbcTemplate redshiftTemplate;

	@Autowired
	@Qualifier("redshiftJdbcNamedTemplate")
	private NamedParameterJdbcTemplate redshiftNamedJdbcTemplate;

	@Override
	public List<AvailabilityWidgetModel> getAvailabilityWidget(ChangeReportFilter filter) {

		List<AvailabilityWidgetModel> widget = new ArrayList<>();
		Pair<String, MapSqlParameterSource> sql = AvailabilityBuyBoxDBQuery.availabilityWidgetQuery(filter);

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {
			widget.add(AvailabilityWidgetModel.build(
					row.get("instock_percentage") == null ? "0" : (String) row.get("instock_percentage").toString(),
					row.get("stock_exceptions") == null ? "0" : (String) row.get("stock_exceptions").toString()));
		}
		return widget;

	}

	@Override
	public List<AvailabilityStatusPanelModel> getAvailabilityStatusPanel(ChangeReportFilter filter) {
		List<AvailabilityStatusPanelModel> panel = new ArrayList<>();
		Pair<String, MapSqlParameterSource> sql = AvailabilityBuyBoxDBQuery.availabilityStatusPanelQuery(filter);

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {
			panel.add(AvailabilityStatusPanelModel.build((String) row.get("consumeravailability").toString(),
					(String) row.get("availabilitycount").toString(),
					row.get("colorCode") == null ? "" : (String) row.get("colorCode").toString()));

		}
		return panel;
	}

	@Override
	public List<AvailabilityTrendModel> getAvailabilityTrendPanel(ChangeReportFilter filter) {
		List<AvailabilityTrendModel> trend = new ArrayList<>();
		Pair<String, MapSqlParameterSource> sql = AvailabilityBuyBoxDBQuery.availabilityTrendQuery(filter);

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {
			trend.add(AvailabilityTrendModel.build(row.get("consumeravailability").toString(),
					row.get("availabilitycount").toString(), row.get("download_date").toString(),
					row.get("colorCode") == null ? "" : row.get("colorCode").toString()));

		}
		return trend;
	}

	@Override
	public List<BuyBoxOwnershipWidgetModel> getBuyBoxOwnershipWidget(ChangeReportFilter filter) {
		List<BuyBoxOwnershipWidgetModel> widget = new ArrayList<>();
		Pair<String, MapSqlParameterSource> sql = AvailabilityBuyBoxDBQuery.buyBoxOwnershipWidgetQuery(filter);
		
		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {
			widget.add(BuyBoxOwnershipWidgetModel.build(
					row.get("winning_percentage") == null ? "" : row.get("winning_percentage").toString(),
					row.get("lossing_percentage") == null ? "" : row.get("lossing_percentage").toString()));

		}
		return widget;
	}

	@Override
	public List<BuyBoxOwnershipTrendModel> getBuyBoxOwnershipTrend(ChangeReportFilter filter) {
		List<BuyBoxOwnershipTrendModel> widget = new ArrayList<>();
		Pair<String, MapSqlParameterSource> sql = AvailabilityBuyBoxDBQuery.buyBoxOwnershipTrendQuery(filter);

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {
			widget.add(BuyBoxOwnershipTrendModel.build(
					row.get("winning_percentage") == null ? "0" : row.get("winning_percentage").toString(),
					row.get("lossing_percentage") == null ? "0"
							: row.get("lossing_percentage").toString(),
							row.get("download_date") == null ? "" : row.get("download_date").toString()));

		}
		return widget;
	}

	@Override
	public List<BuyBoxWinnersModel> getBuyBoxWinnerList(ChangeReportFilter filter) {
		List<BuyBoxWinnersModel> widget = new ArrayList<>();
		Pair<String, MapSqlParameterSource>  sql = AvailabilityBuyBoxDBQuery.buyBoxWinnersListQuery(filter, false);

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {
			widget.add(BuyBoxWinnersModel.build(row.get("buy_box_owner").toString(),
					row.get("asincount").toString(),
					row.get("avgPriceGap") == null ? "" : row.get("avgPriceGap").toString(),
					row.get("sellerURL") == null ? "" : row.get("sellerURL").toString()));

		}
		return widget;
	}

	@Override
	public List<ASINHealthWidgetModel> getASINHealthWidget(ChangeReportFilter filter) {
		List<ASINHealthWidgetModel> widget = new ArrayList<>();
		Pair<String, MapSqlParameterSource> sql = AvailabilityBuyBoxDBQuery.asinHealthWidgetQuery(filter);

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {
			widget.add(ASINHealthWidgetModel.build((String) row.get("health").toString(),
					(String) row.get("healthpercentage").toString()));

		}
		return widget;
	}

	@Override
	public List<String> getBuyBoxWinnerASINList(ChangeReportFilter filter) {
		List<String> widget = new ArrayList<>();
		Pair<String, MapSqlParameterSource> sql = AvailabilityBuyBoxDBQuery.buyBoxWinnersASINListQuery(filter);

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(),sql.getRight());

		for (Map<String, Object> row : rows) {
			widget.add((String) row.get("asin").toString());
		}
		return widget;
	}

	@Override
	public List<ASINLevelCommentModel> getASINLevelComment(ChangeReportFilter filter) {
		List<ASINLevelCommentModel> widget = new ArrayList<>();
		Pair<String, MapSqlParameterSource> sql = AvailabilityBuyBoxDBQuery.asinLevelCommentQuery(filter);

		List<Map<String, Object>> rows = redshiftNamedJdbcTemplate.queryForList(sql.getLeft(), sql.getRight());

		for (Map<String, Object> row : rows) {
			widget.add(ASINLevelCommentModel.build((String) row.get("asin").toString(),
					row.get("product_title") == null ? "" : row.get("product_title").toString(),
					(Boolean) row.get("isPriorityASIN"),
					row.get("product_image") == null ? "" : row.get("product_image").toString(),
					row.get("comment") == null ? "" : row.get("comment").toString()));

		}
		return widget;
	}

	@Override
	public List<AvailabilityHealthModel> findAllHealth() {
		List<AvailabilityHealthModel> health = new ArrayList<>();
		String sql = AvailabilityBuyBoxDBQuery.findAllHealthQuery();
		List<Map<String, Object>> rows = redshiftTemplate.queryForList(sql);

		for (Map<String, Object> row : rows) {
			health.add(AvailabilityHealthModel.build((Integer) row.get("id"), (String) row.get("health")));

		}
		return health;
	}

}
