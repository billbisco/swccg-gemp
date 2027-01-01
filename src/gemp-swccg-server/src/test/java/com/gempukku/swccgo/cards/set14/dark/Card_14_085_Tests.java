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

public class Card_14_085_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vaca", "14_85");
                    put("camp", "1_292");
                    put("lana", "12_150");
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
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
    public void RaynoVacaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("vaca").getBlueprint();

        assertEquals("Rayno Vaca", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Force used to move the character from its site to the other of the two adjacent Tatooine sites. */
    private int MoveCost(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl from, PhysicalCardImpl to) {
        var vaca = scn.GetDSCard("vaca");
        var camp = scn.GetDSCard("camp");
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vaca);
        scn.MoveCardsToLocation(from, character);
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(character, to);
        scn.PassAllResponses();
        assertAtLocation(to, character);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void RaynoVacaYourCharactersMoveFromHereForFreeUsingLandspeed() {
        var scn = GetScenario();
        var camp = scn.GetDSCard("camp");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        //test1: from his site
        //test2: not to his site from another
        assertEquals(0, MoveCost(scn, stormtrooper, scn.GetDSStartingLocation(), camp)); //test1
        var other = GetScenario();
        assertEquals(1, MoveCost(other, other.GetDSCard("stormtrooper"), other.GetDSCard("camp"), other.GetDSStartingLocation())); //test2
    }

    @Test
    public void RaynoVacaMayBePlacedInUsedPileToTakeLanaDobreedIntoHandDuringYourControlPhase() {
        var scn = GetScenario();
        var vaca = scn.GetDSCard("vaca");
        var lana = scn.GetDSCard("lana");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vaca);
        scn.MoveCardsToBottomOfDSReserveDeck(lana, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(vaca, "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.DS, lana));
        assertFalse(Selectable(scn, VirtualTableScenario.DS, vader));
        scn.DSChooseCard(lana);
        scn.PassAllResponses();
        assertInHand(lana);
        assertInZone(Zone.TOP_OF_USED_PILE, vaca);
    }

    @Test
    public void RaynoVacaCannotTakeLanaDobreedInAnotherPhase() {
        var scn = GetScenario();
        var vaca = scn.GetDSCard("vaca");
        var lana = scn.GetDSCard("lana");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vaca);
        scn.MoveCardsToBottomOfDSReserveDeck(lana);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(vaca));
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }
}
