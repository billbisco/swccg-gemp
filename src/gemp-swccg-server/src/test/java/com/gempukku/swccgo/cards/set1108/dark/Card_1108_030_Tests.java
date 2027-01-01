package com.gempukku.swccgo.cards.set1108.dark;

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

public class Card_1108_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return GetScenario(StartingSetup.DefaultDSGroundLocation);
    }

    private VirtualTableScenario GetScenario(StartingSetup startingLocation) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289");
                    put("cantina", "1_290");
                    put("camp", "1_292");
                    put("decree", "5_120");
                    put("bargain", "7_233");
                    put("abyss", "5_111");
                    put("crossfire", "8_121");
                    put("bacta", "2_120");
                    put("readiness", "1108_30");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                startingLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CombatReadinessStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("readiness").getBlueprint();
        assertEquals("Combat Readiness", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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
    public void CombatReadinessIsAStartingInterruptOnly() {
        var scn = GetScenario();
        var readiness = scn.GetDSCard("readiness");
        scn.StartGame();
        assertTrue(scn.DSDecisionAvailable("Choose starting interrupt"));
        scn.DSPass();
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToDSHand(readiness);
        assertFalse(scn.DSCardPlayAvailable(readiness));
    }

    private VirtualTableScenario playedAtStart() {
        var scn = GetScenario();
        scn.StartGame();
        scn.DSExpectDecision("Choose starting interrupt");
        scn.DSChooseCard(scn.GetDSCard("readiness"));
        scn.PassAllResponses();
        return scn;
    }

    private static boolean mayChoose(VirtualTableScenario scn, String key) {
        return DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard(key));
    }

    @Test
    public void CombatReadinessDeploysARelatedSystemAndASiteWithFewerThanFourDarkIconsTogether() {
        var scn = playedAtStart();
        assertTrue(mayChoose(scn, "tatooine"));
        assertFalse(mayChoose(scn, "camp"));
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        // Tatooine has 2: a site with 1 fits, one with 2 does not
        assertTrue(mayChoose(scn, "camp"));
        assertFalse(mayChoose(scn, "cantina"));
        scn.DSChooseCard(scn.GetDSCard("camp"));
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("tatooine"), scn.GetDSCard("camp"));

        // up to three Effects always immune to Alter
        assertEquals(0, scn.DSGetChoiceMin());
        assertTrue(mayChoose(scn, "decree"));
        assertTrue(mayChoose(scn, "crossfire"));
        assertFalse(mayChoose(scn, "bacta"));
        for (String key : new String[]{"decree", "abyss", "bargain"}) {
            scn.DSChooseCard(scn.GetDSCard(key));
            scn.PassAllResponses();
        }
        assertFalse(mayChoose(scn, "crossfire"));
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("decree"), scn.GetDSCard("abyss"), scn.GetDSCard("bargain"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("readiness"));
    }

    @Test
    public void CombatReadinessOffersNoSiteWithoutTheSystem() {
        var scn = playedAtStart();
        scn.DSPass();
        scn.PassAllResponses();
        assertFalse(mayChoose(scn, "camp"));
        assertTrue(mayChoose(scn, "decree"));
    }

    @Test
    public void CombatReadinessNeedsABattlegroundStartingSite() {
        var scn = GetScenario(StartingSetup.DSStartingLocation("1_286"));
        scn.StartGame();
        assertFalse(scn.DSDecisionAvailable("Choose starting interrupt"));
    }
}
