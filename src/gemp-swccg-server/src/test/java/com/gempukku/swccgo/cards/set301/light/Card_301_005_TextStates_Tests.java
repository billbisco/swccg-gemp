package com.gempukku.swccgo.cards.set301.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** Your Ship? (V): the first published text (301_5o) against today's card (301_5). */
public class Card_301_005_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("ship=" + id, "luke=1_19"), cards("time=4_136", "supply=3_128", "feeling=4_116", "fish=13_60", "sabacc=7_267", "storm=1_194"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ship"));
        return scn;
    }

    @Test
    public void YourShipOriginalText() {
        identity("301_5o", "Printed", "Plays on table. Cancels A Dangerous Time and Imperial Supply. Each player may play only one card with 'sabacc' in title each turn. You may cancel an opponent's card with 'sabacc' in title by losing 1 Force from hand.",
                Icon.DEFENSIVE_SHIELD, Icon.REFLECTIONS_III, Icon.VIRTUAL_DEFENSIVE_SHIELD);
    }

    @Test
    public void YourShipOriginalCancelsADangerousTimeAndImperialSupplyButNotBadFeelingHaveIOrColoClawFish() {
        for (String id : new String[]{"301_5o", "301_5"}) {
            var scn = start(id);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("time"), scn.GetDSCard("supply"), scn.GetDSCard("fish"));
            scn.MoveCardsToLSSideOfTable(scn.GetDSCard("feeling"));
            stepTo(scn, DS, Phase.DEPLOY);
            assertInZone(Zone.LOST_PILE, scn.GetDSCard("time"), scn.GetDSCard("supply"));
            for (String name : List.of("feeling", "fish")) assertEquals(id.endsWith("o"), scn.GetDSCard(name).getZone().isInPlay());
        }
    }

    private VirtualTableScenario sabacc(String id, boolean hand) {
        var scn = start(id);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sabacc"));
        if (hand) scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        stepTo(scn, DS, Phase.CONTROL);
        if (!hand) assertEquals(0, scn.GetLSHandCount());
        scn.DSPlayCard(scn.GetDSCard("sabacc"));
        scn.DSChooseCard(scn.GetDSCard("storm"));
        return scn;
    }

    @Test
    public void YourShipOriginalCancelsSabaccByLosingForceFromHandOnly() {
        //test1: the Force comes from hand; test2: with an empty hand it cannot, today's card can
        var scn = sabacc("301_5o", true);
        passUntil(scn, LS, scn.GetLSCard("ship"), "Cancel");
        int life = scn.GetLSLifeForceRemaining();
        scn.LSUseCardAction(scn.GetLSCard("ship"), "Cancel");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("luke"));
        settle(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"), scn.GetDSCard("sabacc")); //test1
        assertEquals(life, scn.GetLSLifeForceRemaining());
        for (String id : new String[]{"301_5o", "301_5"}) { //test2
            var empty = sabacc(id, false);
            assertEquals(!id.endsWith("o"), offeredUntil(empty, LS, empty.GetLSCard("ship"), "Cancel",
                    () -> empty.GetAwaitingDecision(empty.GetDecidingPlayer()).getText().contains("sabacc card") || empty.GetCurrentPhase() != Phase.CONTROL));
        }
    }

    @Test
    public void YourShipTodayMayCancelYourOwnSabaccCardTheOriginalOnlyOpponents() {
        // Today's image (E1, July 2024): "You may lose 1 Force to cancel a card with 'sabacc' in title", without "opponent's"
        for (String id : new String[]{"301_5o", "301_5"}) {
            var scn = table(cards("ship=" + id, "luke=1_19", "trooper=1_28", "sabacc=7_109"), cards("storm=1_194"));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("ship"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
            scn.MoveCardsToLSHand(scn.GetLSCard("sabacc"), scn.GetLSCard("luke"));
            stepTo(scn, LS, Phase.CONTROL);
            scn.LSPlayCard(scn.GetLSCard("sabacc"));
            scn.LSChooseCard(scn.GetLSCard("trooper"));
            boolean offered = offeredUntil(scn, LS, scn.GetLSCard("ship"), "Cancel",
                    () -> scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("sabacc card") || scn.GetCurrentPhase() != Phase.CONTROL);
            assertEquals(!id.endsWith("o"), offered);
            if (!offered) continue;
            int life = scn.GetLSLifeForceRemaining();
            scn.LSUseCardAction(scn.GetLSCard("ship"), "Cancel");
            settle(scn);
            assertInZone(Zone.LOST_PILE, scn.GetLSCard("sabacc"));
            assertEquals(1, life - scn.GetLSLifeForceRemaining());
        }
    }
}
