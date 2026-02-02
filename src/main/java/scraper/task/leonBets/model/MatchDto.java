package scraper.task.leonBets.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MatchDto {
    private List<Event> events;

    @Getter
    @Setter
    public static class Event {
        private String id;
        @JsonProperty("name")
        private String eventName;
        @JsonProperty("kickoff")
        private Long timestamp;

    }
}
