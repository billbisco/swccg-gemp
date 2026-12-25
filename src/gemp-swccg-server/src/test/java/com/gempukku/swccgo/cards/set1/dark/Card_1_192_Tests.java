package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** R1-G4 (Arone-Geefour) */
public class Card_1_192_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "1_192"); // R1-G4 (Arone-Geefour)
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("shuttle", "9_156"); // Emperor's Personal Shuttle
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void R1G4StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("R1-G4 (Arone-Geefour)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void R1G4AddsPowerHyperspeedAndImmunityToCapitalStarshipHeIsAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("destroyer"));
        assertEquals(8, scn.GetPower(scn.GetDSCard("destroyer")));
        int hyperspeed = scn.GetHyperspeed(scn.GetDSCard("destroyer"));
        scn.BoardAsPassenger(scn.GetDSCard("destroyer"), scn.GetDSCard("card"));
        assertEquals(8 + 1, scn.GetPower(scn.GetDSCard("destroyer")));
        assertEquals(hyperspeed + 1, scn.GetHyperspeed(scn.GetDSCard("destroyer")));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("destroyer")), scn.epsilon);
    }
    @Test
    public void R1G4MayNotDeployAboardStarfighter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("shuttle"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("destroyer"), scn.GetLSStartingLocation()));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("shuttle")));
    }
}
