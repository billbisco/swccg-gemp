package com.gempukku.swccgo.cards.set210.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Insignificant Rebellion (V) */
public class Card_210_047_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "210_47"); // Insignificant Rebellion
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("trooper", "1_194"); // Stormtrooper
                    put("charge", "1_274"); // Trooper Charge
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void InsignificantRebellionVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Insignificant Rebellion", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void InsignificantRebellionVDeploysOnlyWithRalltiirOperationsOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("card")));
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "7_300");
        scn.gameState().addCardToZone(objective, Zone.SIDE_OF_TABLE, scn.DS, true, false, false);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
    }

    @Test
    public void InsignificantRebellionVExchangesCardInHandForCardOfSameTypeInLostPileWhenBattleDestinyDrawn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tarkin"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("trooper"), scn.GetDSCard("charge"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(3);
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Exchange a card in hand");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("trooper"));
    }

    @Test
    public void InsignificantRebellionVPlacesOwnResolvedLostInterruptOutOfPlay() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().isPlacedOutOfPlayWhenPlayedAsSubtype(scn.gameState(), scn.GetDSCard("charge"), CardSubtype.LOST));
        assertFalse(scn.game().getModifiersQuerying().isPlacedOutOfPlayWhenPlayedAsSubtype(scn.gameState(), scn.GetDSCard("charge"), CardSubtype.USED));
    }
}
