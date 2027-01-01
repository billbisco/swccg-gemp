package com.gempukku.swccgo.cards.set1100.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1100_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("engage", "4_30");
                    put("scramble", "4_37");
                    put("staging", "9_40");
                    put("bay", "1_129");
                    put("trooper", "1_28");
                    put("kessel", "1_126");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("shield", "1100_13");
                    put("immediate", "2_127");
                    put("immediate2", "2_128");
                    put("effect", "5_110");
                    put("pilot", "1_165");
                    put("effect2", "5_110");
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
    public void FanfareStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Fanfare", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SHIELDS, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void FanfarePlaysOnTable() {
        var scn = GetScenario();
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        assertInZone(Zone.SIDE_OF_TABLE, shield);
    }

    @Test
    public void FanfareTakesImmediateEffectIntoHandOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("immediate"), scn.GetDSCard("immediate2"), scn.GetDSCard("effect"));
        scn.DSUseCardAction(scn.GetDSCard("shield"), "Take Immediate Effect into hand");
        scn.PassAllResponses();
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("immediate2")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("effect")));
        scn.DSChooseCard(scn.GetDSCard("immediate"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("immediate"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("shield")));
    }

    private VirtualTableScenario OpponentDeploys(String card, boolean shieldOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        if (shieldOnTable)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("pilot"));
        scn.MoveCardsToLSHand(scn.GetLSCard(card));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSPlayCard(scn.GetLSCard(card));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void FanfareCancelsOrderToEngageBeingDeployed() {
        assertInZone(Zone.LOST_PILE, OpponentDeploys("engage", true).GetLSCard("engage"));
    }

    @Test
    public void FanfareCancelsScrambleBeingDeployed() {
        assertInZone(Zone.LOST_PILE, OpponentDeploys("scramble", true).GetLSCard("scramble"));
    }

    @Test
    public void FanfareCancelsOrderToEngageAndScrambleAlreadyOnTableWhenItIsPlayed() {
        var scn = OpponentDeploys("engage", false);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("engage"));
        scn.MoveCardsToDSSideOfTable(scn.GetLSCard("scramble"));
        scn.MoveCardsToDSHand(scn.GetDSCard("effect"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.DSPlayCard(scn.GetDSCard("effect"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("engage"), scn.GetLSCard("scramble"));
    }

    private float OpponentsForceGeneration(boolean stagingAreas, boolean occupiesKessel) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("trooper"));
        if (occupiesKessel)
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("xwing"));
        if (stagingAreas)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("staging"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.LS);
    }

    @Test
    public void FanfareSuspendsStagingAreasUnlessOpponentOccupiesBattlegroundSystem() {
        assertEquals(OpponentsForceGeneration(false, false), OpponentsForceGeneration(true, false), 0.001);
        assertEquals(OpponentsForceGeneration(false, true) + 2, OpponentsForceGeneration(true, true), 0.001);
    }
}
