package scraper.task.leonBets.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AllMarketsDto {
    List<Market> markets;

    @Getter
    @Setter
    public static class Market {
        @JsonProperty("name")
        private String marketName;
        private List<Runner> runners;


        @Getter
        @Setter
        public static class Runner {
            private String id;
            private String name;
            @JsonProperty("priceStr")
            private String price;
        }
    }
}
