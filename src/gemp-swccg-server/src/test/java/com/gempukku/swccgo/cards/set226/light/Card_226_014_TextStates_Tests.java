package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Fallen Order (226_14): older texts.  */
public class Card_226_014_TextStates_Tests extends ModernTextStateTestBase {
    private static final StartingSetup HIDDEN_PATH = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return cards("objective", "226_28", "order", "226_14o", "village", "226_21", "safehouse", "226_22", "corridor", "226_23");
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChoose("Left");
        }
    };

    private VirtualTableScenario start() {
        var scn = game(cards("beq", "226_18", "kenobi", "226_24", "vos", "226_26"), cards("vader", "1_168", "tarkin", "1_179", "motti", "1_164"), HIDDEN_PATH, StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        return scn;
    }

    @Test
    public void FallenOrderPrintedText() {
        var order = start().GetLSCard("order");
        assertTextState(order, "226_14", "Printed", LocalDate.of(2025, 12, 2));
        assertGameText("If The Hidden Path on table, deploy on table. When deployed, stack three Jedi survivors from Reserve Deck here. During your deploy phase, Jedi survivors here may deploy as if from hand. The Light Will Fade: While The Hidden Path on table, Jedi survivors are deploy = 2, power = 3, forfeit = 3, deploy only to Safehouse, move using landspeed for free, and their game text is canceled. But It Is Never Forgotten: If your Jedi survivor was just lost, may stack it here. (Immune to Cold Feet.)", order);
    }

    @Test
    public void FallenOrderPrintedDeploysStackedJediSurvivorForTwo() {
        var scn = start();
        var order = scn.GetLSCard("order");
        assertEquals(3, scn.GetStackedCards(order).size());
        ready(scn, LS, Phase.DEPLOY, 6);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(order, "Deploy a Jedi Survivor");
        scn.LSChooseCard(scn.GetLSCard("beq"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("safehouse"), scn.GetLSCard("beq"));
        assertEquals(2, force - scn.GetLSForcePileCount());
        assertEquals(3, scn.GetPower(scn.GetLSCard("beq")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("beq")));
    }

    @Test
    public void FallenOrderPrintedStacksJustLostJediSurvivorForFree() {
        var scn = start();
        var order = scn.GetLSCard("order");
        var beq = scn.GetLSCard("beq");
        scn.MoveCardsToLocation(scn.GetLSCard("safehouse"), beq, scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetDSCard("motti"));
        ready(scn, DS, Phase.BATTLE, 3);
        scn.DSInitiateBattle(scn.GetLSCard("safehouse"));
        stepUntil(scn, scn::AwaitingLSBattleDamagePayment);
        int lost = scn.GetLSLostPileCount();
        scn.LSChooseCard(beq);
        useWhenOffered(scn, LS, order, "Stack");
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(order, beq));
        assertEquals(lost, scn.GetLSLostPileCount());
    }
}
