package com.gempukku.swccgo.cards.set301.dark;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Twin Suns Of Tatooine / Well Trained In The Jedi Arts: the first published text (301_4o) against today's card (301_4). */
public class Card_301_004_TextStates_Tests extends ModernTextStateSupport {
    private boolean nonBattleground;

    private VirtualTableScenario start(String id) {
        var dark = new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return cards("objective=" + id, "tatooine=1_289", "market=12_176", "crash=11_92", "cantina=1_290");
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 40 && scn.GetCurrentPhase() == Phase.PLAY_STARTING_CARDS && scn.DSGetDecision() != null; i++) {
                    if (mayChoose(scn, DS, scn.GetDSCard("tatooine"))) scn.DSChooseCard(scn.GetDSCard("tatooine"));
                    else if (mayChoose(scn, DS, scn.GetDSCard("market"))) {
                        nonBattleground = mayChoose(scn, DS, scn.GetDSCard("crash"));
                        scn.DSChooseCard(scn.GetDSCard("market"));
                    }
                    else break;
                }
            }
        };
        return table(cards("trooper=1_28"), cards("vader=1_168", "storm=1_194", "tie=1_304", "pilot=1_300"), StartingSetup.DefaultLSGroundLocation, dark, StartingSetup.NoLSShields, StartingSetup.NoDSShields);
    }

    @Test
    public void TwinSunsOfTatooineOriginalText() {
        identity("301_4o", "Printed", "Deploy Tatooine system and a non-Jabba's Palace Tatooine battleground site. For remainder of game, you may not deploy Jabba's Palace sites or Sandwhirl. While this side up, once per turn, may use 1 Force to [download] a Tatooine battleground site. Flip this card if you control two Tatooine battleground sites (at least one with a Dark Jedi) and occupy Tatooine system, and opponent controls no Tatooine sites.",
                Icon.OBJECTIVE, Icon.EPISODE_I, Icon.TATOOINE, Icon.VIRTUAL_SET_P);
        assertEquals("Well Trained In The Jedi Arts", LIBRARY.getSwccgoCardBlueprint("301_4o_BACK").getTitle());
    }

    @Test
    public void TwinSunsOfTatooineOriginalDeploysOnlyABattlegroundSite() {
        var scn = start("301_4o");
        assertFalse(nonBattleground);
        assertTrue(scn.GetDSCard("market").getZone().isInPlay());
        assertTrue(scn.GetDSCard("tatooine").getZone().isInPlay());
        start("301_4");
        assertTrue(nonBattleground);
    }

    @Test
    public void TwinSunsOfTatooineOriginalFlipsToItsOwnBack() {
        var scn = start("301_4o");
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("market"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
        stepTo(scn, DS, Phase.DEPLOY);
        assertEquals("Well Trained In The Jedi Arts", scn.GetDSCard("objective").getBlueprint().getTitle());
        assertEquals("Printed", scn.GetDSCard("objective").getBlueprint().getTextState().label());
    }
}
