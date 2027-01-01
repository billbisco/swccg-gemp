package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Coruscant: Imperial Square */
public class Card_7_278o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "7_278o");
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("officer", "1_166"); // Yularen
                    put("city", "7_277"); // Imperial City
                    put("dstrooper", "1_166"); // Yularen
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void ImperialSquarePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Coruscant: Imperial Square", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
        }});
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetForceUsedToDeploy(String character, boolean moffHere, boolean here) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        if (moffHere)
            scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToDSHand(scn.GetDSCard(character));
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(character), here ? scn.GetDSCard("card") : scn.GetDSStartingLocation());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void ImperialSquarePrintedEmperorDeploysFreeHere() {
        assertEquals(0, GetForceUsedToDeploy("emperor", false, true));
    }

    @Test
    public void ImperialSquarePrintedImperialsDeployForOneLessAtSitesIfYourMoffHere() {
        assertEquals(2, GetForceUsedToDeploy("officer", false, false));
        assertEquals(2 - 1, GetForceUsedToDeploy("officer", true, false));
    }

    @Test
    public void ImperialSquarePrintedAddsOneToLightSideForceDrain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("card"));
        scn.PassForceDrainStartResponses();
        assertEquals(2 + 1, scn.GetForceDrainTotal());
    }

    private VirtualTableScenario GetEmperorDeploying(boolean controlled) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("city"));
        if (controlled)
            scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("emperor"));
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("emperor"));
        return scn;
    }

    @Test
    public void ImperialSquarePrintedEmperorMayNotDeployToCoruscantIfLightSideControls() {
        var scn = GetEmperorDeploying(false);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("card"), scn.GetDSCard("city")));
        scn = GetEmperorDeploying(true);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("card")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("city")));
    }
}
