package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ralltiir: Spaceport Financial District */
public class Card_601_271_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("revolution", "1_62"); // Revolution
                    put("street", "7_127"); // Spaceport Street
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "601_271"); // Ralltiir: Spaceport Financial District
                    put("expand", "1_215"); // Expand The Empire
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void SpaceportFinancialDistrictStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ralltiir: Spaceport Financial District", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LEGACY_BLOCK_4);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPACEPORT_SITE);
        }});
    }

    @Test
    public void SpaceportFinancialDistrictIsImmuneToRevolutionAndExpandTheEmpire() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("expand"));
        scn.MoveCardsToLSHand(scn.GetLSCard("revolution"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("expand"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void SpaceportFinancialDistrictLightSideMayNotDeployRevolutionHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("revolution"));
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("revolution"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void SpaceportFinancialDistrictAddsDarkSideIconToSpaceportSitesOpponentDoesNotControl() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        assertEquals(1 + 1, scn.game().getModifiersQuerying().getIconCount(scn.gameState(), scn.GetDSCard("card"), Icon.DARK_FORCE));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("rebel"));
        assertEquals(1, scn.game().getModifiersQuerying().getIconCount(scn.gameState(), scn.GetDSCard("card"), Icon.DARK_FORCE));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        assertEquals(1 + 1, scn.game().getModifiersQuerying().getIconCount(scn.gameState(), scn.GetDSCard("card"), Icon.DARK_FORCE));
    }
}
