package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Blizzard 2 */
public class Card_601_213_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "601_213"); // Blizzard 2
                    put("trample", "3_138"); // Trample
                    put("barrage", "3_140"); // Walker Barrage
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void Blizzard2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Blizzard 2", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(8, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.LEGACY_BLOCK_2);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.VEHICLE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
        assertEquals(1, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
    }

    @Test
    public void Blizzard2TakesTrampleOrWalkerBarrageIntoHandDuringYourControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("trample"), scn.GetDSCard("barrage"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("barrage"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("barrage"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Take card into hand"));
    }

    @Test
    public void Blizzard2PermanentPilotProvidesAbilityOfTwoAndIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), scn.epsilon);
    }
}
