package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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
import static org.junit.Assert.assertTrue;

public class Card_9_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "9_24");
                    put("saber", "9_90");
                    put("homeOne", "9_74");
                    put("corvette", "1_140");
                    put("trooper", "1_28");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("forest", "8_162");
                    put("vader", "1_168");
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
    public void LukeSkywalkerJediKnightStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luke").getBlueprint();

        assertEquals("Luke Skywalker, Jedi Knight", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.DEATH_STAR_II);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    /** Force used to deploy Luke to this card. */
    private int ForceUsedToDeploy(String where) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("homeOne"), scn.GetLSCard("corvette"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.EnsureLSForcePile(10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(where.equals("forest") ? scn.GetDSCard("forest") : where.equals("site") ? scn.GetLSStartingLocation() : scn.GetLSCard(where));
        if (where.equals("homeOne") || where.equals("corvette"))
            scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").getZone().isInPlay());
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void LukeSkywalkerJediKnightDeploysMinusThreeToHomeOneOrEndor() {
        assertEquals(5, ForceUsedToDeploy("homeOne"));
        assertEquals(5, ForceUsedToDeploy("forest"));
        assertEquals(8, ForceUsedToDeploy("corvette"));
        assertEquals(8, ForceUsedToDeploy("site"));
    }

    @Test
    public void LukeSkywalkerJediKnightAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("corvette"));
        scn.BoardAsPilot(scn.GetLSCard("corvette"), scn.GetLSCard("luke"));
        assertEquals(7, scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetLSCard("corvette")), scn.epsilon);
    }

    @Test
    public void LukeSkywalkerJediKnightPowerAndImmunityDependOnLightsaberAndBeingAlone() {
        //test1: power 6, or 8 with a lightsaber
        //test2: immune to attrition < 5, < 6 alone or armed, < 7 both
        for (boolean armed : new boolean[]{false, true}) {
            for (boolean alone : new boolean[]{false, true}) {
                var scn = GetScenario();
                var luke = scn.GetLSCard("luke");
                scn.StartGame();
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, scn.GetDSCard("vader"));
                if (!alone)
                    scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
                if (armed)
                    scn.AttachCardsTo(luke, scn.GetLSCard("saber"));
                var query = scn.game().getModifiersQuerying();
                assertEquals(armed ? 8 : 6, query.getPower(scn.gameState(), luke), scn.epsilon); //test1
                assertEquals(5 + (armed ? 1 : 0) + (alone ? 1 : 0), query.getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon); //test2
            }
        }
    }

    @Test
    public void LukeSkywalkerJediKnightSubtractsThreeFromCrossOverAttemptsEvenIfCaptured() {
        for (boolean captured : new boolean[]{false, true}) {
            var scn = GetScenario();
            var luke = scn.GetLSCard("luke");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, scn.GetDSCard("vader"));
            if (captured)
                scn.CaptureCardWith(scn.GetDSCard("vader"), luke);
            assertEquals(captured, luke.isCaptive());
            assertEquals(9, scn.game().getModifiersQuerying().getCrossoverAttemptTotal(scn.gameState(), luke, 12), scn.epsilon);
        }
    }
}
