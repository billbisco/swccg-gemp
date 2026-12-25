package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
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

/** A-wing */
public class Card_9_062_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_62"); // A-wing
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("slave", "5_177"); // Slave I
                    put("fett", "5_91"); // Boba Fett
                    put("fett2", "7_167"); // Boba Fett
                    put("defender", "7_308"); // TIE Defender Mark I
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("flagship", "4_122"); // Flagship
                    put("kessel", "1_288"); // Kessel
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AWingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("A-wing", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.getModelTypes().contains(ModelType.A_WING));
    }

    private VirtualTableScenario GetSystems() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        return scn;
    }

    @Test
    public void AWingPowerMinusOneOnlyWhenOpponentsStarfighterPresentHasHigherManeuver() {
        var scn = GetSystems();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"), scn.GetDSCard("slave"));
        scn.BoardAsPilot(scn.GetDSCard("slave"), scn.GetDSCard("fett2"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("card"))); //maneuver 5 is equal
        scn = GetSystems();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("card"), scn.GetDSCard("slave"));
        scn.BoardAsPilot(scn.GetDSCard("slave"), scn.GetDSCard("fett"));
        assertEquals(2, scn.GetPower(scn.GetLSCard("card"))); //maneuver 6 is higher
    }

    private boolean CanDeployDefenderAsReactTo(String defending) {
        var scn = GetSystems();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard(defending), scn.GetDSCard("tie"));
        scn.MoveCardsToDSHand(scn.GetDSCard("defender"));
        scn.DSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("tatooine"));
        scn.LSPass();
        return scn.DSCardPlayAvailable(scn.GetDSCard("defender"));
    }

    @Test
    public void AWingPreventsOpponentFromReactingToHere() {
        assertTrue(CanDeployDefenderAsReactTo("xwing"));
        assertFalse(CanDeployDefenderAsReactTo("card"));
    }

    private boolean CanMoveDefenderAsReactFromSystemWith(String starship) {
        var scn = GetSystems();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard(starship), scn.GetDSCard("defender"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("destroyer"), scn.GetLSCard("xwing2"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("flagship"));
        scn.DSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSCard("kessel"));
        scn.LSPass();
        return scn.DSActionAvailable("react");
    }

    @Test
    public void AWingPreventsOpponentFromReactingFromHere() {
        assertTrue(CanMoveDefenderAsReactFromSystemWith("xwing"));
        assertFalse(CanMoveDefenderAsReactFromSystemWith("card"));
    }
}
