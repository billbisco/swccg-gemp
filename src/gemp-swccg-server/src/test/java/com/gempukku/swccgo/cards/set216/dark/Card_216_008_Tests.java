package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_216_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tantive", "2_73");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("devastator", "216_8");
                    put("vader", "1_168");
                    put("scarif", "216_13");
                    put("tatooine", "1_289");
                    put("fighter", "1_303");
                    put("motti", "1_164");
                }},
                20,
                20,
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
    public void DevastatorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("devastator").getBlueprint();

        assertEquals("Devastator", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(9, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_16);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.IMPERIAL_CLASS_STAR_DESTROYER);
        }});
    }

    @Test
    public void DevastatorPermanentPilotProvidesAbilityOfTwoAndCapacity() {
        var scn = GetScenario();
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        assertEquals(2, scn.GetDSAbilityAtLocation(tatooine));
        assertEquals(8, scn.GetPassengerCapacity(devastator));
    }

    @Test
    public void DevastatorVaderDeploysMinusTwoAboard() {
        var scn = GetScenario();
        var devastator = scn.GetDSCard("devastator");
        var vader = scn.GetDSCard("vader");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        scn.MoveCardsToDSHand(vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(vader);
        scn.DSChooseCard(devastator);
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(devastator, vader));
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    private VirtualTableScenario LightSideBattlesFighterAt(String system, String ship) {
        var scn = GetScenario();
        var location = scn.GetDSCard(system);
        scn.StartGame();
        scn.MoveLocationToTable(location);
        scn.MoveCardsToLocation(location, scn.GetDSCard("fighter"), scn.GetLSCard(ship));
        scn.MoveCardsToDSHand(scn.GetDSCard("devastator"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(location);
        scn.PassForceUseResponses();
        return scn;
    }

    private void ReactsForFourForce(VirtualTableScenario scn, String system) {
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("devastator"));
        scn.DSChooseCard(scn.GetDSCard(system));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(system), scn.GetDSCard("devastator"));
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    @Test
    public void DevastatorDeploysMinusFourAsReactToScarifOrLocationOfTantiveIV() {
        //test1: Scarif; test2: same location as Tantive IV; test3: elsewhere
        ReactsForFourForce(LightSideBattlesFighterAt("scarif", "xwing"), "scarif"); //test1
        ReactsForFourForce(LightSideBattlesFighterAt("tatooine", "tantive"), "tatooine"); //test2
        var scn = LightSideBattlesFighterAt("tatooine", "xwing");
        assertTrue(scn.AwaitingLSWeaponsSegmentActions()); //test3
    }
}
