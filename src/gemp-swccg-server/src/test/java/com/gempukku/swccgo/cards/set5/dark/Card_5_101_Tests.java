package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_101_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("sheckil", "5_101");
                    put("shield", "5_145");
                    put("trooper", "1_194");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private static final String TAKE = "Take card into hand from Reserve Deck";

    @Test
    public void LieutenantSheckilStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sheckil").getBlueprint();
        
        assertEquals("Lieutenant Sheckil", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.IMPERIAL);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SheckilSearchFindsHumanShieldButNotOtherCards() {
        var scn = GetScenario();
        scn.StartGame();
        var sheckil = scn.GetDSCard("sheckil");
        var shield = scn.GetDSCard("shield");
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sheckil);
        scn.EnsureDSForcePile(2);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(shield, trooper);
        assertTrue(scn.DSCardActionAvailable(sheckil, TAKE));
        scn.DSUseCardAction(sheckil, TAKE);
        scn.PassAllResponses();
        // Only Human Shield may be chosen; the rest of the Reserve Deck is shown but not selectable.
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(shield);
        scn.PassAllResponses();
        assertInHand(shield);
        assertTrue(trooper.getZone() == Zone.RESERVE_DECK || trooper.getZone() == Zone.TOP_OF_RESERVE_DECK);
    }

    @Test
    public void LieutenantSheckilTakesAHumanShieldIntoHandForOneForceOncePerControlPhase() {
        var scn = GetScenario();
        //test1: uses 1 Force and takes Human Shield
        //test2: not a second time that phase

        var sheckil = scn.GetDSCard("sheckil");
        var shield = scn.GetDSCard("shield");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sheckil);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(sheckil);
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(shield);
        scn.PassAllResponses();
        assertInHand(shield); //test1
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1

        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(sheckil)); //test2
    }

    @Test
    public void LieutenantSheckilSearchNeedsYourControlPhaseAndOneForce() {
        var scn = GetScenario();
        //test1: not without Force
        //test2: not in your deploy phase
        //test3: not in opponent's control phase

        var sheckil = scn.GetDSCard("sheckil");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sheckil);
        scn.DSPass();
        scn.DSExpectDecision("You have not activated Force");
        scn.DSChooseYes();
        scn.PassActivateActions();
        assertEquals(0, scn.GetDSForcePileCount());
        assertFalse(scn.DSCardActionAvailable(sheckil)); //test1

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(sheckil)); //test3

        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(sheckil));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(sheckil)); //test2
    }

    /** Luke attacks Sheckil with the given battle destiny; returns whether Dark Side must still satisfy attrition after paying battle damage. */
    private boolean AttritionMustBePaid(VirtualTableScenario scn, boolean escorting, int destiny) {
        var sheckil = scn.GetDSCard("sheckil");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, sheckil, scn.GetLSCard("luke"), scn.GetLSCard("rebel"));
        if (escorting)
            scn.CaptureCardWith(sheckil, scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(destiny);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(true);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        return scn.AwaitingDSAttritionPayment() && !scn.DSDecisionAvailable("(if desired)");
    }

    @Test
    public void LieutenantSheckilIsImmuneToAttritionLessThanFourOnlyWhileEscortingACaptive() {
        //test1: escorting, attrition of 3 does nothing
        //test2: escorting, attrition of 4 counts
        //test3: without a captive, attrition of 3 counts
        assertFalse(AttritionMustBePaid(GetScenario(), true, 3)); //test1
        assertTrue(AttritionMustBePaid(GetScenario(), true, 4)); //test2
        assertTrue(AttritionMustBePaid(GetScenario(), false, 3)); //test3
    }

    @Test
    public void LieutenantSheckilMakesHisCaptiveForfeitPlusTwo() {
        var scn = GetScenario();
        //test1: the captive he escorts is forfeit +2
        //test2: a captive escorted by someone else is not

        var sheckil = scn.GetDSCard("sheckil");
        var trooper = scn.GetDSCard("trooper");
        var rebel = scn.GetLSCard("rebel");
        var other = scn.GetLSFiller(1);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, sheckil, trooper, rebel, other);
        scn.CaptureCardWith(sheckil, rebel);
        scn.CaptureCardWith(trooper, other);

        assertEquals(4, scn.GetForfeit(rebel)); //test1
        assertEquals(2, scn.GetForfeit(other)); //test2
    }
}
