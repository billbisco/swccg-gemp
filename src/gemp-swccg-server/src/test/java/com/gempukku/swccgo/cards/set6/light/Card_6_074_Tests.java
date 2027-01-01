package com.gempukku.swccgo.cards.set6.light;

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

/** Skull */
public class Card_6_074_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_74");
                    put("luke", "1_19");
                    put("r2", "2_14");
                    put("portal", "6_66");
                    put("door", "2_45");
                    put("blaster", "1_152");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("bubo", "6_138");
                    put("trooper", "1_194");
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
    public void SkullStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Skull", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side has Luke (destiny 1), Artoo and a Blaster in its Lost Pile and Skull in hand. */
    private VirtualTableScenario GetReady() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"), scn.GetLSCard("r2"), scn.GetLSCard("blaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void SkullAddsDestinyOfCharacterPlacedOutOfPlayToTotalPowerInBattle() {
        var scn = GetReady();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("trooper"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.LSPlayCard(scn.GetLSCard("card"), "out of play");
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("luke"));
        assertEquals(1 + 1, scn.GetLSTotalPower());
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("card")));
    }

    @Test
    public void SkullAddsToTotalPowerDuringAttack() {
        var scn = GetReady();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("bubo"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPass();
        scn.LSPass();
        scn.PassResponses("ATTACK_TARGET_SELECTED");
        assertTrue(scn.game().getGameState().isDuringAttack());
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("card"), "out of play");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("luke"));
        assertEquals(1 + 1, scn.game().getModifiersQuerying().getAttackTotal(scn.gameState(), true), scn.epsilon);
    }

    @Test
    public void SkullTakesFallenPortalOrBlastTheDoorKidIntoHand() {
        //outside a battle only the search is offered
        var scn = GetReady();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("portal"), scn.GetLSCard("door"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "out of play"));
        scn.LSPlayCard(scn.GetLSCard("card"), "into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("door"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("door"));
        assertTrue(scn.GetLSReserveDeck().contains(scn.GetLSCard("portal")));
    }
}
