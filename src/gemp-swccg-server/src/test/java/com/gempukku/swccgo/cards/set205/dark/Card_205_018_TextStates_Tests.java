package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.assertTextState;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.isInZone;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.start;
import static com.gempukku.swccgo.cards.textstates.TextStateScenarios.stepUntil;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * Overseeing It Personally (V) (Virtual Set 5): 205_18o, the first printing (23 November 2016 to 12 May 2020).
 */
public class Card_205_018_TextStates_Tests {
    @Test
    public void OverseeingItPersonallyPrintedText() {
        assertTextState("205_18o", "Deploy on an Imperial leader. Opponent may not cancel or reduce Force drains at same battleground. Once per game, may place this Effect out of play to retrieve Vader.",
                "Printed", "2016-11-23", "2020-05-12");
    }

    @Test
    public void OverseeingItPersonallyPrintedDeploysOnImperialLeadersOnly() {
        //test1: General Hux (a First Order leader) only since 2020; test2: an Imperial leader
        for (String id : new String[]{"205_18o", "205_18"}) {
            for (boolean imperial : new boolean[]{false, true}) {
                var scn = start(Map.of(), Map.of("overseeing", id, "hux", "204_41", "tarkin", "1_179"));
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(imperial ? "tarkin" : "hux"));
                scn.MoveCardsToDSHand(scn.GetDSCard("overseeing"));
                scn.SkipToPhase(Phase.DEPLOY);
                assertEquals(id, imperial || id.equals("205_18"), scn.DSDeployAvailable(scn.GetDSCard("overseeing")));
            }
        }
    }

    @Test
    public void OverseeingItPersonallyPrintedIsPlacedOutOfPlayToRetrieveVader() {
        //test1: on any Imperial leader; test2: out of play, not Lost Pile; test3: Vader is retrieved
        var scn = start(Map.of(), Map.of("overseeing", "205_18o", "tarkin", "1_179", "vader", "1_168", "motti", "1_164"));
        var overseeing = scn.GetDSCard("overseeing");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"));
        scn.AttachCardsTo(scn.GetDSCard("tarkin"), overseeing);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"), scn.GetDSCard("motti"));
        scn.DSUseCardAction(overseeing, "retrieve Vader"); //test1
        stepUntil(scn, () -> isInZone(scn.GetDSCard("vader"), Zone.USED_PILE)); //test3
        assertInZone(Zone.OUT_OF_PLAY, overseeing); //test2
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("motti"));
    }
}
