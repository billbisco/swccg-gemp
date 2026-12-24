package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_11_067_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("binoculars", "11_67");
                    put("maul", "11_54");
                    put("vader", "1_168");
                    put("top", "1_194");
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
    public void MaulsElectrobinocularsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("binoculars").getBlueprint();

        assertEquals("Maul's Electrobinoculars", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void MaulsElectrobinocularsDeploysOnMaulForTwoForce() {
        var scn = GetScenario();
        var binoculars = scn.GetDSCard("binoculars");
        var maul = scn.GetDSCard("maul");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul, vader);
        scn.MoveCardsToDSHand(binoculars);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(binoculars);
        assertFalse(scn.DSHasCardChoiceAvailable(vader));
        scn.DSChooseCard(maul);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(maul, binoculars));
        assertEquals(2, force - scn.GetDSForcePileCount());
    }

    /** The device on Maul is used; the stormtrooper is the second card of the Force Pile. */
    private void Peek(VirtualTableScenario scn) {
        var binoculars = scn.GetDSCard("binoculars");
        var maul = scn.GetDSCard("maul");
        var vader = scn.GetDSCard("vader");
        var top = scn.GetDSCard("top");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul);
        scn.AttachCardsTo(maul, binoculars);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.MoveCardsToTopOfDSForcePile(top, vader);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(binoculars, "Peek at top card of Force Pile");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertEquals(1, force - scn.GetDSForcePileCount());
    }

    @Test
    public void MaulsElectrobinocularsPeeksAtTopCardOfForcePileForOneForceAndMayMoveItToTopOfReserveDeck() {
        var scn = GetScenario();
        var top = scn.GetDSCard("top");

        Peek(scn);
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(top, scn.GetTopOfDSReserveDeck());
    }

    @Test
    public void MaulsElectrobinocularsMayLeaveCardOnForcePile() {
        var scn = GetScenario();
        var top = scn.GetDSCard("top");

        Peek(scn);
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(top, scn.GetTopOfDSForcePile());
    }

    @Test
    public void MaulsElectrobinocularsMayBeUsedDuringOpponentsTurn() {
        var scn = GetScenario();
        var binoculars = scn.GetDSCard("binoculars");
        var maul = scn.GetDSCard("maul");
        var top = scn.GetDSCard("top");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), maul);
        scn.AttachCardsTo(maul, binoculars);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(binoculars, "Peek at top card of Force Pile"));
    }
}
