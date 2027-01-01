package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.effects.CaptureCharacterOnTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tarkin's Bounty */
public class Card_7_243_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("spy", "7_5"); // Bothan Spy
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("captor", "1_194"); // Stormtrooper
                    put("cell", "1_284"); // Death Star: Detention Block Corridor
                    put("tower", "5_172"); // Cloud City: Security Tower
                    put("card", "7_243"); // Tarkin's Bounty
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TarkinsBountyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tarkin's Bounty", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void TarkinsBountyDeploysOnOpponentsSpyOrRebelLeader() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("spy"), scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("leia"), scn.GetLSCard("spy")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("trooper")));
    }

    /** A stormtrooper captures the target with the bounty on it and delivers it to the prison; the Force retrieved. */
    private int Deliver(String target, String prison) {
        var scn = GetScenario();
        scn.StartGame();
        var trooper = scn.GetDSCard("captor");
        var captive = scn.GetLSCard(target);
        scn.MoveLocationToTable(scn.GetDSCard(prison));
        scn.MoveCardsToLocation(scn.GetDSCard(prison), trooper, captive);
        scn.AttachCardsTo(captive, scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(trooper, new CaptureCharacterOnTableEffect(null, captive));
        scn.PassAllResponses();
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(captive.isCaptive());
        for (int i = 1; i <= 14; ++i)
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(i));
        scn.SkipToPhase(Phase.MOVE);
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(trooper, "Deliver captive");
        scn.PassAllResponses();
        assertEquals(prison.equals("tower"), scn.GetDSCard("card").getZone().isInPlay());
        return lost - scn.GetDSLostPileCount();
    }

    /** The Effect itself goes to the Lost Pile afterwards: 3 (spy) or 6 + 4 (Leia), less that card. */
    @Test
    public void TarkinsBountyRetrievesTheForfeitAndFourMoreForLeiaAtDetentionBlockCorridorOnly() {
        assertEquals(3 - 1, Deliver("spy", "cell"));
        assertEquals(6 + 4 - 1, Deliver("leia", "cell"));
        assertEquals(0, Deliver("spy", "tower"));
    }
}
