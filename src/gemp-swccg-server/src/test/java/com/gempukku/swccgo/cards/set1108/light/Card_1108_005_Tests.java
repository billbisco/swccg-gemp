package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("planning", "1108_5");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                10, 10,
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
    public void CarefulPlanningStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("planning").getBlueprint();
        assertEquals("Careful Planning", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CarefulPlanningIsAStartingInterruptOnly() {
        var scn = GetScenario();
        var planning = scn.GetLSCard("planning");

        scn.StartGame();
        assertTrue(scn.LSDecisionAvailable("Choose starting interrupt"));
        scn.LSPass();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLSHand(planning);
        assertFalse(scn.LSCardPlayAvailable(planning));
    }

    private VirtualTableScenario StartingScenario(String lightSideLocation) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("planning", "1108_5");
                    put("tatooine", "1_127");
                    put("hut", "1_134");
                    put("dune", "1_130");
                    put("disorder", "1106_6");
                    put("down", "1106_9");
                    put("superficial", "1109_19");
                    put("superficial2", "1220_116");
                    put("memorial", "1_45");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.LSStartingLocation(lightSideLocation),
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private VirtualTableScenario Played() {
        // Lars' Moisture Farm: a battleground site
        var scn = StartingScenario("1_132");
        scn.StartGame();
        scn.LSChooseCard(scn.GetLSCard("planning"));
        return scn;
    }

    @Test
    public void CarefulPlanningDeploysSystemSecondLocationWithinFourIconsAndUpToThreeEffects() {
        var scn = Played();
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("dune")));
        scn.LSChooseCard(scn.GetLSCard("tatooine"));
        // Tatooine has 2 [Light Side Force]: Obi-Wan's Hut would make 4, Dune Sea makes 3
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("hut")));
        scn.LSChooseCard(scn.GetLSCard("dune"));
        scn.LSChoose("Left");
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("memorial")));
        scn.LSChooseCard(scn.GetLSCard("disorder"));
        scn.LSChooseCard(scn.GetLSCard("down"));
        scn.LSChooseCard(scn.GetLSCard("superficial"));
        // A fourth Effect is not offered
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("disorder"), scn.GetLSCard("down"), scn.GetLSCard("superficial"));
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("tatooine"), scn.GetLSCard("dune"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("planning"));
    }

    @Test
    public void CarefulPlanningDeploysNoSiteWithoutSystem() {
        var scn = Played();
        scn.LSPass();
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("disorder")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("dune")));
        scn.LSPass();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("planning"));
    }

    @Test
    public void CarefulPlanningNeedsBattlegroundSiteAsStartingLocation() {
        // Tatooine is a system; Obi-Wan's Hut has no [Dark Side Force], so it is no battleground
        for (String location : new String[]{"6_87", "1_129"}) {
            var scn = StartingScenario(location);
            scn.StartGame();
            assertEquals(location.equals("1_129"), scn.LSHasCardChoiceAvailable(scn.GetLSCard("planning")));
        }
    }
}
