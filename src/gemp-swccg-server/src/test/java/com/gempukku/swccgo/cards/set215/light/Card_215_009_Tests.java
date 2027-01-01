package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Death Star: Trash Compactor */
public class Card_215_009_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "215_9"); // Death Star: Trash Compactor
                    put("rebel", "1_28"); // Rebel Trooper
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("thinner", "1_278"); // We're All Gonna Be A Lot Thinner!
                    put("core", "1_283"); // Death Star: Central Core
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DeathStarTrashCompactorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Death Star: Trash Compactor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_15);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
    }

    @Test
    public void DeathStarTrashCompactorLightSideMovesHereForFreeFromAnyDeathStarSiteDuringYourMovePhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("core"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Move from other Death Star site");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetDSCard("core"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("card"), scn.GetLSCard("rebel"));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    /** Dark Side plays We're All Gonna Be A Lot Thinner! with a Rebel Trooper in the Trash Compactor. */
    private VirtualTableScenario Crush(boolean controlAdjacentSite) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("core"), scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("rebel"));
        if (controlAdjacentSite)
            scn.MoveCardsToLocation(scn.GetDSCard("core"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("thinner"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("thinner"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("thinner"));
        return scn;
    }

    @Test
    public void DeathStarTrashCompactorDarkSideCancelsWereAllGonnaBeALotThinnerUnlessItControlsAdjacentSite() {
        var scn = Crush(false);
        assertAtLocation(scn.GetLSCard("card"), scn.GetLSCard("rebel"));
        scn = Crush(true);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("rebel"));
    }
}
