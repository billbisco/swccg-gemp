package com.gempukku.swccgo.cards.set7.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_097_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_97");
                    put("xwing", "1_146");
                    put("ywing", "1_147");
                    put("awing", "9_62");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("kessel", "1_126");
                    put("xwing2", "1_146");
                    put("ywing2", "1_147");
                    put("xwing3", "1_146");
                    put("xwing4", "1_146");
                    put("gold1", "1_141");
                }},
                new HashMap<>() {{
                    put("isd", "1_302");
                    put("tie", "1_304");
                }},
                60, 60,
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
    public void OrganizedAttackStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Organized Attack", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void OrganizedAttackUsedMakesXwingsAndYwingsPresentPowerPlusOneAndImmuneToAttritionForRemainderOfTurn() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var awing = scn.GetLSCard("awing");
        var isd = scn.GetDSCard("isd");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, xwing, ywing, awing, isd);
        scn.MoveCardsToLSHand(card);
        int xpower = scn.GetPower(xwing);
        int ypower = scn.GetPower(ywing);
        int apower = scn.GetPower(awing);
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCardPlayAvailable(card, "Add power"));
        scn.LSInitiateBattle(kessel);
        scn.LSPlayCard(card, "Add power");
        scn.PassAllResponses();
        assertEquals(xpower + 1, scn.GetPower(xwing));
        assertEquals(ypower + 1, scn.GetPower(ywing));
        assertEquals(apower, scn.GetPower(awing));
        assertTrue(scn.IsImmuneToAttrition(xwing));
        assertTrue(scn.IsImmuneToAttrition(ywing));
        assertFalse(scn.IsImmuneToAttrition(awing));
        assertInZone(Zone.USED_PILE, card);
    }

    @Test
    public void OrganizedAttackUsedNotPlayableWithoutAnXwingOrYwingInTheBattle() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var awing = scn.GetLSCard("awing");
        var tie = scn.GetDSCard("tie");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, awing, tie);
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(kessel);
        assertFalse(scn.LSCardPlayAvailable(card, "Add power"));
    }

    @Test
    public void OrganizedAttackLostTakesUpToThreeNonUniqueXwingsAndYwingsIntoHandForOneForce() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var xwing3 = scn.GetLSCard("xwing3");
        var xwing4 = scn.GetLSCard("xwing4");
        var ywing = scn.GetLSCard("ywing");
        var gold1 = scn.GetLSCard("gold1");
        var awing = scn.GetLSCard("awing");
        var lsf1 = scn.GetLSFiller(1);

        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.MoveCardsToTopOfLSReserveDeck(xwing, xwing2, xwing3, xwing4, ywing, gold1, awing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(xwing, xwing2, xwing3, xwing4, ywing, gold1, awing);
        scn.MoveCardsToTopOfLSReserveDeck(lsf1);
        scn.LSPlayCard(card, "Take cards");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(6, scn.LSGetSelectableCount()); //four X-wings and two Y-winscn.gameState(), not Gold 1 (unique) or the A-wing
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        scn.LSChooseCard(xwing2);
        scn.PassAllResponses();
        scn.LSChooseCard(ywing);
        scn.PassAllResponses();
        assertInHand(ywing);
        assertEquals(3, scn.GetLSHandCount());
        assertInZone(Zone.LOST_PILE, card);
        assertEquals(2, scn.GetLSLostPileCount());
    }
}
