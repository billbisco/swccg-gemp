package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertTrue;

public class Card_13_078_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("snake", "4_7");
                    put("nudj", "4_5");
                    put("swamp", "7_128");
                    put("forest", "7_121");
                }},
                new HashMap<>() {{
                    put("shield", "13_78");
                    put("tk", "1_194");
                    put("bubo", "6_138");
                    put("dantooine", "1_282");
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
    public void NoEscapeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("No Escape", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void NoEscapeAddsOneToForceGenerationOnlyAtOpponentsGenericSiteWithOpponentsCreature() {
        for (boolean opponents : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
            for (var site : new PhysicalCardImpl[]{scn.GetLSCard("swamp"), scn.GetLSCard("forest")})
                scn.MoveLocationToTable(site, scn.gameState().getLocationPlacement(scn.game(), site, "Dantooine", null).getFirst());
            scn.MoveCardsToSideOfTable(scn.GetDSCard("shield"));
            scn.MoveCardsToLocation(scn.GetLSCard("swamp"), opponents ? scn.GetLSCard("snake") : scn.GetDSCard("bubo"));
            assertEquals(opponents ? 2 : 1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard("swamp"), scn.DS), scn.epsilon);
            assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard("forest"), scn.DS), scn.epsilon);
            assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard("swamp"), scn.LS), scn.epsilon);
        }
    }

    @Test
    public void NoEscapeLetsYouDeployWithoutPresenceOrForceIconsAtOpponentsGenericSiteWithOpponentsCreature() {
        for (boolean shield : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
            scn.MoveLocationToTable(scn.GetLSCard("swamp"), scn.gameState().getLocationPlacement(scn.game(), scn.GetLSCard("swamp"), "Dantooine", null).getFirst());
            if (shield)
                scn.MoveCardsToSideOfTable(scn.GetDSCard("shield"));
            scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("nudj"));
            scn.MoveCardsToDSHand(scn.GetDSCard("tk"));
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSDeployCard(scn.GetDSCard("tk"));
            assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
            assertEquals(shield, scn.DSHasCardChoiceAvailable(scn.GetLSCard("swamp")));
        }
    }
}
