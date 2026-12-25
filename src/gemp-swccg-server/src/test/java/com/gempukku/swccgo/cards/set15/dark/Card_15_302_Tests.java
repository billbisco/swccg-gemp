package com.gempukku.swccgo.cards.set15.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_15_302_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("cube", "15_302");
                    put("watto", "11_66");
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
    public void WattosChanceCubeAndYouSwindledMeStatsAndKeywordsAreCorrect() {
        /**
         * Title: Watto's Chance Cube & You Swindled Me!
         * Side: Dark
         * Type: Interrupt
         * Subtype: Used Or Lost
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Episode I, Reflections Gold
         * Set: Reflections Gold
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("cube").getBlueprint();

        assertEquals("Watto's Chance Cube & You Swindled Me!", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.REFLECTIONS_GOLD, card.getExpansionSet());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
            add(Icon.REFLECTIONS_GOLD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Battle() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("watto"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("cube"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    private float TotalBattleDestiny(VirtualTableScenario scn) {
        return scn.gameState().getBattleState().getTotalBattleDestiny(scn.game(), VirtualTableScenario.DS);
    }

    @Test
    public void WattosChanceCubeAndYouSwindledMeUsedWithOddDestinyMakesYourTotalBattleDestinyZero() {
        var scn = Battle();
        scn.PrepareDSDestiny(4);
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(scn.GetDSCard("cube"), "Draw destiny");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("cube"));
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(0, TotalBattleDestiny(scn), scn.epsilon);
    }

    @Test
    public void WattosChanceCubeAndYouSwindledMeUsedWithEvenDestinyAddsTwoBattleDestiny() {
        var scn = Battle();
        scn.PrepareDSDestiny(2);
        int before = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(scn.GetDSCard("cube"), "Draw destiny");
        scn.PassAllResponses();
        assertEquals(before + 2, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void WattosChanceCubeAndYouSwindledMeUsedWithFailedDestinyDrawMakesYourTotalBattleDestinyZero() {
        var scn = Battle();
        scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        assertEquals(0, scn.GetDSReserveDeckCount());
        scn.DSPlayCard(scn.GetDSCard("cube"), "Draw destiny");
        scn.PassAllResponses();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.PrepareDSDestiny(4);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(0, TotalBattleDestiny(scn), scn.epsilon);
    }

    /** Dark Side plays the Lost half; Light Side makes the choice. */
    private VirtualTableScenario Swindle(String choice) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("cube"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("cube"), "opponent choose");
        scn.PassAllResponses();
        scn.LSChoose(choice);
        return scn;
    }

    @Test
    public void WattosChanceCubeAndYouSwindledMeLostMayLetBothPlayersRetrieveForce() {
        //test1: opponent 1, you 3 (the Interrupt itself is lost)
        var scn = Swindle("Retrieve 1 Force");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("cube"));
        assertEquals(1, scn.GetLSLostPileCount()); //test1
        assertEquals(2, scn.GetDSLostPileCount());
    }

    @Test
    public void WattosChanceCubeAndYouSwindledMeLostMayLetBothPlayersActivateForce() {
        //test1: opponent up to 2; test2: you up to 4
        var scn = Swindle("Activate up to 2 Force");
        int light = scn.GetLSForcePileCount(), dark = scn.GetDSForcePileCount();
        assertEquals(2, scn.LSGetChoiceMax());
        scn.LSDecided(2);
        scn.PassAllResponses();
        assertEquals(light + 2, scn.GetLSForcePileCount()); //test1
        assertEquals(4, scn.DSGetChoiceMax());
        scn.DSDecided(4);
        scn.PassAllResponses();
        assertEquals(dark + 4, scn.GetDSForcePileCount()); //test2
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("cube"));
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }
}
