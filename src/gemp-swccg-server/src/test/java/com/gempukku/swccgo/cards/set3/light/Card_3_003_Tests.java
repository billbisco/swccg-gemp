package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "3_3");
                    put("rogue1", "3_66");
                    put("rogue2", "3_67");
                    put("gunner", "3_17");
                    put("gunner2", "3_17");
                    put("zev", "3_27");
                    put("trooper", "1_28");
                    put("echo", "3_57");
                    put("generators", "3_61");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void CommanderLukeSkywalkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luke").getBlueprint();

        assertEquals("Commander Luke Skywalker", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Hero of Yavin. Promoted to Commander in his third year of military training with the Alliance. Squadron flight leader at Echo Base during the Battle of Hoth.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
            add(Keyword.ROGUE_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LUKE);
        }});
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
    }

    @Test
    public void CommanderLukeSkywalkerDeploysOnlyOnHoth() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLSHand(luke);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(luke));
        scn.MoveLocationToTable(scn.GetLSCard("echo"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        System.out.println("NOIF 4 "+(scn.LSDecisionAvailable("Choose where to deploy")));
        if(scn.LSDecisionAvailable("Choose where to deploy")) {
            assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
            scn.LSChooseCard(scn.GetLSCard("echo"));
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("echo"), luke);
    }

    @Test
    public void CommanderLukeSkywalkerAddsThreeToPowerAndOnRogueOneTwoToManeuver() {
        var scn = GetScenario();
        var rogue1 = scn.GetLSCard("rogue1");
        var rogue2 = scn.GetLSCard("rogue2");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("generators"));
        scn.MoveCardsToLocation(scn.GetLSCard("generators"), rogue1, rogue2);
        scn.BoardAsPilot(rogue1, scn.GetLSCard("luke"));
        assertEquals(6, scn.GetPower(rogue1));
        assertEquals(6, scn.GetManeuver(rogue1));
    }

    @Test
    public void CommanderLukeSkywalkerDoesNotAddToManeuverOfOtherVehicle() {
        var scn = GetScenario();
        var rogue2 = scn.GetLSCard("rogue2");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("generators"));
        scn.MoveCardsToLocation(scn.GetLSCard("generators"), rogue2);
        scn.BoardAsPilot(rogue2, scn.GetLSCard("luke"));
        assertEquals(6, scn.GetPower(rogue2));
        assertEquals(4, scn.GetManeuver(rogue2));
    }

    @Test
    public void CommanderLukeSkywalkerIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("luke")), scn.epsilon);
    }

    @Test
    public void CommanderLukeSkywalkerAddsOneToForfeitOfOtherRogueSquadronPilotsAndGunnersAtSameHothSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("echo"));
        scn.MoveLocationToTable(scn.GetLSCard("generators"));
        scn.MoveCardsToLocation(scn.GetLSCard("echo"), scn.GetLSCard("luke"), scn.GetLSCard("gunner"), scn.GetLSCard("zev"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSCard("generators"), scn.GetLSCard("gunner2"));
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("gunner")));
        assertEquals(5, scn.GetForfeit(scn.GetLSCard("zev")));
        assertEquals(1, scn.GetForfeit(scn.GetLSCard("gunner2")));
        assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
        assertEquals((int) scn.GetLSCard("trooper").getBlueprint().getForfeit().floatValue(), scn.GetForfeit(scn.GetLSCard("trooper")));
    }

    @Test
    public void CommanderLukeSkywalkerDoesNotAddToForfeitAwayFromHoth() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("gunner"));
        assertEquals(1, scn.GetForfeit(scn.GetLSCard("gunner")));
    }
}
