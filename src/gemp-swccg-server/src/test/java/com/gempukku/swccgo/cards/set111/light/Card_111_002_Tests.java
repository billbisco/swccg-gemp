package com.gempukku.swccgo.cards.set111.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_111_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red5", "111_2");
                    put("luke", "1_19");
                    put("jedi", "9_24");
                    put("pilot", "1_27");
                    put("bay", "1_129");
                    put("r2", "2_14");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ArtooDetooInRed5StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("red5").getBlueprint();

        assertEquals("Artoo-Detoo In Red 5", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THIRD_ANTHOLOGY, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getAlternateDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.RED_5); }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.X_WING); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.STARSHIP);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    @Test
    public void ArtooDetooInRed5PermanentAstromechAddsTwoToPowerManeuverAndHyperspeed() {
        var scn = GetScenario();
        //test1: with a pilot aboard who adds 2 to power
        var red5 = scn.GetLSCard("red5");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), red5);
        scn.BoardAsPilot(red5, scn.GetLSCard("pilot"));
        assertEquals(3 + 2 + 2, scn.GetPower(red5)); //test1
        assertEquals(4 + 2, scn.GetManeuver(red5));
        assertEquals(5 + 2, scn.GetHyperspeed(red5));
    }

    private int ForceUsedToBoard(String character) {
        var scn = GetScenario();
        var red5 = scn.GetLSCard("red5");
        var pilot = scn.GetLSCard(character);
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), red5);
        scn.MoveCardsToLSHand(pilot);
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(pilot);
        scn.LSChooseCard(red5);
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(red5, pilot));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ArtooDetooInRed5LukeOfAbilityLessThanFiveDeploysFreeAboard() {
        //test1: ability 4; test2: Luke of ability 6; test3: another pilot
        assertEquals(0, ForceUsedToBoard("luke")); //test1
        assertEquals(8, ForceUsedToBoard("jedi")); //test2
        assertEquals(2, ForceUsedToBoard("pilot")); //test3
    }

    @Test
    public void ArtooDetooInRed5CarriesR2D2SoAnotherR2D2MayNotDeploy() {
        var scn = GetScenario();
        var r2 = scn.GetLSCard("r2");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLSHand(r2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(r2));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("red5"));
        scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("pilot"));
        scn.LSPass();
        scn.DSPass();
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(r2));
    }

    @Test
    public void ArtooDetooInRed5IsImmuneToAttritionLessThanFiveOnlyWhenLukeIsPiloting() {
        //test1: Luke; test2: another pilot
        for (String name : new String[]{"luke", "pilot"}) {
            var scn = GetScenario();
            var red5 = scn.GetLSCard("red5");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), red5);
            scn.BoardAsPilot(red5, scn.GetLSCard(name));
            assertEquals(name.equals("luke") ? 5 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), red5), scn.epsilon); //test1 test2
        }
    }
}
