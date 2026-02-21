package com.flywheel.catalog.persistence.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;

import com.flywheel.commons.datatype.DataDownloadType;
import com.flywheel.commons.entity.AbstractEntity;

/**
 * 
 * @author mhameed
 *
 */
@Entity
@Table(name = "T_DATA_DOWNLOAD_COLUMN")
@NamedQueries({
		@NamedQuery(query = "SELECT ddc FROM DataDownloadColumnEntity ddc WHERE ddc.type = :type AND ddc.value IN (:values)", name = DataDownloadColumnEntity.GET_COLUMNS_BY_TYPE_AND_VALUES) })
public class DataDownloadColumnEntity extends AbstractEntity {

	public static final String GET_COLUMNS_BY_TYPE_AND_VALUES = "GET_COLUMNS_BY_TYPE_AND_VALUES";

	private String value;

	private String label;

	private DataDownloadType type;

	@Column(name = "VALUE", nullable = false, length = 100)
	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	@Column(name = "LABEL", nullable = false, length = 100)
	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	@Enumerated(EnumType.STRING)
	@Column(name = "DATA_TYPE", nullable = false, length = 50)
	public DataDownloadType getType() {
		return type;
	}

	public void setType(DataDownloadType type) {
		this.type = type;
	}
}