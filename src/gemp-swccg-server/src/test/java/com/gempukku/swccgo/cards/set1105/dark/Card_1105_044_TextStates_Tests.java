package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static org.junit.Assert.assertEquals;

/** Mist Hunter (V), printed text of the slip: destinies -3, everything needs Zuckuss, ship-docking. */
public class Card_1105_044_TextStates_Tests {
    @Test
    public void MistHunterPrintedTextOpponentsBattleDestinyIsMinusThreeAndImmunityNeedsZuckuss() {
        for (boolean zuckussPiloting : new boolean[]{true, false}) {
            for (String id : new String[]{"1105_44o", "1105_44"}) {
                var scn = scenario("D:mist=" + id, "D:zuckuss=1220_19", "D:other=1105_29", "D:tatooine=1_289", "L:xwing=1_146", "L:luke=1_19");
                var mist = scn.GetDSCard("mist");
                var tatooine = scn.GetDSCard("tatooine");
                scn.StartGame();
                scn.MoveLocationToTable(tatooine);
                scn.MoveCardsToLocation(tatooine, mist, scn.GetLSCard("xwing"));
                scn.BoardAsPilot(mist, scn.GetDSCard(zuckussPiloting ? "zuckuss" : "other"));
                scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
                boolean original = id.endsWith("o");
                assertEquals(id, original && !zuckussPiloting ? 0 : 3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), mist), 0.001);
                assertEquals(id, original, scn.HasKeyword(mist, Keyword.SHIP_DOCKING_CAPABILITY));
                scn.SkipToPhase(Phase.BATTLE);
                scn.DSInitiateBattle(tatooine);
                scn.SkipToPowerSegment();
                scn.PrepareLSDestiny(5);
                stepUntil(scn, () -> scn.GetLSTotalDestiny() > 0 || !scn.IsActiveBattle());
                assertEquals(id, 5 - (!zuckussPiloting ? 0 : original ? 3 : 2), scn.GetLSTotalDestiny());
            }
        }
    }
}
