package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_105_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chamber", "5_78");
                }},
                new HashMap<>() {{
                    put("rolling", "14_105");
                    put("destroyer", "12_104");
                    put("p59", "12_114");
                    put("battledroid", "12_118");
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
    public void RollingRollingRollingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rolling").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void RollingRollingRollingTakesNonUniqueDestroyerDroidIntoHandFromReserveDeck() {
        var scn = GetScenario();
        //test1: a unique destroyer droid and another droid may not be taken
        //test2: playable in any phase, as a Used Interrupt
        var rolling = scn.GetDSCard("rolling");
        var destroyer = scn.GetDSCard("destroyer");
        var p59 = scn.GetDSCard("p59");
        var battledroid = scn.GetDSCard("battledroid");

        scn.StartGame();
        scn.MoveCardsToDSHand(rolling);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(destroyer, p59, battledroid);
        scn.DSPlayCard(rolling, "Take card into hand");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(destroyer));
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();
        assertInHand(destroyer);
        assertInZone(Zone.USED_PILE, rolling); //test2
    }

    @Test
    public void RollingRollingRollingRelocatesYourDestroyerDroidToAdjacentSiteForFree() {
        var scn = GetScenario();
        //test1: any destroyer droid of yours may be chosen, another battle droid may not
        //test2: it moves to the adjacent site without using Force
        var chamber = scn.GetLSCard("chamber");
        var rolling = scn.GetDSCard("rolling");
        var p59 = scn.GetDSCard("p59");
        var battledroid = scn.GetDSCard("battledroid");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, p59, destroyer, battledroid);
        scn.MoveCardsToDSHand(rolling);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(rolling, "Relocate");
        assertTrue(scn.DSHasCardChoicesAvailable(p59, destroyer)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(battledroid));
        scn.DSChooseCard(p59);
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), p59); //test2
        assertEquals(force, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, rolling);
    }

    @Test
    public void RollingRollingRollingCannotRelocateOutsideYourDeployPhase() {
        var scn = GetScenario();
        //test1: your control phase
        //test2: your deploy phase
        //test3: the opponent's deploy phase
        var chamber = scn.GetLSCard("chamber");
        var rolling = scn.GetDSCard("rolling");
        var p59 = scn.GetDSCard("p59");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, p59);
        scn.MoveCardsToDSHand(rolling);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(rolling, "Relocate")); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(rolling, "Relocate")); //test2
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(rolling, "Relocate")); //test3
    }

    @Test
    public void RollingRollingRollingCannotRelocateWithoutAnAdjacentSite() {
        var scn = GetScenario();
        var rolling = scn.GetDSCard("rolling");
        var p59 = scn.GetDSCard("p59");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), p59);
        scn.MoveCardsToDSHand(rolling);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(rolling, "Relocate"));
    }
}
