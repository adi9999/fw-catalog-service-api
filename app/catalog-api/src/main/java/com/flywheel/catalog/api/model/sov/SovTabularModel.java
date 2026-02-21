package com.flywheel.catalog.api.model.sov;

/**
 * @author akhawar
 */
public final class SovTabularModel {
    private final String searchTerm;
    private final String date;
    private final Long sfr;
    private final Double weight;

    public SovTabularModel(final String searchTerm, final String date, final Long sfr, final Double weight) {
        this.searchTerm = searchTerm;
        this.date = date;
        this.sfr = sfr;
        this.weight = weight;
    }

    public static SovTabularModel create(final SovDataModel model) {
        return new SovTabularModel(model.getKeyword(), model.getDate(), model.getSfr(), model.getWeight());
    }

    public String getSearchTerm() {
        return searchTerm;
    }

    public String getDate() {
        return date;
    }

    public Long getSfr() {
        return sfr;
    }

    public Double getWeight() {
        return weight;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((searchTerm == null) ? 0 : searchTerm.hashCode());
        result = prime * result + ((date == null) ? 0 : date.hashCode());
        result = prime * result + ((sfr == null) ? 0 : sfr.hashCode());
        result = prime * result + ((weight == null) ? 0 : weight.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }

        if (!SovTabularModel.class.isAssignableFrom(obj.getClass())) {
            return false;
        }

        final SovTabularModel other = (SovTabularModel) obj;

        return searchTerm != null && searchTerm.equals(other.searchTerm) && date != null && date.equals(other.date) &&
                sfr != null && sfr.equals(other.sfr) && weight != null && weight.equals(other.weight);
    }
}
