package com.flywheel.catalog.api.model.sov;

import java.util.List;

/**
 *
 * @author oharoon
 *
 */

public class ReverseSovKeywordGroupingModel
{
    private String keyword;

    private Long avgSearchFrequencyRank;

    private List<ReverseSovPlacementGroupingModel> placements;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getAvgSearchFrequencyRank() {
        return avgSearchFrequencyRank;
    }

    public void setAvgSearchFrequencyRank(Long avgSearchFrequencyRank) {
        this.avgSearchFrequencyRank = avgSearchFrequencyRank;
    }

    public List<ReverseSovPlacementGroupingModel> getPlacements() {
        return placements;
    }

    public void setPlacements(List<ReverseSovPlacementGroupingModel> placements) {
        this.placements = placements;
    }
}
