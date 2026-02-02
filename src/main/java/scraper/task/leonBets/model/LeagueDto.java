package scraper.task.leonBets.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import javax.swing.plaf.synth.Region;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
public class LeagueDto {
    @JsonProperty("name")
    private String sportName;
    private List<Region> regions;

    @Getter
    @Setter
    public static class Region {
        @JsonProperty("name")
        private String regionName;
        private List<League> leagues;


        @Getter
        @Setter
        public static class League {
            @JsonProperty("id")
            private String id;
            @JsonProperty("name")
            private String leagueName;
            @JsonProperty("top")
            private boolean isTop;
            @JsonProperty("url")
            private String url;
        }
    }

}
