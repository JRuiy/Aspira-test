package scraper.task.leonBets;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import scraper.task.leonBets.model.AllMarketsDto;
import scraper.task.leonBets.model.FinalModel;
import scraper.task.leonBets.model.LeagueDto;
import scraper.task.leonBets.model.MatchDto;
import scraper.task.util.HttpClient;

public class LeonBetParser {
    private static final int THREAD_NUMBER = 3;
    private static final String HOSTNAME = "138.229.107.132";
    private static final int PORT = 3128;
    private static final String SPORTS_URL = "https://leonbets.com/api-2/betline/sports?ctag=en-US&flags=urlv2";
    private static final String MATCHES_URL = "https://leonbets.com/api-2/betline/events/all?ctag=en-US&league_id=%s&hideClosed=true&flags=reg,urlv2,orn2,mm2,rrc,nodup";
    private static final String MARKETS_URL = "https://leonbets.com/api-2/betline/event/all?ctag=en-US&eventId=%s&flags=reg,urlv2,orn2,mm2,rrc,nodup,smgv2,outv2,wd3";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss 'UTC'")
            .withZone(ZoneOffset.UTC);
    private final ExecutorService executor = Executors.newFixedThreadPool(THREAD_NUMBER);
    private final HttpClient client = new HttpClient(HOSTNAME, PORT);

    private final List<String> sports = List.of("Football", "Tennis", "Ice Hockey", "Basketball");

    public static void main(String[] args) {
        if (THREAD_NUMBER > 3) {
            throw new RuntimeException("Too many threads. Max numbers of thread is 3.");
        }
        LeonBetParser parser = new LeonBetParser();
        parser.run();
    }

    private void run() {
        List<Future<FinalModel>> futures = new ArrayList<>();
        List<LeagueDto> allLeagues = client.getMany(SPORTS_URL, LeagueDto.class);
        for (LeagueDto league : allLeagues) {
            if (!sports.contains(league.getSportName())) continue;

            List<LeagueDto.Region> regions = league.getRegions();
            for (LeagueDto.Region region : regions) {
                List<LeagueDto.Region.League> leagues = region.getLeagues();
                for (LeagueDto.Region.League regionLeague : leagues) {
                    if (!regionLeague.isTop()) continue;
                    Future<FinalModel> task = executor.submit(() -> {
                        FinalModel finalModel = new FinalModel();
                        finalModel.setSport(league.getSportName());
                        finalModel.setLeague("%s - %s".formatted(region.getRegionName(), regionLeague.getLeagueName()));

                        finalModel.setMatches(getMatches(regionLeague));
                        return finalModel;
                    });
                    futures.add(task);
                }
            }
        }

        for (Future<FinalModel> future : futures) {
            try {
                FinalModel finalModel = future.get();
                System.out.println(finalModel);
            } catch (InterruptedException | ExecutionException e) {
                throw new RuntimeException("Error during execution task", e);
            }
        }

        executor.shutdown();

    }

    private List<FinalModel.Match> getMatches(LeagueDto.Region.League regionLeague) {
        MatchDto matches = client.getOne(MATCHES_URL.formatted(regionLeague.getId()), MatchDto.class);
        return  matches.getEvents().stream()
                .limit(2)
                .map(event -> {
                    FinalModel.Match newEvent = new FinalModel.Match();
                    newEvent.setMatchId(event.getId());
                    newEvent.setDateTime(convertTimestamp(event.getTimestamp()));
                    newEvent.setMatchName(event.getEventName());

                    newEvent.setMarkets(getMarkers(event));
                    return newEvent;
                })
                .toList();
    }

    private List<FinalModel.Match.Market> getMarkers(MatchDto.Event event) {
        AllMarketsDto allMarketsDto = client.getOne(MARKETS_URL.formatted(event.getId()), AllMarketsDto.class);
        return allMarketsDto.getMarkets().stream()
                .map(market -> {
                    FinalModel.Match.Market newMarket = new FinalModel.Match.Market();
                    newMarket.setMarketName(market.getMarketName());
                    newMarket.setOutcomes(market.getRunners().stream().map(r -> {
                        FinalModel.Match.Market.Outcome outcome = new FinalModel.Match.Market.Outcome();
                        outcome.setId(r.getId());
                        outcome.setName(r.getName());
                        outcome.setOdds(r.getPrice());
                        return outcome;
                    }).toList());
                    return newMarket;
                }).toList();
    }



    private String convertTimestamp(Long timestamp) {
        return FORMATTER.format(Instant.ofEpochMilli(timestamp));
    }
}
