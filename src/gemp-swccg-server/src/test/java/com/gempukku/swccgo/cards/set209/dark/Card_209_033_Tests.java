package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Bala-Tik */
public class Card_209_033_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "108_1"); // Han With Heavy Blaster Pistol
                    put("luke", "1_19"); // Luke Skywalker
                    put("mos", "1_133"); // Tatooine: Mos Eisley
                    put("control", "4_48"); // Control
                    put("solo", "204_11"); // Solo
                    put("sense", "1_116"); // The Force Is Strong With This One
                }},
                new HashMap<>() {{
                    put("card", "209_33"); // Bala-Tik
                    put("black3", "1_300"); // Black 3
                    put("tatooine", "1_289"); // Tatooine
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BalaTikStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Bala-Tik", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GANGSTER);
            add(Keyword.INFORMATION_BROKER);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void BalaTikAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("black3"));
        scn.BoardAsPilot(scn.GetDSCard("black3"), scn.GetDSCard("card"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("black3")));
    }

    @Test
    public void BalaTikStopsHanAddingBattleDestiny() {
        for (String dark : new String[]{"card", "trooper"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("luke"), scn.GetDSCard(dark));
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(dark.equals("card") ? 1 : 2, scn.GetLSBattleDestinyCount());
        }
    }

    private boolean MayCancelDrain(String dark, boolean lightSite) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("mos"));
        var site = lightSite ? scn.GetLSCard("mos") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard(dark));
        scn.MoveCardsToLSHand(scn.GetLSCard("control"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.DSPass();
        return scn.LSCardPlayAvailable(scn.GetLSCard("control"));
    }

    @Test
    public void BalaTikStopsOpponentCancelingYourForceDrainAtOpponentsBattleground() {
        assertFalse(MayCancelDrain("card", true));
        assertTrue(MayCancelDrain("card", false));
        assertTrue(MayCancelDrain("trooper", true));
    }
}
