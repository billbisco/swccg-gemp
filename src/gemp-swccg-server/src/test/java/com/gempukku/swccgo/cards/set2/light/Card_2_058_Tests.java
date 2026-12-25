package com.gempukku.swccgo.cards.set2.light;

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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Wookiee Roar */
public class Card_2_058_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_58"); // Wookiee Roar
                    put("chewie", "2_3"); // Chewbacca
                    put("rebel", "1_28"); // Rebel Trooper
                    put("kessel", "1_126"); // Kessel
                    put("corvette", "1_140"); // Corellian Corvette
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("mouse", "1_188"); // MSE-6 'Mouse' Droid
                    put("r1", "1_192"); // R1-G4 (Arone-Geefour)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WookieeRoarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Wookiee Roar", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Chewie is in a battle at the Dark Side starting location; returns whether two battle destiny may be added. */
    private VirtualTableScenario GetToChewieInBattle(boolean defending, boolean alone) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetDSCard("trooper"));
        if (!alone)
            scn.MoveCardsToLocation(site, scn.GetLSCard("rebel"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        if (defending) {
            scn.SkipToPhase(Phase.BATTLE);
            scn.EnsureDSForcePile(2);
            scn.DSInitiateBattle(site);
        scn.PassAllResponses();
            scn.DSPass();
        }
        else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.EnsureLSForcePile(2);
            scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        }
        return scn;
    }

    @Test
    public void WookieeRoarAddsTwoBattleDestinyIfChewieIsDefendingBattleAlone() {
        var scn = GetToChewieInBattle(true, true);
        scn.LSPlayCard(scn.GetLSCard("card"), "Add two");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void WookieeRoarMayNotAddBattleDestinyIfChewieInitiatedBattleOrIsNotAlone() {
        var scn = GetToChewieInBattle(false, true);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Add two"));
        scn = GetToChewieInBattle(true, false);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Add two"));
    }

    @Test

    public void WookieeRoarUsesThreeForceToTakeChewieIntoHandFromReserveDeck() {

        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("rebel"), scn.GetLSCard("chewie"));
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "Take Chewie");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("chewie"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("chewie"));
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void WookieeRoarScaresOffOneMouseDroid() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mouse"), scn.GetDSCard("r1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"), "Scare off");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("r1")));
        scn.LSChooseCard(scn.GetDSCard("mouse"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("mouse"), scn.GetLSCard("card"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("r1"));
    }
}
