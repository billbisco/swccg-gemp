package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1116_032_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fighter", "1116_32");
                    put("obiwan", "1111_11");
                    put("plo", "1116_35");
                    put("quigon", "14_27");
                    put("biggs", "1_3");
                    put("luke", "1_19");
                    put("r2", "1_24");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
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
    public void JediStarfighterStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetLSCard("fighter").getBlueprint();
        assertEquals("Jedi Starfighter", bp.getTitle());
        assertEquals(Side.LIGHT, bp.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, bp.getUniqueness());
        assertEquals(2, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, bp.getCardSubtype());
        assertEquals(2, bp.getPower(), scn.epsilon);
        assertEquals(6, bp.getHyperspeed(), scn.epsilon);
        assertEquals(3, bp.getDeployCost(), scn.epsilon);
        assertEquals(5, bp.getForfeit(), scn.epsilon);
        scn.BlueprintModelTypeCheck(bp, new ArrayList<>() {{
                    add(ModelType.JEDI_INTERCEPTOR);
                }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private VirtualTableScenario piloted(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("fighter"));
        scn.BoardAsPilot(scn.GetLSCard("fighter"), scn.GetLSCard(pilot));
        return scn;
    }

    private float immunity(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("fighter"));
    }

    @Test
    public void JediStarfighterManeuverEqualsPilotsAbility() {
        var scn = piloted("biggs");
        assertEquals(2, scn.GetManeuver(scn.GetLSCard("fighter")));
        scn = piloted("obiwan");
        assertEquals(6, scn.GetManeuver(scn.GetLSCard("fighter")));
    }

    @Test
    public void JediStarfighterGainsPowerAndImmunityWhileJediAboard() {
        var scn = piloted("obiwan");
        int withJedi = scn.GetPower(scn.GetLSCard("fighter"));
        assertEquals(5, immunity(scn), scn.epsilon);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("fighter"), Title.Lateral_Damage));
        assertEquals(4, withJedi); // 2 + 2; Obi-Wan adds none of his own
    }

    @Test
    public void JediStarfighterGainsNothingFromPilotWhoIsNotAJedi() {
        var scn = piloted("luke");
        assertEquals(5, scn.GetPower(scn.GetLSCard("fighter"))); // 2 + Luke's 3
        assertEquals(0, immunity(scn), scn.epsilon);
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetLSCard("fighter"), Title.Lateral_Damage));
    }

    @Test
    public void JediStarfighterMatchingPilotsAreObiWanAndPloOnly() {
        var scn = GetScenario();
        var fighter = scn.GetLSCard("fighter");
        assertTrue(scn.IsMatchingPilot(fighter, scn.GetLSCard("obiwan")));
        assertTrue(scn.IsMatchingPilot(fighter, scn.GetLSCard("plo")));
        assertFalse(scn.IsMatchingPilot(fighter, scn.GetLSCard("quigon")));
        assertFalse(scn.IsMatchingPilot(fighter, scn.GetLSCard("luke")));
    }

    private int costAboard(String character) {
        var scn = GetScenario();
        var fighter = scn.GetLSCard("fighter");
        var card = scn.GetLSCard(character);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), fighter);
        scn.MoveCardsToLSHand(card);
        scn.LSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        scn.LSChooseCard(fighter);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(fighter, card));
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void JediStarfighterReducesDeployCostOfMatchingPilotsAboardByTwo() {
        var scn = GetScenario();
        int obiWan = scn.GetLSCard("obiwan").getBlueprint().getDeployCost().intValue();
        assertEquals(obiWan - 2, costAboard("obiwan"));
        assertEquals(scn.GetLSCard("plo").getBlueprint().getDeployCost().intValue() - 2, costAboard("plo"));
        assertEquals(2, costAboard("biggs"));
    }

    @Test
    public void JediStarfighterHoldsOnePilotAndOneAstromech() {
        var scn = piloted("biggs");
        var fighter = scn.GetLSCard("fighter");
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("r2"));
        scn.LSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("luke"));
        assertFalse(scn.LSHasCardChoiceAvailable(fighter));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("r2"));
        scn.LSChooseCard(fighter);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(fighter, scn.GetLSCard("r2")));
    }
}
