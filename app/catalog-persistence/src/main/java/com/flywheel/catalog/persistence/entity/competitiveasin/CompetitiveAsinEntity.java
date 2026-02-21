package com.flywheel.catalog.persistence.entity.competitiveasin;

import com.flywheel.catalog.persistence.entity.client.BusinessUnitEntity;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "T_COMPETITIVE_ASIN")
@NamedQueries({
		@NamedQuery(query =
				"SELECT competitiveAsin FROM CompetitiveAsinEntity AS competitiveAsin " +
						"WHERE " +
						"competitiveAsin.id IN (:competitiveAsinIds) AND " +
						"competitiveAsin.deleted = false AND competitiveAsin.active = true",
				name = CompetitiveAsinEntity.GET_ALL_BY_COMPETITIVE_ASIN_IDS)
})
public class CompetitiveAsinEntity {

	public static final String GET_ALL_BY_COMPETITIVE_ASIN_IDS = "GET_ALL_BY_COMPETITIVE_ASIN_IDS";

	private BusinessUnitEntity busineesUnit;

	private Long id;

	private String asin;

	private String country;

	private String title;

	private String platform;

	private String url;

	private Float cost;

	private Boolean active = Boolean.TRUE;

	private Boolean deleted = Boolean.FALSE;

	private Timestamp createdOn;

	private Timestamp redshiftCreatedOn;

	@Id
	@Column(name = "ID")
	@GeneratedValue(strategy = GenerationType.AUTO, generator = "native")
	@GenericGenerator(name = "native", strategy = "native")
	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	@Column(name = "ASIN")
	public String getAsin() {
		return asin;
	}

	public void setAsin(String asin) {
		this.asin = asin;
	}

	@Column(name = "COUNTRY")
	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	@Column(name = "TITLE")
	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	@Column(name = "PLATFORM")
	public String getPlatform() {
		return platform;
	}

	public void setPlatform(String platform) {
		this.platform = platform;
	}

	@Column(name = "URL")
	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "BUSINESS_UNIT_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_COMPETITIVE_ASIN_SEGMENTATION_DETAIL_TO_BUSINESS_UNIT"))

	public BusinessUnitEntity getBusineesUnit() {
		return busineesUnit;
	}

	public void setBusineesUnit(BusinessUnitEntity busineesUnit) {
		this.busineesUnit = busineesUnit;
	}

	@Column(name = "COST")
	public Float getCost() {
		return cost;
	}

	public void setCost(Float cost) {
		this.cost = cost;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_ACTIVE")
	public Boolean getActive() {
		return active;
	}

	public void setActive(Boolean active) {
		this.active = active;
	}

	@Type(type = "yes_no")
	@Column(name = "IS_DELETED")
	public Boolean getDeleted() {
		return deleted;
	}

	public void setDeleted(Boolean deleted) {
		this.deleted = deleted;
	}

	@Column(name = "CREATEDON")
	public Timestamp getCreatedOn() {
		return createdOn;
	}

	public void setCreatedOn(Timestamp createdOn) {
		this.createdOn = createdOn;
	}

	@Column(name = "REDSHIFT_CREATEDON")
	public Timestamp getRedshiftCreatedOn() {
		return redshiftCreatedOn;
	}

	public void setRedshiftCreatedOn(Timestamp redshiftCreatedOn) {
		this.redshiftCreatedOn = redshiftCreatedOn;
	}

}
