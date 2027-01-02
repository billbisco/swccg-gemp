package com.gempukku.swccgo.hall;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gempukku.swccgo.ai.SwccgAiController;
import com.gempukku.swccgo.ai.asteroid.AsteroidAi;
import com.gempukku.swccgo.ai.lightsaber.LightsaberAi;
import com.gempukku.swccgo.ai.odds.OddsAi;
import com.gempukku.swccgo.ai.podrace.PodraceAi;
import com.gempukku.swccgo.ai.senatebattle.SenateBattleAi;
import com.gempukku.swccgo.asteroid.AsteroidShips;
import com.gempukku.swccgo.asteroid.AsteroidView;
import com.gempukku.swccgo.common.GameEndReason;
import com.gempukku.swccgo.db.vo.CollectionType;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.GameRecorder;
import com.gempukku.swccgo.game.Player;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.game.SwccgGameMediator;
import com.gempukku.swccgo.game.state.GameState;
import com.gempukku.swccgo.lightsaber.Duelists;
import com.gempukku.swccgo.lightsaber.LightsaberTableView;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.odds.OddsView;
import com.gempukku.swccgo.podrace.PodraceRacers;
import com.gempukku.swccgo.podrace.PodraceTableView;
import com.gempukku.swccgo.senatebattle.SenateBattleLeaders;
import com.gempukku.swccgo.senatebattle.SenateBattleView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * What the minigames' pages are given at each kind of question, out of real games, for tools/minigames-phone-check.py:
 * of each kind the fullest view that came up, and a won, a lost and an abandoned game. Runs only when asked to:
 * <pre>mvn test -pl gemp-swccg-server -am -Dsurefire.failIfNoSpecifiedTests=false -Dtest=MinigameViewsDump -Dminigame.views=/tmp/views</pre>
 * It writes one file for each game; they belong in tools/minigame-views.
 */
@EnabledIfSystemProperty(named = "minigame.views", matches = ".+")
public class MinigameViewsDump {
    /** As long as a name may be, in wide letters. */
    private static final String YOU = "Wampa_Wrangler20", THEM = "MMMWWWMMMWWWMMM1";
    private static final int LAST_EVENTS = 8;
    private final Random _random = new Random(1892);
    private final Map<String, JSONObject> _kept = new TreeMap<>();

    /** A table: with its own server, so that nothing is left over from the game before. */
    private interface Start {
        String game(HallServer hall, Player you, Player them) throws HallException;
    }

    @Test
    public void podrace() throws Exception {
        List<PodraceRacers.Racer> all = List.copyOf(PodraceRacers.get().all());
        for (int i = 0; i < 60; i++) {
            String one = all.get(i % all.size()).getId(), two = all.get((i + 1 + i / all.size() % (all.size() - 1)) % all.size()).getId();
            boolean quick = i % 2 == 0, forFun = i % 3 > 0;
            play(i % 4 == 3 ? (hall, you, them) -> hall.createPodraceForTwo(you, one, them, two, !quick, true)
                    : (hall, you, them) -> hall.createPodrace(you, one, two, !quick, forFun, true), i, PodraceAi::new, game -> PodraceTableView.build(game, YOU));
        }
        write("podrace");
    }

    @Test
    public void lightsaber() throws Exception {
        int i = 0;
        for (int round = 0; round < 4; round++)
            for (Duelists.Entry one : Duelists.get().all())
                for (Duelists.Entry two : Duelists.get().opponentsOf(one)) {
                    int n = i++;
                    play(n % 4 == 3 ? (hall, you, them) -> hall.createLightsaberCombatForTwo(you, one.getId(), them, two.getId(), n % 2 == 0, true)
                            : (hall, you, them) -> hall.createLightsaberCombat(you, one.getId(), two.getId(), n % 2 == 0, n % 3 > 0, true), n, LightsaberAi::new, game -> LightsaberTableView.build(game, YOU));
                }
        write("lightsaber");
    }

    @Test
    public void senate() throws Exception {
        int i = 0;
        for (int round = 0; round < 4; round++)
            for (SenateBattleLeaders.Entry one : SenateBattleLeaders.get().all())
                for (SenateBattleLeaders.Entry two : SenateBattleLeaders.get().opponentsOf(one)) {
                    int n = i++;
                    play(n % 4 == 3 ? (hall, you, them) -> hall.createSenateBattleForTwo(you, one.getId(), them, two.getId(), n % 2 == 0, true)
                            : (hall, you, them) -> hall.createSenateBattle(you, one.getId(), two.getId(), n % 2 == 0, n % 3 > 0, true, n % 5 == 0), n, SenateBattleAi::new, game -> SenateBattleView.build(game, YOU));
                }
        write("senatebattle");
    }

    @Test
    public void asteroids() throws Exception {
        int i = 0;
        for (int round = 0; round < 3; round++)
            for (AsteroidShips.Entry one : AsteroidShips.get().all())
                for (AsteroidShips.Entry two : AsteroidShips.get().opponentsOf(one)) {
                    int n = i++;
                    play(n % 4 == 3 ? (hall, you, them) -> hall.createAsteroidDogfightForTwo(you, one.getId(), them, two.getId(), true)
                            : (hall, you, them) -> hall.createAsteroidDogfight(you, one.getId(), two.getId(), n % 3 > 0, true, n % 5 == 0), n, AsteroidAi::new,
                            game -> AsteroidView.build(game, YOU, VirtualTableScenario._cardLibrary));
                }
        write("asteroids");
    }

    @Test
    public void odds() throws Exception {
        for (int i = 0; i < 80; i++) {
            int n = i;
            play(n % 4 == 3 ? (hall, you, them) -> hall.createOddsGameForTwo(you, n % 8 == 3 ? "light" : "dark", them, true)
                    : (hall, you, them) -> hall.createOddsGame(you, n % 2 == 0 ? "light" : "dark", n % 3 > 0, true, n % 5 == 0), n, OddsAi::new, game -> OddsView.build(game, YOU));
        }
        write("odds");
    }

    private void play(Start start, int n, java.util.function.Supplier<SwccgAiController> mind, Function<SwccgGameMediator, Map<String, Object>> view) throws Exception {
        PlayNowTestServer server = new PlayNowTestServer();
        Player you = server.member(51, YOU), them = server.member(52, THEM);
        CardCollection purse = mock(CardCollection.class);
        when(purse.getCurrency()).thenReturn(123456);
        when(server.collections.getPlayerCollection(you, CollectionType.MY_CARDS.getCode())).thenReturn(purse);
        when(server.gameRecorder.recordGame(any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        when(server.gameRecorder.recordGame(any(), any(), any(), any(), any())).thenReturn(mock(GameRecorder.GameRecordingInProgress.class));
        SwccgGameMediator game = server.swccgoServer.getGameById(start.game(server.hallServer, you, them));
        SwccgAiController yours = wayward(mind.get(), n), theirs = mind.get();
        for (int i = 0; i < 3000 && !game.isFinished(); i++) {
            keep(view.apply(game), null);
            game.answerWithAi(them, theirs, decision -> true);
            keep(view.apply(game), null);
            boolean[] once = {true};
            game.answerWithAi(you, yours, decision -> once[0] && !(once[0] = false));
            if (n % 10 == 9 && i == 25 && !game.isFinished()) {
                game.getSwccgGame().playerLost(you.getName(), GameEndReason.LOSS__CONCEDED);
                keep(view.apply(game), "left");
                return;
            }
        }
        Map<String, Object> end = view.apply(game);
        keep(end, (YOU.equals(end.get("winner")) ? "won" : "lost") + (end.get("stakes") != null ? " for credits" : ""));
    }

    /** Plays well, but now and then does anything at all, to get to the questions a good player never meets. */
    private SwccgAiController wayward(SwccgAiController ai, int n) {
        return new SwccgAiController() {
            @Override
            public void setGame(SwccgGame game) {
                ai.setGame(game);
            }

            @Override
            public String decide(String playerId, AwaitingDecision decision, GameState gameState) {
                if (decision.getDecisionType() == AwaitingDecisionType.INTEGER)
                    return "25";
                String[] results = decision.getDecisionParameters().get("results");
                return n % 3 == 0 && results != null && _random.nextInt(3) == 0 ? String.valueOf(_random.nextInt(results.length)) : ai.decide(playerId, decision, gameState);
            }
        };
    }

    /** Keeps the fullest view of each kind of question. */
    private void keep(Map<String, Object> seen, String end) {
        JSONObject view = JSON.parseObject(JSON.toJSONString(seen, SerializerFeature.DisableCircularReferenceDetect, SerializerFeature.WriteMapNullValue));
        JSONObject decision = view.getJSONObject("decision");
        if (decision == null && end == null)
            return;
        JSONArray events = view.getJSONArray("events");
        while (events.size() > LAST_EVENTS)
            events.remove(0);
        TreeSet<String> kinds = new TreeSet<>();
        if (decision != null && decision.getJSONArray("options") != null)
            for (Object option : decision.getJSONArray("options")) {
                kinds.add(((JSONObject) option).getString("kind"));
                // a Space Slug attacks, or is attacked, in the battle phase only
                if (String.valueOf(((JSONObject) option).getString("action")).toLowerCase().endsWith("slug"))
                    kinds.add("slug");
            }
        String ask = end != null ? "end " + end : decision.getString("ask") != null ? decision.getString("ask") : decision.getString("text").replaceAll("[0-9]+", "#").replaceAll("^.* is played on you", "Played on you");
        String key = ask + " " + kinds;
        JSONObject before = _kept.get(key);
        if (before == null || weight(view) > weight(before))
            _kept.put(key, view);
    }

    /** How much there is to show: the choices and the hand count, not the long lists of events. */
    private static int weight(JSONObject view) {
        return view.toJSONString().length() - String.valueOf(view.get("events")).length() + 4 * String.valueOf(view.get("decision")).length();
    }

    /** Where a question comes with many mixes of choices: the fullest, whatever adds another kind of choice, and the barest. */
    private void thinOut() {
        Map<String, List<String>> asked = new TreeMap<>();
        for (String key : _kept.keySet())
            asked.computeIfAbsent(key.substring(0, key.lastIndexOf(" [")), ask -> new ArrayList<>()).add(key);
        for (List<String> keys : asked.values()) {
            if (keys.size() <= 4)
                continue;
            keys.sort(Comparator.comparingInt((String key) -> -weight(_kept.get(key))));
            String barest = Collections.min(keys, Comparator.comparingInt(key -> _kept.get(key).getJSONObject("decision").getJSONArray("options").size()));
            TreeSet<String> kinds = new TreeSet<>();
            for (String key : keys)
                if (!kinds.addAll(List.of(key.substring(key.lastIndexOf(" [") + 2, key.length() - 1).split(", "))) && !key.equals(barest))
                    _kept.remove(key);
        }
    }

    private void write(String game) throws Exception {
        thinOut();
        Path out = Path.of(System.getProperty("minigame.views"));
        Files.createDirectories(out);
        Files.writeString(out.resolve(game + ".json"), JSON.toJSONString(_kept, SerializerFeature.DisableCircularReferenceDetect, SerializerFeature.WriteMapNullValue, SerializerFeature.MapSortField) + "\n");
    }
}
