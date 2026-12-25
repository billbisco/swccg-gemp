package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;

/** Captain Lennox (V), printed text of the slip: power and permanent pilots everywhere. */
public class Card_1104_032_TextStates_Tests {
    @Test
    public void CaptainLennoxPrintedTextRaisesTyrantAndDeathSquadronStarDestroyersEverywhere() {
        for (String id : new String[]{"1104_32o", "1104_32"}) {
            var scn = scenario("D:lennox=" + id, "D:tyrant=3_153", "D:squadron=7_302", "D:devastator=1_301", "D:tatooine=1_289", "L:x=1_28");
            var tatooine = scn.GetDSCard("tatooine");
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("tyrant"), scn.GetDSCard("squadron"), scn.GetDSCard("devastator"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("lennox"));
            boolean original = id.endsWith("o");
            for (String ship : new String[]{"tyrant", "squadron"}) {
                var card = scn.GetDSCard(ship);
                assertEquals(id + " " + ship, Math.round(card.getBlueprint().getPower()) + (original ? 1 : 0), scn.GetPower(card));
                assertEquals(id + " " + ship, original ? 2 : 1, scn.GetBattleDestinyAbility(card));
            }
            assertEquals(Math.round(scn.GetDSCard("devastator").getBlueprint().getPower()), scn.GetPower(scn.GetDSCard("devastator")));
        }
    }

    @Test
    public void CaptainLennoxPrintedTextDeploysThemForThreeLessOnlyToHisLocation() {
        for (boolean toLennox : new boolean[]{true, false}) {
            var scn = scenario("D:lennox=1104_32o", "D:tyrant=3_153", "D:devastator=1_301", "D:tatooine=1_289", "D:dantooine=1_282", "L:x=1_28");
            var tyrant = scn.GetDSCard("tyrant");
            var destination = scn.GetDSCard(toLennox ? "tatooine" : "dantooine");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("devastator"));
            scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("lennox"));
            scn.MoveCardsToDSHand(tyrant);
            toPhase(scn, scn.DS, Phase.DEPLOY, 12);
            scn.DSPlayCard(tyrant);
            stepUntil(scn, () -> selectable(scn, scn.DS, destination));
            scn.DSChooseCard(destination);
            again(scn, scn.DS);
            int cost = Math.round(tyrant.getBlueprint().getDeployCost());
            assertEquals(12 - cost + (toLennox ? 3 : 0), scn.GetDSForcePileCount());
        }
    }
}
