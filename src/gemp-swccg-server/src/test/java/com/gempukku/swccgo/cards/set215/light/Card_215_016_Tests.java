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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** Let The Wookiee Win */
public class Card_215_016_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "215_16"); // Let The Wookiee Win
                    put("kashyyyk", "2_64"); // Kashyyyk
                    put("e1", "11_17"); // Don't Do That Again
                    put("e2", "11_18"); // Great Shot, Kid!
                    put("e3", "11_20"); // Keeping The Empire Out Forever
                    put("e4", "11_21"); // The Camp
                    put("wookiee", "7_50"); // Wookiee
                    put("rebel", "1_28"); // Rebel Trooper
                    put("alterable", "1_62"); // Revolution
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("rifle", "1_312"); // Blaster Rifle
                }},
                20, 20,
                StartingSetup.LSStartingLocation("1_135"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LetTheWookieeWinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Let The Wookiee Win", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_15);
            add(Icon.A_NEW_HOPE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Starts the game; the player makes each starting choice in the given order and both decline everything else. */
    private void StartGameChoosing(VirtualTableScenario scn, String player, PhysicalCardImpl... choices) {
        scn.StartGame();
        for (var card : choices) {
            while (!(scn.GetDecidingPlayer().equals(player) && scn.HasCardChoiceAvailable(player, card)))
                scn.PlayerPass(scn.GetDecidingPlayer());
            scn.ChooseCardBPFromSelection(player, card);
        }
        while (!scn.GetCurrentDecision().getText().contains("Activate"))
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test

    public void LetTheWookieeWinStartingDeploysKashyyykLocationAndThreeEffectsAndIsPlacedInReserveDeck() {

        var scn = GetScenario();
        StartGameChoosing(scn, scn.LS, scn.GetLSCard("card"), scn.GetLSCard("e1"), scn.GetLSCard("e2"), scn.GetLSCard("e3"));
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("kashyyyk"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("e1"), scn.GetLSCard("e2"), scn.GetLSCard("e3"));
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("e4").getZone());
        //The opening hand is drawn from the Reserve Deck afterward
        assertTrue(List.of(Zone.RESERVE_DECK, Zone.HAND).contains(scn.GetLSCard("card").getZone()));
    }

    /** A Stormtrooper fires a blaster rifle at the target (ability 1) with destiny 2 + 1. */
    private VirtualTableScenario FireAt(String target) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        StartGameChoosing(scn, scn.LS);
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard(target));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        return scn;
    }

    @Test
    public void LetTheWookieeWinUsedSubtractsTwoFromJustDrawnDestinyTargetingYourWookiee() {
        //test1: 2 - 2 + 1 does not exceed 1; test2: 2 + 1 hits without the Interrupt
        var scn = FireAt("wookiee");
        PassUntilActionAvailable(scn, scn.LS, scn.GetLSCard("card"));
        scn.LSPlayUsedInterrupt(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("wookiee").isHit()); //test1
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
        scn = FireAt("wookiee");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("wookiee").isHit()); //test2
    }

    /** Passes optional responses until the player may use the given card. */
    private void PassUntilActionAvailable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        while (!(scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
