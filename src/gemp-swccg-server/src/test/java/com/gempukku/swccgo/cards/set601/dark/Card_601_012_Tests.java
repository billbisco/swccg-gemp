package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_601_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("cruiser", "601_12");
                    put("jabba", "6_109");
                    put("fett", "5_91");
                    put("slave", "109_8");
                    put("tie", "1_303");
                    put("tatooine", "1_289");
                    put("bay", "1_291");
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
    public void JabbasSpaceCruiserVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cruiser").getBlueprint();

        assertEquals("Jabba's Space Cruiser", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CRUISER);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.UBRIKKIAN_LUXURY_SPACE_YACHT);
        }});
    }

    @Test
    public void JabbasSpaceCruiserIsImmuneToAttritionOnlyWithJabbaHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("cruiser"));
        assertEquals(2, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetDSCard("cruiser"), true), scn.epsilon);
        scn.BoardAsPilot(scn.GetDSCard("cruiser"), scn.GetDSCard("fett"));
        assertFalse(scn.IsImmuneToAttrition(scn.GetDSCard("cruiser")));
        scn.BoardAsPassenger(scn.GetDSCard("cruiser"), scn.GetDSCard("jabba"));
        assertTrue(scn.IsImmuneToAttrition(scn.GetDSCard("cruiser")));
    }

    @Test
    public void JabbasSpaceCruiserLetsYourIndependentStarshipsDeployHereAsReact() {
        for (String ship : new String[]{"slave", "tie"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("cruiser"), scn.GetLSCard("xwing"));
            scn.MoveCardsToDSHand(scn.GetDSCard(ship));
            scn.EnsureDSForcePile(10);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSUseCardAction(scn.GetDSCard("tatooine"), "Initiate battle");
            scn.PassForceUseResponses();
            scn.DSExpectDecision("attle");
            assertEquals(ship.equals("slave"), scn.DSCardActionAvailable(scn.GetDSCard("cruiser")));
        }
    }

    @Test
    public void JabbasSpaceCruiserLandsLikeStarfighter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("cruiser"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("cruiser"), "Land"));
    }
}
