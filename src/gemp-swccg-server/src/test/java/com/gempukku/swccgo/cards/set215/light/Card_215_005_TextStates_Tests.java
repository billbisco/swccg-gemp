package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.immune;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Cell 2187 (V): the June 2021 and December 2022 texts. */
public class Card_215_005_TextStates_Tests {
    @Test
    public void Cell2187OlderTexts() {
        info("215_5o", "Printed", LocalDate.of(2021, 6, 22),
                "If Leia imprisoned, deploy on table. [Set 8] Luke is a spy and stormtrooper. Han, Leia, and Luke are immune to Nevar Yalnal and Put All Sections On Alert. Once per turn, may [download] a Death Star site. Immune to This Is Some Rescue! [Immune to Alter.]");
        info("215_5o1", "PC-E2", LocalDate.of(2022, 12, 12),
                "If [Set 20] Leia imprisoned, deploy on table. [Set 8] Luke is a spy and stormtrooper. Chewie, Leia, and stormtroopers are immune to Nevar Yalnal, Physical Choke, and Put All Sections On Alert. Once per turn, may [download] a Death Star site. Immune to This Is Some Rescue! [Immune to Alter.]");
    }

    @Test
    public void Cell2187DeploysWithTheImprisonedLeiaItNames() {
        // 1_17 [Premiere], 219_11-era [Set 20] Leia and 200-series Leia
        for (String[] test : new String[][]{{"1_17", "215_5o"}, {"220_9", "215_5o,215_5o1"}}) {
            for (String id : new String[]{"215_5o", "215_5o1", "215_5"}) {
                var scn = scenario("L:cell=" + id, "L:corridor=215_7", "L:leia=" + test[0], "D:x=1_194");
                scn.StartGame();
                scn.MoveLocationToTable(scn.GetLSCard("corridor"));
                scn.MoveCardsToLSHand(scn.GetLSCard("cell"));
                scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard("leia"));
                scn.gameState().imprisonCharacter(scn.game(), scn.GetLSCard("leia"), scn.GetLSCard("corridor"));
                scn.SkipToLSTurn(Phase.DEPLOY);
                boolean aNewHope = scn.GetLSCard("leia").getBlueprint().hasIcon(Icon.A_NEW_HOPE);
                boolean expected = id.equals("215_5") ? aNewHope : List.of(test[1].split(",")).contains(id);
                assertEquals(id + " with " + test[0], expected, scn.LSDeployAvailable(scn.GetLSCard("cell")));
            }
        }
    }

    @Test
    public void Cell2187DeploysADeathStarSiteAndProtectsByText() {
        for (String id : new String[]{"215_5o", "215_5o1", "215_5"}) {
            var scn = scenario("L:cell=" + id, "L:compactor=1_125", "L:han=1_11", "L:chewie=2_3", "L:leia=1_17", "D:x=1_194");
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("cell"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("chewie"), scn.GetLSCard("leia"));
            assertEquals(id, id.equals("215_5o"), immune(scn, scn.GetLSCard("han"), Title.Nevar_Yalnal));
            assertEquals(id, !id.equals("215_5o"), immune(scn, scn.GetLSCard("chewie"), Title.Nevar_Yalnal));
            assertEquals(id, !id.equals("215_5o"), immune(scn, scn.GetLSCard("leia"), Title.Physical_Choke));
            assertTrue(immune(scn, scn.GetLSCard("leia"), Title.Put_All_Sections_On_Alert));
            scn.SkipToLSTurn(Phase.DEPLOY);
            boolean older = !id.equals("215_5");
            assertEquals(id, older, scn.LSCardActionAvailable(scn.GetLSCard("cell"), "Deploy a Death Star site"));
            assertEquals(id, !older, scn.LSCardActionAvailable(scn.GetLSCard("cell"), "Deploy a blaster or rifle"));
            if (older) {
                scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("compactor"));
                scn.LSUseCardAction(scn.GetLSCard("cell"), "Deploy a Death Star site");
                stepUntil(scn, () -> scn.LSHasCardChoiceAvailable(scn.GetLSCard("compactor")));
                scn.LSChooseCard(scn.GetLSCard("compactor"));
                stepUntil(scn, () -> scn.GetLSCard("compactor").getZone() == Zone.LOCATIONS);
            }
        }
    }
}
