package com.flywheel.catalog.api.model.sov;

/**
 * @author akhawar
 */
public class SovGroupingModel {
    private String date;
    private Integer hour;
    private String keyword;
    private String placement;

    public SovGroupingModel() {

    }

    public SovGroupingModel(String date, Integer hour, String keyword, String placement) {
        this.date = date;
        this.hour = hour;
        this.keyword = keyword;
        this.placement = placement;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Integer getHour() {
        return hour;
    }

    public void setHour(Integer hour) {
        this.hour = hour;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getPlacement() {
        return placement;
    }

    public void setPlacement(String placement) {
        this.placement = placement;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((date == null) ? 0 : date.hashCode());
        result = prime * result + ((hour == null) ? 0 : hour.hashCode());
        result = prime * result + ((keyword == null) ? 0 : keyword.hashCode());
        result = prime * result + ((placement == null) ? 0 : placement.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }

        if (!SovGroupingModel.class.isAssignableFrom(obj.getClass())) {
            return false;
        }

        final SovGroupingModel other = (SovGroupingModel) obj;

        //null for weighted SOV - Weighted SOV to rolled up on placement alone
        if(keyword != null) {

            if (hour == null) {
                return date != null && date.equals(other.date) && keyword.equals(other.keyword)
                        && placement != null && placement.equals(other.placement);
            } else {
                return date != null && date.equals(other.date) && keyword.equals(other.keyword) &&
                        placement != null && placement.equals(other.placement) && hour.equals(other.hour);
            }

        }
        //keyword is going to be null for Weighted SOV so excluding that here
        else return date != null && date.equals(other.date) && placement != null && placement.equals(other.placement);
    }
}
