/**
 * 
 */
package com.flywheel.catalog.persistence.entity;

import javax.persistence.*;

import com.flywheel.commons.entity.AbstractEntity;

/**
 * @author z.shahid
 *
 */
@Entity
@NamedQueries({
		@NamedQuery(query =
				"SELECT pdpColumnsEntity FROM PdpColumnEntity pdpColumnsEntity " +
						"WHERE pdpColumnsEntity.value IN (:values)",
				name = PdpColumnEntity.GET_ALL_BY_VALUES)
})
@Table(name = "T_PDP_COLUMN")
public class PdpColumnEntity extends AbstractEntity{

	public static final String GET_ALL_BY_VALUES = "GET_ALL_BY_VALUES";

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
