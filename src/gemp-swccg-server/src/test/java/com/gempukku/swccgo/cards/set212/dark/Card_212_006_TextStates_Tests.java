package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static org.junit.Assert.assertEquals;

/** Allegiant General Pryde: original text (2020). */
public class Card_212_006_TextStates_Tests {
    @Test
    public void AllegiantGeneralPrydeOriginalText() {
        info("212_6o", "Printed", LocalDate.of(2020, 5, 12),
                "[Pilot] 2. Hux is lost. While with a Resistance character, adds one battle destiny. While Emperor on table, attrition against opponent here is +1 for each First Order character here.");
    }

    @Test
    public void AllegiantGeneralPrydeMakesHuxLost() {
        for (String id : new String[]{"212_6o", "212_6"}) {
            var scn = scenario("D:pryde=" + id, "D:hux=204_41", "L:x=1_28");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("hux"));
            scn.MoveCardsToDSHand(scn.GetDSCard("pryde"));
            toPhase(scn, scn.DS, Phase.DEPLOY, 8);
            int forfeit = scn.GetForfeit(scn.GetDSCard("hux"));
            scn.DSDeployCard(scn.GetDSCard("pryde"));
            scn.DSChooseCard(scn.GetDSStartingLocation());
            stepUntil(scn, () -> scn.AwaitingLSDeployPhaseActions());
            if (id.endsWith("o"))
                assertEquals(Zone.LOST_PILE, zone(scn.GetDSCard("hux")));
            else
                assertEquals(forfeit - 3, scn.GetForfeit(scn.GetDSCard("hux")));
        }
    }

    @Test
    public void AllegiantGeneralPrydeAddsToAttritionForEachFirstOrderCharacterWithoutLimit() {
        for (String id : new String[]{"212_6o", "212_6"}) {
            var scn = scenario("D:pryde=" + id, "D:a=204_39", "D:b=204_39", "D:c=204_39", "D:emperor=9_109", "L:luke=1_19");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("pryde"), scn.GetDSCard("a"), scn.GetDSCard("b"), scn.GetDSCard("c"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.PrepareDSDestiny(2);
            scn.SkipToEndOfPowerSegment(true);
            scn.PassResponses("INITIAL_ATTRITION_CALCULATED");
            assertEquals(id, scn.GetDSTotalDestiny() + (id.endsWith("o") ? 4 : 3), scn.gameState().getBattleState().getAttritionTotal(scn.game(), scn.LS), 0.001);
        }
    }
}
