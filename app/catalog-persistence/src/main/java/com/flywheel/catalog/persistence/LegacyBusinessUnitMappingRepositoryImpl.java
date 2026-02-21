package com.flywheel.catalog.persistence;

import com.flywheel.catalog.api.model.sync.LegacyBusinessUnitModel;
import com.flywheel.catalog.api.repository.LegacyBusinessUnitMappingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class LegacyBusinessUnitMappingRepositoryImpl implements LegacyBusinessUnitMappingRepository {

    private static final String GET_BUSINESS_UNIT_MAPPING = "SELECT _business_unit.ID businessUnitId, _business_unit_client_account.CLIENT_ACCOUNT_ID clientAccountId," +
            " _mapping.businessUnitId centralBusinessUnitId, _mapping.organizationId centralOrganizationId, _mapping.domain, _mapping.market region" +
            "    FROM T_BUSINESS_UNIT _business_unit " +
            "             JOIN T_BUSINESS_UNIT_CLIENT_ACCOUNT _business_unit_client_account ON _business_unit_client_account.business_unit_id = _business_unit.id" +
            "    JOIN legacy_bu_mapping _mapping ON _mapping.filaBU = _business_unit.ID" +
            "    WHERE _business_unit.IS_DELETED = 'N'" +
            " AND _mapping.businessUnitId IN (:businessUnitIds);";

    @Autowired
    @Qualifier("mysqlJdbcNamedTemplateReplica")
    protected NamedParameterJdbcTemplate mysqlNamedReplica;

    @Override
    public List<LegacyBusinessUnitModel> fetchBusinessUnitMapping(List<String> centralBusinessUnitId) {
        return mysqlNamedReplica.query(GET_BUSINESS_UNIT_MAPPING, new MapSqlParameterSource("businessUnitIds", centralBusinessUnitId),
                new BeanPropertyRowMapper<>(LegacyBusinessUnitModel.class));
    }
}
