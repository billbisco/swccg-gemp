package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_163_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("plans", "12_163");
                    put("trooper", "1_194");
                    put("visage", "4_122");
                    put("bridge", "12_164");
                    put("eisley", "1_295");
                    put("collision", "11_85");
                    put("sense", "1_267");
                    put("utinni", "2_128");
                    put("used", "1_262");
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
    public void WeMustAccelerateOurPlansStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("plans").getBlueprint();

        assertEquals("We Must Accelerate Our Plans", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WeMustAccelerateOurPlansTakesAnyKindOfEffectIntoHandForThreeForce() {
        var scn = GetScenario();
        var plans = scn.GetDSCard("plans");
        var trooper = scn.GetDSCard("trooper");
        var visage = scn.GetDSCard("visage");
        var utinni = scn.GetDSCard("utinni");
        var used = scn.GetDSCard("used");

        //test1: every kind of Effect but nothing else; test2: costs 3 Force
        scn.StartGame();
        scn.MoveCardsToDSHand(plans);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.MoveCardsToTopOfDSReserveDeck(trooper, visage, utinni, used);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(plans, "Take Effect into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(utinni);
        scn.PassAllResponses();
        assertInHand(utinni);
        assertInZone(Zone.USED_PILE, plans);
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void WeMustAccelerateOurPlansEffectSearchNeedsThreeForce() {
        var scn = GetScenario();
        var plans = scn.GetDSCard("plans");

        scn.StartGame();
        scn.MoveCardsToDSHand(plans);
        scn.DSChooseAction("Activate Force");
        scn.DSDecided(2);
        scn.LSDecided(2);
        scn.PassActivateActions();
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(2, scn.GetDSForcePileCount());
        assertFalse(scn.DSCardPlayAvailable(plans, "Take Effect into hand"));
        assertTrue(scn.DSCardPlayAvailable(plans, "Take Interrupt into hand"));
    }

    @Test
    public void WeMustAccelerateOurPlansDeploysBlockadeFlagshipSiteFromReserveDeck() {
        var scn = GetScenario();
        var plans = scn.GetDSCard("plans");
        var bridge = scn.GetDSCard("bridge");
        var eisley = scn.GetDSCard("eisley");

        scn.StartGame();
        scn.MoveCardsToDSHand(plans);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(eisley, bridge);
        scn.DSPlayCard(plans, "Deploy a Blockade Flagship site");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(bridge);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, bridge);
    }

    @Test
    public void WeMustAccelerateOurPlansTakesInterruptWithPodracerInGameTextIntoHand() {
        var scn = GetScenario();
        var plans = scn.GetDSCard("plans");
        var visage = scn.GetDSCard("visage");
        var collision = scn.GetDSCard("collision");
        var used = scn.GetDSCard("used");

        scn.StartGame();
        scn.MoveCardsToDSHand(plans);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(used, collision, visage);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(plans, "Take Interrupt into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(collision);
        scn.PassAllResponses();
        assertInHand(collision);
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
