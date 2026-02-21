package com.flywheel.catalog.api.model.sov;

/**
 * @author aasghar
 */

public class ManufacturerSovGroupingModel {
	
	private String date;
	
	private String keyword;
	
    private String placement;
    
    public ManufacturerSovGroupingModel() {}
    
    public ManufacturerSovGroupingModel(String date, String keyword, String placement) {
    	this.date = date;
    	this.keyword = keyword;
    	this.placement = placement;
    }

	/**
	 * @return the date
	 */
	public String getDate() {
		return date;
	}

	/**
	 * @param date the date to set
	 */
	public void setDate(String date) {
		this.date = date;
	}

	/**
	 * @return the keyword
	 */
	public String getKeyword() {
		return keyword;
	}

	/**
	 * @param keyword the keyword to set
	 */
	public void setKeyword(String keyword) {
		this.keyword = keyword;
	}

	/**
	 * @return the placement
	 */
	public String getPlacement() {
		return placement;
	}

	/**
	 * @param placement the placement to set
	 */
	public void setPlacement(String placement) {
		this.placement = placement;
	}
	
	@Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((date == null) ? 0 : date.hashCode());
        result = prime * result + ((keyword == null) ? 0 : keyword.hashCode());
        result = prime * result + ((placement == null) ? 0 : placement.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }

        if (!ManufacturerSovGroupingModel.class.isAssignableFrom(obj.getClass())) {
            return false;
        }

        final ManufacturerSovGroupingModel other = (ManufacturerSovGroupingModel) obj;
        
        return date != null && date.equals(other.date) && keyword != null && keyword.equals(other.keyword)
                    && placement != null && placement.equals(other.placement);
    }

}
