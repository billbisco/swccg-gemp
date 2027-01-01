package com.gempukku.swccgo.senatebattle;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.senatebattle.Motion;
import com.gempukku.swccgo.logic.senatebattle.Politician;
import com.gempukku.swccgo.logic.senatebattle.Position;
import com.gempukku.swccgo.logic.senatebattle.SenateBattleTable;
import com.gempukku.swccgo.logic.senatebattle.Senator;
import com.gempukku.swccgo.logic.senatebattle.Tactic;
import org.junit.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** The leaders, the decks, the cards they are made of, the motions, the lines, and the odds. */
public class SenateBattleLeadersTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    @Test
    public void everyDeckIsMadeOfCardsThatDoSomething() {
        assertEquals(10, SenateBattleLeaders.get().all().size());
        for (SenateBattleLeaders.Entry leader : SenateBattleLeaders.get().all()) {
            String id = leader.getId();
            assertEquals(id, 26, leader.getCards().size());
            assertEquals(id, leader.getSide(), leader.getPolitician().getSide());
            assertFalse(id + " is at the Senate from the start", leader.getCards().contains(leader.getPolitician().getBlueprintId()));
            assertFalse(id, leader.getWorld().isEmpty() || leader.getBlurb().isEmpty());
            int politicians = 0;
            for (String card : new HashSet<>(leader.getCards())) {
                int copies = Collections.frequency(leader.getCards(), card);
                Politician politician = Politician.forBlueprint(card);
                assertTrue(id + " " + card, politician != null || Tactic.forBlueprint(card) != null);
                assertTrue(id + " has " + copies + " of " + card, copies <= (politician != null ? 2 : 3));
                assertEquals(id + " " + card, leader.getSide(), LIBRARY.getSwccgoCardBlueprint(card).getSide());
                if (politician != null)
                    politicians++;
            }
            assertTrue(id + " has " + politicians + " politicians", politicians >= 9 && politicians <= 11);
            assertEquals(id + ": the leader and the cards", 27, leader.deck("deck").getCards().size());
        }
        assertEquals(5, SenateBattleLeaders.get().opponentsOf(SenateBattleLeaders.get().byId("amidala")).size());
    }

    @Test
    public void theNumbersAreThePrintedOnes() {
        for (Politician politician : Politician.values()) {
            SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint(politician.getBlueprintId());
            assertEquals(politician.name(), politician.getSide(), card.getSide());
            assertEquals(politician.name(), !politician.isGuard(), card.getUniqueness() == Uniqueness.UNIQUE);
            assertEquals(politician + " deploy", card.getDeployCost(), politician.getDeploy(), 0.01);
            assertEquals(politician + " ability", card.getAbility(), politician.getAbility(), 0.01);
            assertEquals(politician + " forfeit", card.getForfeit(), politician.getForfeit(), 0.01);
            // these two have no politics on their cards
            if (politician != Politician.LEIA && politician != Politician.RUNE_HAAKO && !politician.isPrintedOnly())
                assertEquals(politician + " politics", card.getPolitics(), politician.getPolitics(), 0.01);
        }
        for (Tactic tactic : Tactic.values()) {
            for (Side side : Side.values()) {
                String id = side == Side.LIGHT ? tactic.getLight() : tactic.getDark();
                if (id == null)
                    continue;
                assertEquals(tactic.name(), side, LIBRARY.getSwccgoCardBlueprint(id).getSide());
                assertNotNull(tactic.name(), LIBRARY.getSwccgoCardBlueprint(id).getDestiny());
            }
        }
    }

    @Test
    public void everyMotionIsComplete() throws Exception {
        assertTrue(SenateBattleMotions.get().all().size() >= 30);
        JSONArray data;
        try (InputStream in = getClass().getResourceAsStream("/senatebattle/motions.json")) {
            data = JSON.parseObject(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getJSONArray("motions");
        }
        for (int i = 0; i < data.size(); i++) {
            JSONObject motion = data.getJSONObject(i);
            String id = motion.getString("id");
            Motion read = SenateBattleMotions.get().byId(id);
            SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint(motion.getString("blueprintId"));
            assertNotNull(id + " has no card", card);
            // a site may go by the second half of its title, and Sabé has her accent
            String title = Normalizer.normalize(motion.getString("title"), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
            assertTrue(id + " is not " + card.getTitle(), card.getTitle().equals(title) || card.getTitle().endsWith(": " + title));
            assertTrue(id, motion.getString("resolution").startsWith("That "));
            assertEquals(id, motion.getString("pro"), read.getPro().getId());
            Set<Agenda> forIt = read.getAgendas(Position.FOR), against = read.getAgendas(Position.AGAINST);
            assertEquals(id, 2, forIt.size());
            assertEquals(id, 2, against.size());
            assertTrue(id + " has an agenda on both sides", Collections.disjoint(forIt, against));
            JSONArray banter = motion.getJSONArray("banter");
            assertTrue(id + " banter", banter.size() >= 4);
            for (int pair = 0; pair < banter.size(); pair++) {
                assertEquals(id + ": a line and its reply", 2, banter.getJSONArray(pair).size());
                for (int half = 0; half < 2; half++)
                    assertFalse(id + " banter " + pair, banter.getJSONArray(pair).getString(half).isBlank());
            }
            for (String position : List.of("for", "against"))
                said(id + " closing " + position, motion.getJSONObject("closing").getJSONArray(position), 2);
            said(id + " torn", motion.getJSONArray("torn"), 2);
            for (String news : List.of("carried", "defeated"))
                assertFalse(id + " " + news, motion.getString(news) == null || motion.getString(news).isBlank());
        }
    }

    @Test
    public void everybodyHasSomethingToSay() {
        JSONObject lines = SenateBattleDialogue.load();
        for (Politician politician : Politician.values())
            for (Map.Entry<String, Integer> event : Map.of("deploy", 2, "battle", 3, "whipped", 1, "cross", 2, "lobbied", 1, "forfeit", 2, "win", 2, "lose", 2).entrySet())
                said(politician + " " + event.getKey(), lines.getJSONObject("speakers").getJSONObject(politician.name()).getJSONArray(event.getKey()), event.getValue());
        for (SenateBattleLeaders.Entry leader : SenateBattleLeaders.get().all())
            for (String event : List.of("start", "ahead", "behind", "win", "lose"))
                said(leader.getId() + " " + event, lines.getJSONObject("leaders").getJSONObject(leader.getId()).getJSONArray(event), 1);
        for (String event : List.of("opening", "rollCall", "tie", "attrition", "last", "extra"))
            said("chair " + event, lines.getJSONObject("chair").getJSONArray(event), 1);
        assertFalse(SenateBattleDialogue.ticker().isEmpty());
    }

    private static void said(String what, JSONArray lines, int least) {
        assertNotNull(what + " is missing", lines);
        assertTrue(what + " has " + lines.size() + " lines", lines.size() >= least);
        for (int i = 0; i < lines.size(); i++)
            assertFalse(what, lines.getString(i) == null || lines.getString(i).isBlank());
    }

    @Test
    public void halfOfEachDeckAreSenators() {
        for (SenateBattleLeaders.Entry leader : SenateBattleLeaders.get().all()) {
            int senators = 0;
            for (String card : leader.getCards()) {
                Politician politician = Politician.forBlueprint(card);
                assertTrue(leader.getId() + " has its own leader again", politician != leader.getPolitician());
                senators += politician != null ? 1 : 0;
            }
            assertEquals(leader.getId(), 13, senators);
            assertEquals(leader.getId(), 26, leader.getCards().size());
        }
    }

    @Test
    public void nothingIsRepeatedWhileThereIsSomethingNew() {
        JSONObject lines = JSON.parseObject("{\"speakers\":{\"YARUA\":{\"battle\":[\"a\",\"b\",\"c\"]}},\"leaders\":{},\"chair\":{\"tie\":[\"d\",\"e\"]}}");
        SenateBattleDialogue dialogue = new SenateBattleDialogue(SenateBattleMotions.get(), lines);
        SenateBattleTable table = null;
        Senator yarua = new Senator(null, Politician.YARUA, false);
        Random random = new Random(1);
        Set<String> said = new HashSet<>();
        for (int i = 0; i < 3; i++)
            assertTrue(said.add(dialogue.speaker(table, "battle", yarua, random)));
        assertTrue("then it starts again", said.contains(dialogue.speaker(table, "battle", yarua, random)));
        assertTrue(said.add(dialogue.chair(table, "tie", random)));
        assertTrue(said.add(dialogue.chair(table, "tie", random)));
        assertNull("no line is silence", dialogue.speaker(table, "win", yarua, random));
    }

    @Test
    public void aReplyBelongsToItsLine() {
        SenateBattleMotions motions = SenateBattleMotions.parse("{\"motions\":[{\"id\":\"A\",\"blueprintId\":\"6_139\",\"title\":\"Rancor\",\"issue\":\"HEALTH\",\"resolution\":\"That it is so.\","
                + "\"for\":[\"PEACE\"],\"against\":[\"TRADE\"],\"twist\":\"NONE\",\"banter\":[[\"line 0\",\"reply 0\"],[\"line 1\",\"reply 1\"]]}]}");
        SenateBattleDialogue dialogue = new SenateBattleDialogue(motions, new JSONObject());
        Motion motion = motions.byId("A");
        assertEquals(2, dialogue.banters(motion));
        for (int pair = 0; pair < 2; pair++) {
            assertEquals("line " + pair, dialogue.banter(motion, pair, Position.FOR, Politician.AMIDALA));
            assertEquals("reply " + pair, dialogue.banter(motion, pair, Position.AGAINST, Politician.LOTT_DOD));
        }
        assertEquals("a Wookiee is translated", "Hrrn. (line 0)", dialogue.banter(motion, 0, Position.FOR, Politician.YARUA));
    }

    @Test
    public void paysAreInOrder() {
        for (SenateBattleLeaders.Entry yours : SenateBattleLeaders.get().all())
            for (SenateBattleLeaders.Entry theirs : SenateBattleLeaders.get().opponentsOf(yours))
                for (int target : new int[]{SenateBattleTable.QUICK_GAME, SenateBattleTable.FULL_GAME}) {
                    double pays = SenateBattleLeaders.get().pays(target, yours, theirs);
                    assertTrue(yours.getId() + " against " + theirs.getId() + " pays " + pays, pays > 0.4 && pays < 2.6);
                }
    }
}
