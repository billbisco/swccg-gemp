package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_8_096_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("drazin", "8_96");
                    put("delivery", "5_123");
                    put("tower", "5_172");
                    put("vader", "1_168");
                    put("djas", "1_171");
                    put("trooper", "1_194");
                    put("ds1", "1_173");
                    put("ds2", "1_174");
                }},
                20,
                20,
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
    public void CorporalDrazinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("drazin").getBlueprint();

        assertEquals("Corporal Drazin", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.STORMTROOPER);
            add(Keyword.GUARD);
        }});
    }

    @Test
    public void CorporalDrazinTakesSpecialDeliveryIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var drazin = scn.GetDSCard("drazin");
        var delivery = scn.GetDSCard("delivery");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        //test1: only Special Delivery may be taken; test2: taken; test3: once
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, drazin);
        scn.MoveCardsToTopOfDSReserveDeck(delivery, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(delivery, vader);
        scn.DSUseCardAction(drazin);
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(delivery);
        scn.PassAllResponses();
        assertInHand(delivery); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(drazin)); //test3
    }

    private boolean AlterMayTargetSpecialDelivery(boolean drazinOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tower"));
        scn.AttachCardsTo(scn.GetDSCard("tower"), scn.GetDSCard("delivery"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        if (drazinOnTable) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("drazin"));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        return scn.LSCardPlayAvailable(scn.GetLSCard("alter"));
    }

    @Test
    public void CorporalDrazinMakesSpecialDeliveryImmuneToAlter() {
        //test1: without Drazin; test2: with Drazin
        assertTrue(AlterMayTargetSpecialDelivery(false)); //test1
        assertFalse(AlterMayTargetSpecialDelivery(true)); //test2
    }

    private VirtualTableScenario SpecialDeliveryCompletedBy(String trooperName) {
        var scn = GetScenario();
        var tower = scn.GetDSCard("tower");
        scn.StartGame();
        scn.MoveLocationToTable(tower);
        scn.AttachCardsTo(tower, scn.GetDSCard("delivery"));
        scn.MoveCardsToLocation(tower, scn.GetDSCard("drazin"), scn.GetDSCard("trooper"));
        scn.CaptureCardWith(scn.GetDSCard(trooperName), scn.GetLSCard("rebel"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"), scn.GetDSCard("djas"), scn.GetDSCard("ds1"), scn.GetDSCard("ds2"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSChooseAction("Deliver captive to prison");
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("delivery"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void CorporalDrazinTakesTwoAdditionalCardsWhenCompletingSpecialDelivery() {
        //test1: one card and up to two more; test2: all three taken; test3: Special Delivery is lost
        var scn = SpecialDeliveryCompletedBy("drazin");
        var delivery = scn.GetDSCard("delivery");
        var vader = scn.GetDSCard("vader");
        var djas = scn.GetDSCard("djas");
        var ds1 = scn.GetDSCard("ds1");
        var ds2 = scn.GetDSCard("ds2");
        assertEquals(1, scn.DSGetChoiceMin()); //test1
        scn.DSChooseCard(vader);
        scn.PassAllResponsesUntil("Choose card");
        assertEquals(0, scn.DSGetChoiceMin()); //test1
        scn.DSChooseCard(djas);
        scn.PassAllResponsesUntil("Choose card");
        assertEquals(0, scn.DSGetChoiceMin()); //test1
        scn.DSChooseCard(ds1);
        scn.PassAllResponses();
        assertFalse(scn.DSDecisionAvailable("Choose card to take into hand")); //test1
        assertInHand(vader, djas, ds1); //test2
        assertInZone(Zone.LOST_PILE, delivery, ds2); //test3
    }

    @Test
    public void CorporalDrazinDoesNotAddCardsWhenAnotherTrooperCompletesSpecialDelivery() {
        var scn = SpecialDeliveryCompletedBy("trooper");
        var delivery = scn.GetDSCard("delivery");
        var vader = scn.GetDSCard("vader");
        var djas = scn.GetDSCard("djas");
        var ds1 = scn.GetDSCard("ds1");
        var ds2 = scn.GetDSCard("ds2");
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertInHand(vader);
        assertInZone(Zone.LOST_PILE, delivery, djas, ds1, ds2);
    }
}
