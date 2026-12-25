package com.gempukku.swccgo.cards.set7.dark;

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

/** Tauntaun Skull */
public class Card_7_264_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "7_264");
                    put("vader", "1_168");
                    put("droid", "1_163");
                    put("stop", "3_135");
                    put("yaggle", "3_142");
                    put("blaster", "1_317");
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
    public void TauntaunSkullStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tauntaun Skull", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side has Vader (destiny 1), 5D6-RA-7 and a blaster in its Lost Pile and Tauntaun Skull in hand. */
    private VirtualTableScenario GetReady() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"), scn.GetDSCard("droid"), scn.GetDSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void TauntaunSkullAddsDestinyOfCharacterPlacedOutOfPlayToTotalPowerInBattle() {
        var scn = GetReady();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("trooper"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("card"), "out of play");
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("vader"));
        assertEquals(1 + 1, scn.GetDSTotalPower());
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("card")));
    }

    @Test
    public void TauntaunSkullTakesOneStopMotionOrYaggleGakkleIntoHand() {
        var scn = GetReady();
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("stop"), scn.GetDSCard("yaggle"));
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card"), "out of play"));
        scn.DSPlayCard(scn.GetDSCard("card"), "into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("yaggle"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("yaggle"));
        assertTrue(scn.GetDSReserveDeck().contains(scn.GetDSCard("stop")));
    }
}
