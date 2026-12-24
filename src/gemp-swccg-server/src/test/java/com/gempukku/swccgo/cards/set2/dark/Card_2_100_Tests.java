package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** R3-T6 (Arthree-Teesix) */
public class Card_2_100_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                }},
                new HashMap<>() {{
                    put("card", "2_100"); // R3-T6 (Arthree-Teesix)
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("core", "1_283"); // Death Star: Central Core
                    put("deathstar", "2_143"); // Death Star
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void R3T6ArthreeTeesixStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("R3-T6 (Arthree-Teesix)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void R3T6ArthreeTeesixAddsPowerHyperspeedAndImmunityToYourCapitalStarship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("destroyer"));
        int hyperspeed = scn.GetHyperspeed(scn.GetDSCard("destroyer"));
        scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("card"));
        assertEquals(8 + 1, scn.GetPower(scn.GetDSCard("destroyer")));
        assertEquals(hyperspeed + 2, scn.GetHyperspeed(scn.GetDSCard("destroyer")));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("destroyer")), scn.epsilon);
    }
    @Test
    public void R3T6ArthreeTeesixMakesDeathStarHyperspeedTwoWhileAtCentralCore() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathstar"));
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        assertEquals(1, scn.GetHyperspeed(scn.GetDSCard("deathstar")));
        scn.MoveCardsToLocation(scn.GetDSCard("core"), scn.GetDSCard("card"));
        assertEquals(2, scn.GetHyperspeed(scn.GetDSCard("deathstar")));
    }
}
