package com.gempukku.swccgo.cards.set200.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Wokling */
public class Card_200_047_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_47");
                    put("throne", "1_138");
                    put("disarmed", "1_48");
                    put("beggar", "1_44");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WoklingVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Wokling", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle("Alter"));
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WoklingVDeploysUnlessMassassiThroneRoomOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("card")));
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void WoklingVMakesPersonalForceGenerationTwo() {
        var scn = GetScenario();
        scn.StartGame();
        float before = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.game().getGameState(), scn.LS);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        assertEquals(before + 1, scn.game().getModifiersQuerying().getTotalForceGeneration(scn.game().getGameState(), scn.LS), scn.epsilon);
    }

    @Test
    public void WoklingVUsesThreeForceToTakeFreeEffectThatDeploysOnAnotherCardIntoHandOncePerGame() {
        //Beggar costs 3 Force
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("disarmed"), scn.GetLSCard("beggar"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("disarmed"), scn.GetLSCard("beggar"), scn.GetLSCard("luke"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("disarmed"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("disarmed"));
        assertEquals(force - 3, scn.GetLSForcePileCount());
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "into hand"));
    }

    @Test
    public void WoklingVPlacedOutOfPlayRetrievesOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "out of play");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("card"));
        assertFalse(scn.GetLSLostPile().contains(scn.GetLSCard("trooper")));
    }
}
