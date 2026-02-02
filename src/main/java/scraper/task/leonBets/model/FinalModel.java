package scraper.task.leonBets.model;

import java.util.List;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinalModel {
    private String sport;
    private String league;
    private List<Match> matches;

    @Override
    public String toString() {
        String matchesStr = matches == null ? "" :
                matches.stream()
                        .map(match -> match.toString("    "))
                        .collect(Collectors.joining("\n"));
        return "%s, %s\n%s".formatted(sport, league, matchesStr);
    }

    @Getter
    @Setter
    public static class Match {
        private String matchName;
        private String dateTime;
        private String matchId;
        private List<Market> markets;

        public String toString(String indent) {
            String marketsStr = markets == null ? "" :
                    markets.stream()
                            .map(market -> market.toString(indent + "    "))
                            .collect(Collectors.joining("\n"));
            return "%s%s, %s, %s\n%s".formatted(indent, matchName, dateTime, matchId, marketsStr);
        }

        @Getter
        @Setter
        public static class Market {
            private String marketName;
            private List<Outcome> outcomes;

            public String toString(String indent) {
                String outcomesStr = outcomes == null ? "" :
                        outcomes.stream()
                                .map(outcome -> outcome.toString(indent + "    "))
                                .collect(Collectors.joining("\n"));
                return "%s%s\n%s".formatted(indent, marketName, outcomesStr);
            }

            @Getter
            @Setter
            public static class Outcome {
                private String name;
                private String odds;
                private String id;

                public String toString(String indent) {
                    return "%s%s, %s, %s".formatted(indent, name, odds, id);
                }
            }

        }
    }

}
