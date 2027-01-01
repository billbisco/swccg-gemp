package com.gempukku.swccgo.cards.set215.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee texts of 215_25 against the current card. */
public class Card_215_025_TextStates_Tests {
    @Test
    public void EmperorsOrdersPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "215_25o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "215_25", "Printed", LocalDate.of(2021, 6, 22),
                "If you did not deploy an Objective, deploy on Executor. We're Not Going To Attack?: Your squadrons are destiny = 0. You may not deploy squadrons or non-Imperial starships. Unless you occupy a battleground site, Dreaded Imperial Starfleet is suspended. The Alliance Will Die...: Flagship Operations does not require any Executor sites on table to deploy. ...As Will Your Friends: At battleground systems where you have a piloted capital starship and a piloted TIE, your Force drains = 2. At sites related to systems you control, during battle may add one destiny to total power. If just lost, lose 3 Force.");
        assertEquals(0, card.getDestiny(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.EPIC_EVENT, Icon.VIRTUAL_SET_15));
    }

    @Test
    public void EmperorsOrdersFirstErrataTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "215_25o1"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "215_25", "PC-E2", LocalDate.of(2026, 3, 9),
                "If you did not deploy an Objective, deploy on table. We're Not Going To Attack?: Once per turn, may [download] a battleground system. You may not deploy non-Imperial starships. Unless you occupy a battleground site, Dreaded Imperial Starfleet is suspended. The Alliance Will Die...: Flagship Operations does not require any Executor sites on table to deploy, and does not target squadrons. ...As Will Your Friends: At battleground systems where you have a piloted capital starship/TIE pair, Force drains = 2. During battle at a site related to a system you occupy, may add one destiny to total power and/or re-circulate.");
        assertEquals(0, card.getDestiny(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.EPIC_EVENT, Icon.VIRTUAL_SET_15));
    }

    private static VirtualTableScenario game(String id) {
        var scn = started(cards("xwing", "1_146", "rebel", "1_28", "cantina", "1_128"), cards("orders", id, "hatred", "13_65", "executor", "4_167", "tie", "1_304", "squadron", "105_5", "tatooine", "1_289",
                "bespin", "5_164", "trooper", "1_194"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("executor"));
        return scn;
    }

    private static void inPlay(VirtualTableScenario scn, String id) {
        if (id.equals("215_25o")) scn.AttachCardsTo(scn.GetDSCard("executor"), scn.GetDSCard("orders"));
        else scn.MoveCardsToSideOfTable(scn.GetDSCard("orders"));
    }

    @Test
    public void EmperorsOrdersFirstErrataDeploysWithAnotherEpicEventOfYoursOnTable() {
        for (String id : new String[]{"215_25o1", "215_25"}) {
            for (boolean epicEvent : new boolean[]{false, true}) {
                var scn = game(id);
                if (epicEvent)
                    scn.MoveCardsToSideOfTable(scn.GetDSCard("hatred"));
                scn.MoveCardsToHand(scn.GetDSCard("orders"));
                stepTo(scn, DS, Phase.DEPLOY);
                assertEquals(!epicEvent || id.equals("215_25o1"), scn.DSCardPlayAvailable(scn.GetDSCard("orders")));
            }
        }
    }

    @Test
    public void EmperorsOrdersPrintedDeploysOnExecutor() {
        var scn = game("215_25o");
        scn.MoveCardsToHand(scn.GetDSCard("orders"));
        stepTo(scn, DS, Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("orders"));
        if (mayChoose(scn, DS, scn.GetDSCard("executor")))
            scn.DSChooseCard(scn.GetDSCard("executor"));
        settle(scn);
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("executor"), scn.GetDSCard("orders")));
        // It has no "Once per turn, may [download] a battleground system"
        stepTo(scn, DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("orders")));
        scn = game("215_25o1");
        inPlay(scn, "215_25o1");
        stepTo(scn, DS, Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("orders"), "Deploy battleground system"));
    }

    @Test
    public void EmperorsOrdersPrintedMakesSquadronsDestinyZeroAndUndeployable() {
        for (String id : new String[]{"215_25o", "215_25o1"}) {
            var scn = game(id);
            inPlay(scn, id);
            float printed = scn.GetDSCard("squadron").getBlueprint().getDestiny();
            assertTrue(printed > 0);
            var modifiers = scn.game().getModifiersQuerying();
            assertEquals(id.equals("215_25o") ? 0 : printed, modifiers.getDestiny(scn.gameState(), scn.GetDSCard("squadron")), 0.01);
            scn.MoveCardsToHand(scn.GetDSCard("squadron"));
            ready(scn, DS, 14, Phase.DEPLOY);
            assertEquals(!id.equals("215_25o"), scn.DSDeployAvailable(scn.GetDSCard("squadron")));
        }
    }

    @Test
    public void EmperorsOrdersPrintedMakesForceDrainsTwoWithACapitalStarshipAndATIE() {
        var scn = game("215_25o");
        inPlay(scn, "215_25o");
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
        stepTo(scn, DS, Phase.CONTROL);
        assertEquals(2, drain(scn, DS, scn.GetDSCard("tatooine")));
    }

    @Test
    public void EmperorsOrdersPrintedAddsDestinyOnlyAtSitesRelatedToSystemsYouControl() {
        //the later texts need only that you occupy the system (and may re-circulate)
        for (String id : new String[]{"215_25o", "215_25o1"}) {
            for (boolean contested : new boolean[]{false, true}) {
                var scn = game(id);
                inPlay(scn, id);
                scn.MoveLocationToTable(scn.GetLSCard("cantina"));
                if (contested)
                    scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("xwing"));
                scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
                battle(scn, DS, scn.GetLSCard("cantina"));
                assertEquals(!contested || id.equals("215_25o1"), offeredUntil(scn, DS, scn.GetDSCard("orders"), "Add one", () -> battleDecided(scn)));
                assertEquals(id.equals("215_25o1"), offered(scn, DS, scn.GetDSCard("orders"), "Re-circulate"));
            }
        }
    }

    @Test
    public void EmperorsOrdersPrintedCostsThreeForceWhenLost() {
        var scn = game("215_25o");
        inPlay(scn, "215_25o");
        stepTo(scn, DS, Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.DSExecuteAdHocEffect(scn.GetDSCard("orders"), new com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect(
                new com.gempukku.swccgo.logic.actions.TopLevelGameTextAction(scn.GetDSCard("orders"), DS, scn.GetDSCard("orders").getCardId()), scn.GetDSCard("orders")));
        settle(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("orders"));
        assertEquals(lost + 4, scn.GetDSLostPileCount());
    }
}
