package com.gempukku.swccgo.cards.set104.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_104_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("mountains", "104_4");
                    put("vader", "1_168");
                    put("fett", "5_91");
                    put("atat", "3_156");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HothMountainsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mountains").getBlueprint();

        assertEquals("Hoth: Mountains (6th Marker)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ESB_INTRO_TWO_PLAYER, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MARKER_6);
        }});
    }

    @Test
    public void HothMountainsDarkSideImperialsAndCombatVehiclesDeployForOneLessHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mountains"));
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"), scn.GetDSCard("fett"), scn.GetDSCard("atat"));
        scn.EnsureDSForcePile(16);
        scn.SkipToPhase(Phase.DEPLOY);
        for (var card : new PhysicalCardImpl[]{scn.GetDSCard("vader"), scn.GetDSCard("fett"), scn.GetDSCard("atat")}) {
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCardAndPassResponses(card, scn.GetDSCard("mountains"));
            int printed = card.getBlueprint().getDeployCost().intValue();
            assertEquals(force - printed + (card == scn.GetDSCard("fett") ? 0 : 1), scn.GetDSForcePileCount());
            scn.LSPass();
        }
    }

    @Test
    public void HothMountainsLightSideForceDrainIsPlusOneIfItControls() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("mountains"));
        scn.MoveCardsToLocation(scn.GetDSCard("mountains"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSCard("mountains"));
        scn.PassForceDrainStartResponses();
        assertEquals(1 + 1, scn.GetForceDrainTotal());
    }
}
