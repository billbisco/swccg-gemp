package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

/** Mon Calamari Dockyards: the first published text (200_44o) against today's card (200_44). */
public class Card_200_044_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("dockyards=" + id, "cruiser=9_79", "home=9_74", "profundity=207_18", "support=9_1", "ralltiir=2_65"), cards("storm=1_194"));
        scn.MoveLocationToTable(scn.GetLSCard("ralltiir"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("dockyards"));
        return scn;
    }

    @Test
    public void MonCalamariDockyardsOriginalText() {
        identity("200_44o", "Printed", "Deploy on table. Star Cruisers (except Home One) may deploy -2 (to a maximum of -3), ignore deployment restrictions in their game text, draw one battle destiny if not able to otherwise, and are immune to attrition < 4. Capital Support is canceled. (Immune to Alter.)",
                Icon.EFFECT, Icon.DEATH_STAR_II, Icon.VIRTUAL_SET_0);
    }

    @Test
    public void MonCalamariDockyardsOriginalLeavesOutHomeOneInsteadOfProfundity() {
        for (String id : List.of("200_44o", "200_44")) {
            boolean old = id.endsWith("o");
            var scn = start(id);
            var at = scn.GetLSCard("ralltiir");
            assertEquals(old ? 12 : 10, deployCost(scn, scn.GetLSCard("home"), at), E);
            assertEquals(old ? 4 : 6, deployCost(scn, scn.GetLSCard("profundity"), at), E);
            assertEquals(6, deployCost(scn, scn.GetLSCard("cruiser"), at), E);
            scn.MoveCardsToLocation(at, scn.GetLSCard("profundity"));
            assertEquals(old ? 4 : 0, immunity(scn, scn.GetLSCard("profundity")), E);
        }
    }

    @Test
    public void MonCalamariDockyardsOriginalCancelsCapitalSupport() {
        for (String id : List.of("200_44o", "200_44")) {
            var scn = start(id);
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("support"));
            stepTo(scn, DS, Phase.DEPLOY);
            assertEquals(!id.endsWith("o"), scn.GetLSCard("support").getZone().isInPlay());
        }
    }
}
