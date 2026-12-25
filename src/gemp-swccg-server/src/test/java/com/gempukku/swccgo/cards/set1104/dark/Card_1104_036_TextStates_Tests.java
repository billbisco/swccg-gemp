package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.again;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.selectable;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertFalse;

/** Deflector Shield Generators (V), printed text of the slip: weapons except artillery, destiny +1 only when drawn. */
public class Card_1104_036_TextStates_Tests {
    @Test
    public void DeflectorShieldGeneratorsPrintedTextStopVehicleWeaponsButNotArtillery() {
        for (String id : new String[]{"1104_36o", "1104_36"}) {
            var scn = scenario("D:generators=" + id, "D:destroyer=1_302", "D:tatooine=1_289", "L:torpedoes=1_158", "L:harpoon=3_79", "L:cannon=3_72");
            var destroyer = scn.GetDSCard("destroyer");
            var tatooine = scn.GetDSCard("tatooine");
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, destroyer);
            var game = scn.game();
            for (String weapon : new String[]{"torpedoes", "harpoon", "cannon"})
                assertTrue(Filters.canBeTargetedBy(scn.GetLSCard(weapon)).accepts(game, destroyer));
            scn.AttachCardsTo(destroyer, scn.GetDSCard("generators"));
            assertFalse(Filters.canBeTargetedBy(scn.GetLSCard("torpedoes")).accepts(game, destroyer));
            assertEquals(id, !id.endsWith("o"), Filters.canBeTargetedBy(scn.GetLSCard("harpoon")).accepts(game, destroyer));
            assertTrue(Filters.canBeTargetedBy(scn.GetLSCard("cannon")).accepts(game, destroyer));
        }
    }

    @Test
    public void DeflectorShieldGeneratorsPrintedTextRaiseAStarDestroyersDestinyOnlyWhenDrawnForBattleOrWeaponDestiny() {
        for (String id : new String[]{"1104_36o", "1104_36"}) {
            var scn = scenario("D:generators=" + id, "D:destroyer=1_302", "D:drawn=1_302", "D:vader=1_168", "D:tatooine=1_289", "L:luke=1_19");
            var tatooine = scn.GetDSCard("tatooine");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("destroyer"));
            scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("generators"));
            assertEquals(id, id.endsWith("o") ? 1 : 2, scn.GetDestiny(scn.GetDSCard("drawn")));
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("drawn"));
            stepUntil(scn, () -> scn.GetDSTotalDestiny() > 0 || !scn.IsActiveBattle());
            // Vader adds 1 to each battle destiny
            assertEquals(id, 1 + 1 + 1, scn.GetDSTotalDestiny());
        }
    }

    @Test
    public void DeflectorShieldGeneratorsPrintedTextDeployATieOncePerTurn() {
        for (String id : new String[]{"1104_36o", "1104_36"}) {
            var scn = scenario("D:generators=" + id, "D:destroyer=1_302", "D:tie=1_304", "D:tie2=1_304", "D:tatooine=1_289", "L:x=1_28");
            var generators = scn.GetDSCard("generators");
            var tatooine = scn.GetDSCard("tatooine");
            scn.StartGame();
            scn.MoveLocationToTable(tatooine);
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("destroyer"));
            scn.AttachCardsTo(scn.GetDSCard("destroyer"), generators);
            toPhase(scn, scn.DS, Phase.DEPLOY, 8);
            var tie = scn.GetDSCard("tie");
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("tie2"), tie);
            scn.DSUseCardAction(generators, "TIE");
            stepUntil(scn, () -> selectable(scn, scn.DS, tie));
            scn.DSChooseCard(tie);
            for (int i = 0; i < 20 && tie.getAtLocation() == null; ++i) {
                if (selectable(scn, scn.DS, tatooine)) scn.DSChooseCard(tatooine);
                else scn.PlayerPass(scn.GetDecidingPlayer());
            }
            again(scn, scn.DS);
            assertEquals(tatooine, tie.getAtLocation());
            assertFalse(scn.DSCardActionAvailable(generators, "TIE"));
        }
    }
}
