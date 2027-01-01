package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_090_Tests {
    protected String cardId() {
        return "11_90";
    }

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("cube", cardId());
                    put("watto", "11_66");
                    put("storm", "1_194");
                    put("vader", "1_168");
                }},
                30, 30,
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
    public void WattosChanceCubeStatsAndKeywordsAreCorrect() {
        /**
         * Title: Watto's Chance Cube
         * Side: Dark
         * Type: Interrupt
         * Subtype: Used
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Episode I, Tatooine
         * Set: Tatooine
         * Lore: 'We'll let fate decide, huh?'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("cube").getBlueprint();

        assertEquals("Watto's Chance Cube", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** A battle with Vader, Watto (or a Stormtrooper) and a Rebel Trooper, up to your first weapons segment action. */
    protected VirtualTableScenario Battle(boolean watto) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard(watto ? "watto" : "storm"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("cube"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    private Float BattleDestinyTotal(VirtualTableScenario scn) {
        return scn.gameState().getBattleState().getTotalBattleDestiny(scn.game(), VirtualTableScenario.DS);
    }

    @Test
    public void WattosChanceCubeWithOddDestinyMakesYourTotalBattleDestinyZero() {
        //test1: your battle destiny of 4 adds nothing
        var scn = Battle(true);
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(scn.GetDSCard("cube"), "Draw destiny");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("cube"));
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(0, BattleDestinyTotal(scn), scn.epsilon); //test1
    }

    @Test
    public void WattosChanceCubeWithEvenDestinyAddsTwoBattleDestiny() {
        //test1: one battle destiny for ability, two more
        var scn = Battle(true);
        scn.PrepareDSDestiny(2);
        int before = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(scn.GetDSCard("cube"), "Draw destiny");
        scn.PassAllResponses();
        assertEquals(before + 2, scn.GetDSBattleDestinyCount()); //test1
    }

    @Test
    public void WattosChanceCubeWithFailedDestinyDrawMakesYourTotalBattleDestinyZero() {
        //test1: with no card to draw the action resolves in favor of the opponent
        var scn = Battle(true);
        scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        assertEquals(0, scn.GetDSReserveDeckCount());
        scn.DSPlayCard(scn.GetDSCard("cube"), "Draw destiny");
        scn.PassAllResponses();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.PrepareDSDestiny(4);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(0, BattleDestinyTotal(scn), scn.epsilon); //test1
    }

    @Test
    public void WattosChanceCubeNeedsWattoInBattle() {
        var scn = Battle(false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("cube"), "Draw destiny"));
        scn = Battle(true);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("cube"), "Draw destiny"));
    }
}
