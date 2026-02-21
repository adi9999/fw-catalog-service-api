/**
 * 
 */
package com.flywheel.catalog.persistence.entity;

import javax.persistence.*;

import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author fmushtaq
 *
 */
@Entity
@NamedQueries({
		@NamedQuery(query =
				"SELECT changeReportColumnsEntity FROM ChangeReportColumnEntity changeReportColumnsEntity " +
						"WHERE changeReportColumnsEntity.value IN (:values)",
				name = ChangeReportColumnEntity.GET_ALL_CHANGE_REPORT_COLUMNS_BY_VALUES)
})
@Table(name = "T_ASIN_DASHBOARD_COLUMN")
public class ChangeReportColumnEntity extends AbstractEntity{

	public static final String GET_ALL_CHANGE_REPORT_COLUMNS_BY_VALUES = "GET_ALL_CHANGE_REPORT_COLUMNS_BY_VALUES";

	private String value;

	private String label;

	@Column(name = "VALUE")
	public String getValue() {
		return value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	@Column(name = "LABEL")
	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}
}
