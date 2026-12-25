package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.HyperspeedModifier;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Text states of R3-T6 (Arthree-Teesix) (2_100o; docs/legacy-versions.md "Text states").
 * As printed the Death Star's hyperspeed is +1, not = 2, while he is at Death Star: Central Core.
 */
public class Card_2_100_TextStates_Tests extends TextStateTestBase {
    @Test
    public void R3T6PrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_100o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_100", "Printed",
                "When aboard a capital starship, adds 1 to power and 2 to hyperspeed, and that starship is immune to attrition < 4. When at Death Star: Central Core, adds 1 to hyperspeed of Death Star system.",
                LocalDate.of(1996, 7, 1), LocalDate.of(2002, 1, 29));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNIQUE, blueprint.getUniqueness());
        assertEquals(2, blueprint.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(2, blueprint.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, blueprint.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, blueprint.getForfeit(), VirtualTableScenario.epsilon);
    }

    @Test
    public void R3T6PrintedAddsOneToHyperspeedOfDeathStar() {
        for (String id : List.of("2_100o", "2_100")) {
            var scn = space(Map.of(), Map.of("r3t6", id, "deathStar", "2_143", "core", "1_283", "destroyer", "1_302"));
            var deathStar = scn.GetDSCard("deathStar");
            var destroyer = scn.GetDSCard("destroyer");
            var r3t6 = scn.GetDSCard("r3t6");
            scn.StartGame();
            scn.MoveLocationToTable(deathStar);
            scn.MoveLocationToTable(scn.GetDSCard("core"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), destroyer);
            assertEquals(1, scn.GetHyperspeed(deathStar));
            // One more point of hyperspeed from another card: +1 adds to it, "= 2" does not
            scn.ApplyAdHocModifier(new HyperspeedModifier(destroyer, deathStar, 1));
            scn.MoveCardsToLocation(scn.GetDSCard("core"), r3t6);
            assertEquals(id.equals("2_100o") ? 3 : 2, scn.GetHyperspeed(deathStar));

            var aboard = space(Map.of(), Map.of("r3t6", id, "destroyer", "1_302", "pilot", "1_180"));
            aboard.StartGame();
            aboard.MoveCardsToLocation(aboard.GetDSStartingLocation(), aboard.GetDSCard("destroyer"));
            aboard.BoardAsPassenger(aboard.GetDSCard("destroyer"), aboard.GetDSCard("r3t6"));
            aboard.BoardAsPilot(aboard.GetDSCard("destroyer"), aboard.GetDSCard("pilot"));
            // 8, Imperial Pilot 2, R3-T6 1
            assertEquals(11, aboard.GetPower(aboard.GetDSCard("destroyer")));
            assertEquals(5, aboard.GetHyperspeed(aboard.GetDSCard("destroyer")));
            assertEquals(4, aboard.game().getModifiersQuerying().getImmunityToAttritionLessThan(aboard.gameState(), aboard.GetDSCard("destroyer")), 0.01f);
        }
    }
}
