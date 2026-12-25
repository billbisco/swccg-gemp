package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Fanfare (V) */
public class Card_601_035_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("order", "4_30"); // Order To Engage
                    put("scramble", "4_37"); // Scramble
                    put("staging", "9_40"); // Staging Areas
                    put("wilderness", "8_57"); // Lost In The Wilderness
                    put("kessel", "1_126"); // Kessel
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "601_35"); // Fanfare
                    put("cane", "6_142"); // Cane Adiss
                    put("vader", "1_168"); // Darth Vader
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FanfareVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Fanfare", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.REFLECTIONS_III);
            add(Icon.LEGACY_BLOCK_D);
            add(Icon.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void FanfareVCancelsOrderToEngageAndScrambleOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSSideOfTable(scn.GetLSCard("order"), scn.GetLSCard("scramble"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        for (int i = 0; i < 10 && (scn.GetLSCard("order").getZone() == Zone.SIDE_OF_TABLE || scn.GetLSCard("scramble").getZone() == Zone.SIDE_OF_TABLE); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(2, scn.GetLSLostPileCount());
    }

    @Test
    public void FanfareVTakesImmediateEffectIntoHandOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.SkipToDSTurn();
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("cane"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take Immediate Effect into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("cane"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("cane"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void FanfareVSuspendsStagingAreasWhileOpponentOccupiesNoBattlegroundSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("staging"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("staging").isSuspended());
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.GetLSCard("staging").isSuspended());
    }

    @Test
    public void FanfareVChangesMissingOnLostInTheWilderness() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().hasGameTextModification(scn.gameState(), scn.GetLSCard("wilderness"), ModifyGameTextType.LOST_IN_THE_WILDERNESS__MISSING_TREATED_AS_LANDSPEED_0));
    }
}
