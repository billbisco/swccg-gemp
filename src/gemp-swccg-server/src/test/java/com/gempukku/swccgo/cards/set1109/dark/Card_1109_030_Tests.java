package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1109_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("crossfire", "1109_30");
                    put("atst", "8_171");
                    put("presence", "1_227");
                    put("expand", "1_215");
                    put("onCharacter", "2_131");
                    put("table", "8_123");
                    put("trooper", "1_194");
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
    public void CrossfireStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("crossfire").getBlueprint();
        assertEquals("Crossfire", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CrossfireMakesAtStsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        var crossfire = scn.GetDSCard("crossfire");
        var atst = scn.GetDSCard("atst");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(crossfire);
        scn.MoveCardsToLocation(site, atst);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), atst), scn.epsilon);
    }

    private VirtualTableScenario OnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("crossfire"));
        return scn;
    }

    @Test
    public void CrossfireTakesEffectThatDeploysOnLocationForOneLostForceOncePerGame() {
        var scn = OnTable();
        var crossfire = scn.GetDSCard("crossfire");
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("expand"), scn.GetDSCard("onCharacter"), scn.GetDSCard("table"), scn.GetDSCard("presence"), scn.GetDSCard("trooper"));
        scn.DSUseCardAction(crossfire, "Take Effect");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("trooper"));
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("presence"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("presence"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(crossfire));
    }

    @Test
    public void CrossfireMayBePlacedOutOfPlayToAddOneBattleDestiny() {
        var scn = OnTable();
        var crossfire = scn.GetDSCard("crossfire");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(crossfire, "battle destiny"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.DSUseCardAction(crossfire, "battle destiny");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, crossfire);
        assertEquals(2, scn.GetDSBattleDestinyCount());
    }
}
