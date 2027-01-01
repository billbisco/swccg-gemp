package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** R'tic H'weei: the first published text (200_89o) against today's card (200_89). */
public class Card_200_089_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("han=1_11"), cards("jawa=" + id, "storm=1_194"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jawa"));
        return scn;
    }

    @Test
    public void RticHweeiOriginalText() {
        var card = identity("200_89o", "Printed", "Once per game, may [upload] Jawa Blaster or a card with 'sandcrawler' in title or gametext. Once per turn, if present at a Tatooine battleground and there is more than 1 Force in opponent's Force Pile, you may use 1 Force in opponent's Force Pile.",
                Icon.ALIEN, Icon.TATOOINE, Icon.VIRTUAL_SET_0);
        characterStats(card, 2, 2, 2, 3);
    }

    @Test
    public void RticHweeiOriginalUsesOneOfOpponentsForceInYourTurnToo() {
        for (String id : List.of("200_89o", "200_89")) {
            boolean old = id.endsWith("o");
            var scn = start(id);
            scn.MoveCardsToDSHand(scn.GetDSCard("storm"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureLSForcePile(4);
            scn.EnsureDSForcePile(3);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(old ? 1 : 0, querying(scn).getOpponentsForceAvailableToUse(scn.gameState(), DS));
            int light = scn.GetLSForcePileCount(), dark = scn.GetDSForcePileCount();
            scn.DSDeployCard(scn.GetDSCard("storm"));
            scn.DSChooseCard(scn.GetDSStartingLocation());
            boolean offered = offeredUntil(scn, DS, scn.GetDSCard("jawa"), "opponent's Force Pile", scn::AwaitingLSDeployPhaseActions);
            assertEquals(old, offered);
            if (!offered) continue;
            scn.DSUseCardAction(scn.GetDSCard("jawa"), "opponent's Force Pile");
            settle(scn);
            assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
            assertEquals(light - 1, scn.GetLSForcePileCount());
            assertEquals(dark, scn.GetDSForcePileCount());
            assertEquals(0, querying(scn).getOpponentsForceAvailableToUse(scn.gameState(), DS)); //once per turn
        }
    }
}
