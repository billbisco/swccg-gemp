package com.gempukku.swccgo.cards.set206.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static org.junit.Assert.assertEquals;

/** K-2SO (Kay-Tuesso): original text (2018). */
public class Card_206_005_TextStates_Tests {
    @Test
    public void K2SOOriginalText() {
        info("206_5o", "Printed", LocalDate.of(2018, 7, 8),
                "[Pilot] 2. Draws one battle destiny if unable to otherwise. While with Cassian, attrition against opponent is +1 here. If just lost, place out of play; if lost from a site, opponent may not move from there for remainder of turn.");
    }

    @Test
    public void K2SOJustLostFromASiteIsPlacedOutOfPlayAndOpponentMayNotMoveFromThere() {
        for (String id : new String[]{"206_5o", "206_5"}) {
            var scn = scenario("L:k2=" + id, "D:trooper=1_194", "D:next=5_172");
            var k2 = scn.GetLSCard("k2");
            var trooper = scn.GetDSCard("trooper");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("next"));
            scn.MoveCardsToLocation(site, k2, trooper);
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSExecuteAdHocEffect(trooper, new LoseCardFromTableEffect(new TopLevelGameTextAction(trooper, trooper.getCardId()), k2));
            stepUntil(scn, () -> scn.AwaitingLSControlPhaseActions());
            boolean original = id.endsWith("o");
            assertEquals(id, original ? Zone.OUT_OF_PLAY : Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(k2.getZone()));
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(id, !original, scn.DSMoveAvailable(trooper));
        }
    }

    @Test
    public void K2SOWithCassianAddsToAttritionNotToBattleDestiny() {
        for (String id : new String[]{"206_5o", "206_5"}) {
            var scn = scenario("L:k2=" + id, "L:cassian=206_3", "D:vader=1_168");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("k2"), scn.GetLSCard("cassian"), scn.GetDSCard("vader"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            scn.PrepareLSDestiny(3);
            scn.SkipToEndOfPowerSegment(true);
            assertEquals(id, id.endsWith("o") ? 3 : 4, scn.GetLSTotalDestiny());
            scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
            assertEquals(id, 4, scn.game().getGameState().getBattleState().getAttritionTotal(scn.game(), scn.DS), 0.001);
        }
    }
}
