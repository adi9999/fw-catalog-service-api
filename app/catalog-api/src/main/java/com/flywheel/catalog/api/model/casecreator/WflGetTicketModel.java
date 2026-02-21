package com.flywheel.catalog.api.model.casecreator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WflGetTicketModel {
    List<DiscussionModel> discussions;

    public List<DiscussionModel> getDiscussions() {
        return discussions;
    }

    public void setDiscussions(List<DiscussionModel> discussions) {
        this.discussions = discussions;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DiscussionModel {
        String id;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }
    }
}
