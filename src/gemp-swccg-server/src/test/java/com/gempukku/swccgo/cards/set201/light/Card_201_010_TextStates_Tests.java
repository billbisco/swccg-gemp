package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

/** We'll Take The Long Way: the first published text (201_10o) against today's card (201_10). */
public class Card_201_010_TextStates_Tests extends ModernTextStateSupport {
    private VirtualTableScenario start(String id) {
        var scn = table(cards("way=" + id, "wokling=200_47", "throne=12_83", "panaka=14_23"), cards("storm=1_194", "vader=1_168", "maul=11_57"),
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation, outside("plan=14_52"), StartingSetup.NoDSShields);
        scn.GetLSCard("plan").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("plan"));
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("way"));
        return scn;
    }

    @Test
    public void WellTakeTheLongWayOriginalText() {
        identity("201_10o", "Printed", "If We Have A Plan on table, deploy on table. Imperials deploy +1 to Theed Palace Throne Room and, while you occupy that site, you may ignore your Objective's location deployment restrictions. Once per game, may [upload] an [Episode I] system and/or a [Theed Palace] leader. [Immune to Alter.]",
                Icon.EFFECT, Icon.EPISODE_I, Icon.VIRTUAL_SET_1);
    }

    @Test
    public void WellTakeTheLongWayOriginalMakesImperialsDeployPlusOneToThroneRoom() {
        for (String id : List.of("201_10o", "201_10")) {
            var scn = start(id);
            float plain = scn.GetDSCard("vader").getBlueprint().getDeployCost();
            assertEquals(plain + (id.endsWith("o") ? 1 : 0), deployCost(scn, scn.GetDSCard("vader"), scn.GetLSCard("throne")), E);
            assertEquals(plain, deployCost(scn, scn.GetDSCard("vader"), scn.GetDSStartingLocation()), E);
        }
    }

    @Test
    public void WellTakeTheLongWayOriginalDoesNotCancelWokling() {
        for (String id : List.of("201_10o", "201_10")) {
            var scn = start(id);
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("wokling"));
            stepTo(scn, DS, Phase.DEPLOY);
            assertEquals(id.endsWith("o"), scn.GetLSCard("wokling").getZone().isInPlay());
        }
    }
}
