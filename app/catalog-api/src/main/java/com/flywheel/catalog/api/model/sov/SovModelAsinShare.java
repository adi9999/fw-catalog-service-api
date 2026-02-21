package com.flywheel.catalog.api.model.sov;

import com.flywheel.catalog.api.model.sov.SovQueryPlacementModel;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author akhawar
 */
public class SovModelAsinShare {

    private String timeZone;
    private List<String> dateTime;
    private List<Boolean> sfrAvailability;
    private List<AsinSovQueryPlacementModel> sovData;

    public SovModelAsinShare() {
        this.dateTime = new ArrayList<>();
        this.sovData = new ArrayList<>();
    }

    public String getTimeZone() {
        return timeZone;
    }

    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }

    public List<String> getDateTime() {
        return dateTime;
    }

    public void setDateTime(List<String> dateTime) {
        this.dateTime = dateTime;
    }

    public List<Boolean> getSfrAvailability() {
        return sfrAvailability;
    }

    public void setSfrAvailability(List<Boolean> sfrAvailability) {
        this.sfrAvailability = sfrAvailability;
    }

    public List<AsinSovQueryPlacementModel> getSovData() {
        return sovData;
    }

    public void setSovData(List<AsinSovQueryPlacementModel> sovData) {
        this.sovData = sovData;
    }

    public void removeDuplicateNodes() {
        this.sovData = this.sovData.stream().distinct().collect(Collectors.toList());
    }

    public void sortByOrderOfQueriesAndPlacements(List<String> searchQueries, List<String> placements) {
        Comparator<AsinSovQueryPlacementModel> bySearchQuery =  Comparator.comparing(x -> searchQueries.indexOf(x.getSearchQuery()));
        Comparator<AsinSovQueryPlacementModel> byPlacement = Comparator.comparing(x -> placements.indexOf(x.getPlacement()));
        this.sovData.sort(bySearchQuery.thenComparing(byPlacement));
    }
}
