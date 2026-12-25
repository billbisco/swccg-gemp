package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.BlowAwayEffect;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static org.junit.Assert.assertEquals;

/** An Effective Demonstration: original text (2021). */
public class Card_217_001_TextStates_Tests {
    @Test
    public void AnEffectiveDemonstrationOriginalTextAndUniqueness() {
        assertEquals(Uniqueness.UNIQUE, info("217_1o", "Printed", LocalDate.of(2021, 12, 21),
                "Deploy on table. Attempts to 'blow away' Alderaan are +5. If Alderaan has been 'blown away,' adds one [Light Side] icon at Death Star system and opponent's total battle destiny is -1. Once per game, may [upload] Superlaser. [Immune to Alter.]").getUniqueness());
        // Both images show the dot
        assertEquals(Uniqueness.UNIQUE, scenario("D:demo=217_1", "L:x=1_28").GetDSCard("demo").getBlueprint().getUniqueness());
    }

    @Test
    public void AnEffectiveDemonstrationSubtractsFromOpponentsBattleDestinyAfterAlderaanIsBlownAway() {
        for (String id : new String[]{"217_1o", "217_1"}) {
            var scn = scenario("D:demo=" + id, "D:alderaan=1_281", "D:vader=1_168", "L:luke=1_19", "L:obi=1_21");
            var site = scn.GetLSStartingLocation();
            var alderaan = scn.GetDSCard("alderaan");
            scn.StartGame();
            scn.MoveLocationToTable(alderaan);
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("demo"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("obi"));
            scn.SkipToPhase(Phase.CONTROL);
            var action = new TopLevelGameTextAction(scn.GetDSCard("demo"), scn.GetDSCard("demo").getCardId());
            scn.DSExecuteAdHocEffect(scn.GetDSCard("demo"), new BlowAwayEffect(action, alderaan));
            stepUntil(scn, () -> scn.AwaitingLSControlPhaseActions() || scn.AwaitingDSControlPhaseActions());
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.PrepareLSDestiny(4);
            scn.SkipToEndOfPowerSegment(true);
            assertEquals(id, id.endsWith("o") ? 3 : 4, scn.GetLSTotalDestiny());
        }
    }
}
