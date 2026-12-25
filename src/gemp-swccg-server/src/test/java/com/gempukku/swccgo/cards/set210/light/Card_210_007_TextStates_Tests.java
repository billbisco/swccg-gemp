package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.cards.conditions.AtLeastNumberOfAlienSpeciesOnTableCondition;
import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.info;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Ancient Watering Hole: original text (2019). */
public class Card_210_007_TextStates_Tests {
    @Test
    public void AncientWateringHoleOriginalText() {
        info("210_7o", "Printed", LocalDate.of(2019, 1, 7),
                "Deploy on table. Maz and your Rep are immune to attrition. While you have alien characters of five different species on table: your Force drains are +1, your total battle destiny is +1 (+2 if Maz or your Rep in battle), and your aliens are forfeit +1. [Immune to Alter.]");
    }

    @Test
    public void AncientWateringHoleFiveSpeciesAddToForceDrainsAnywhereAndMoreBattleDestinyWithMaz() {
        for (String id : new String[]{"210_7o", "210_7"}) {
            var scn = scenario("L:hole=" + id, "L:maz=211_57", "L:elom=6_12", "L:wioslea=1_15", "L:melas=201_3", "L:kabe=1_14", "L:jawa=1_12", "L:luke=1_19", "D:vader=1_168");
            var hole = scn.GetLSCard("hole");
            var maz = scn.GetLSCard("maz");
            var ls = scn.GetLSStartingLocation();
            var ds = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(hole);
            boolean original = id.endsWith("o");
            scn.MoveCardsToLocation(ds, maz, scn.GetLSCard("elom"), scn.GetLSCard("wioslea"), scn.GetLSCard("melas"), scn.GetLSCard("kabe"), scn.GetLSCard("jawa"));
            assertEquals(id, original, scn.IsImmuneToAttrition(maz));
            assertTrue(new AtLeastNumberOfAlienSpeciesOnTableCondition(scn.game(), hole, 5).isFulfilled(scn.gameState(), scn.game().getModifiersQuerying()));
            var query = scn.game().getModifiersQuerying();
            // A site with no alien of yours
            scn.MoveCardsToLocation(ls, scn.GetLSCard("luke"));
            float base = query.getForceDrainAmount(scn.gameState(), ls, scn.LS);
            assertEquals(id, original ? 2 : 1, base, 0.001);
            scn.MoveCardsToLocation(ds, scn.GetDSCard("vader"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(ds);
            scn.PrepareLSDestiny(3);
            scn.SkipToEndOfPowerSegment(true);
            // Two more with Maz in battle, one more with the current text
            assertEquals(id, original ? 5 : 4, scn.GetLSTotalDestiny());
        }
    }
}
