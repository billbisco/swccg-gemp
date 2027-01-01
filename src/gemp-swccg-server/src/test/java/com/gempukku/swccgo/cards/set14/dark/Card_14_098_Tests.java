package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_098_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("courtyard", "12_81");
                }},
                new HashMap<>() {{
                    put("occupation", "14_98");
                    put("droid", "14_71");
                    put("vader", "1_168");
                    put("swamp", "12_171");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void NabooOccupationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("occupation").getBlueprint();

        assertEquals("Naboo Occupation", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    /** The droid is at the first Naboo site and Vader at the second, Naboo Occupation is on table; it is used in Dark Side's draw phase. */
    private void Use(VirtualTableScenario scn) {
        var courtyard = scn.GetLSCard("courtyard");
        var occupation = scn.GetDSCard("occupation");
        var droid = scn.GetDSCard("droid");
        var vader = scn.GetDSCard("vader");
        var swamp = scn.GetDSCard("swamp");
        scn.StartGame();
        scn.MoveLocationToTable(courtyard);
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(courtyard, droid);
        scn.MoveCardsToLocation(swamp, vader);
        scn.MoveCardsToDSSideOfTable(occupation);
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DRAW);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(occupation, "Make opponent generate no Force");
        scn.PassAllResponses();
        assertEquals(3, force - scn.GetDSForcePileCount());
    }

    /** Force the player would generate at the location. */
    private float Generation(VirtualTableScenario scn, String player, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), site, player);
    }

    @Test
    public void NabooOccupationKeepsOpponentFromGeneratingForceAtNabooSiteYouControlWithBattleDroidUntilEndOfNextTurn() {
        var scn = GetScenario();
        var courtyard = scn.GetLSCard("courtyard");
        var droid = scn.GetDSCard("droid");
        var swamp = scn.GetDSCard("swamp");
        //test1: the site with the droid
        //test2: not your own Force, not the site Vader controls without a droid
        //test3: it ends with the next turn
        Use(scn);
        scn.SkipToLSTurn();
        assertEquals(0, Generation(scn, VirtualTableScenario.LS, courtyard), scn.epsilon); //test1
        assertTrue(Generation(scn, VirtualTableScenario.DS, courtyard) > 0); //test2
        assertTrue(Generation(scn, VirtualTableScenario.LS, swamp) > 0);
        scn.SkipToDSTurn();
        assertTrue(Generation(scn, VirtualTableScenario.LS, courtyard) > 0); //test3
    }

    @Test
    public void NabooOccupationNeedsThreeForceAndYourDrawPhase() {
        var scn = GetScenario();
        var courtyard = scn.GetLSCard("courtyard");
        var occupation = scn.GetDSCard("occupation");
        var droid = scn.GetDSCard("droid");
        //test1: not in the move phase
        //test2: 2 Force
        scn.StartGame();
        scn.MoveLocationToTable(courtyard);
        scn.MoveCardsToLocation(courtyard, droid);
        scn.MoveCardsToDSSideOfTable(occupation);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.AwaitingDSMovePhaseActions());
        assertFalse(scn.DSCardActionAvailable(occupation)); //test1
        scn.DrainDSForcePileTo(2);
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.AwaitingDSDrawPhaseActions());
        assertFalse(scn.DSCardActionAvailable(occupation)); //test2
    }

    @Test
    public void NabooOccupationIsLostWhenYouHaveNoBattleDroidsOnNaboo() {
        var scn = GetScenario();
        var courtyard = scn.GetLSCard("courtyard");
        var occupation = scn.GetDSCard("occupation");
        var droid = scn.GetDSCard("droid");
        //test1: it stays while the droid is on Naboo
        //test2: the droid elsewhere does not count
        scn.StartGame();
        scn.MoveLocationToTable(courtyard);
        scn.MoveCardsToLocation(courtyard, droid);
        scn.MoveCardsToDSSideOfTable(occupation);
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.SIDE_OF_TABLE, occupation); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droid);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, occupation); //test2
    }
}
