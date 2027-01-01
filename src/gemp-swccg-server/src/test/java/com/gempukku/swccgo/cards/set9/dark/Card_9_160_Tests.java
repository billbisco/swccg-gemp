package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_160_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("onyx", "9_160");
                    put("jendon", "9_105");
                    put("pilot", "1_180");
                    put("destroyer", "1_302");
                    put("victory", "2_155");
                    put("boosted", "1_313");
                    put("ion", "1_318");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void Onyx1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("onyx").getBlueprint();

        assertEquals("Onyx 1", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_DEFENDER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.ONYX_1);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.NAV_COMPUTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ONYX_SQUADRON);
        }});
    }

    private float ImmuneToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    /** Light Side starts a battle against the given starship; Onyx 1 and, if asked, a pilot are in hand. */
    private void BattleAgainst(VirtualTableScenario scn, String starship, boolean pilotInHand) {
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard(starship), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("onyx"));
        if (pilotInHand) {
            scn.MoveCardsToDSHand(scn.GetDSCard("pilot"));
        }
        scn.EnsureDSForcePile(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(system, "Initiate battle");
        scn.PassForceUseResponses();
    }

    @Test
    public void Onyx1DeploysForTwoLessWithPilotAsReactToSameLocationAsImperialClassStarDestroyer() {
        var scn = GetScenario();
        //test1: both join the battle
        //test2: 3 + 2 - 2 Force
        var onyx = scn.GetDSCard("onyx");
        var pilot = scn.GetDSCard("pilot");

        BattleAgainst(scn, "destroyer", true);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(onyx, "react");
        scn.DSChooseCard(pilot);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), onyx); //test1
        assertTrue(scn.IsAboardAsPilot(onyx, pilot));
        assertTrue(scn.IsParticipatingInBattle(onyx));
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test2
    }

    @Test
    public void Onyx1CannotDeployAsReactWithoutPilot() {
        var scn = GetScenario();
        var onyx = scn.GetDSCard("onyx");

        BattleAgainst(scn, "destroyer", false);
        assertTrue(scn.IsActiveBattle());
        scn.DSExpectDecision("BATTLE_INITIATED");
        assertFalse(scn.DSCardActionAvailable(onyx));
    }

    @Test
    public void Onyx1CannotDeployAsReactWithoutImperialClassStarDestroyer() {
        var scn = GetScenario();
        var onyx = scn.GetDSCard("onyx");

        BattleAgainst(scn, "victory", true);
        scn.DSExpectDecision("BATTLE_INITIATED");
        assertFalse(scn.DSCardActionAvailable(onyx));
    }

    @Test
    public void Onyx1MayAddOnePilot() {
        var scn = GetScenario();
        var onyx = scn.GetDSCard("onyx");
        var jendon = scn.GetDSCard("jendon");
        var pilot = scn.GetDSCard("pilot");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), onyx);
        scn.BoardAsPilot(onyx, jendon);
        scn.MoveCardsToDSHand(pilot);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        scn.DSDeployCard(pilot);
        assertFalse(scn.DSHasCardChoiceAvailable(onyx));
    }

    @Test
    public void Onyx1MayHaveStarfighterCannonDeployedAboard() {
        var scn = GetScenario();
        //test1: Boosted TIE Cannon, which names another starfighter
        var onyx = scn.GetDSCard("onyx");
        var pilot = scn.GetDSCard("pilot");
        var boosted = scn.GetDSCard("boosted");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), onyx);
        scn.BoardAsPilot(onyx, pilot);
        scn.MoveCardsToDSHand(boosted);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(boosted);
        scn.DSChooseCard(onyx);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(onyx, boosted)); //test1
    }

    @Test
    public void Onyx1MayNotHaveCapitalStarshipCannonDeployedAboard() {
        var scn = GetScenario();
        var onyx = scn.GetDSCard("onyx");
        var pilot = scn.GetDSCard("pilot");
        var destroyer = scn.GetDSCard("destroyer");
        var ion = scn.GetDSCard("ion");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), onyx, destroyer);
        scn.BoardAsPilot(onyx, pilot);
        scn.MoveCardsToDSHand(ion);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(ion);
        assertTrue(scn.DSHasCardChoiceAvailable(destroyer));
        assertFalse(scn.DSHasCardChoiceAvailable(onyx));
    }

    @Test
    public void Onyx1ImmuneToAttritionLessThanFourWhenJendonPiloting() {
        var scn = GetScenario();
        var onyx = scn.GetDSCard("onyx");
        var jendon = scn.GetDSCard("jendon");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), onyx);
        scn.BoardAsPilot(onyx, jendon);
        assertEquals(4, ImmuneToAttritionLessThan(scn, onyx), scn.epsilon);
    }

    @Test
    public void Onyx1NotImmuneToAttritionWhenAnotherPilotAboard() {
        var scn = GetScenario();
        var onyx = scn.GetDSCard("onyx");
        var pilot = scn.GetDSCard("pilot");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), onyx);
        scn.BoardAsPilot(onyx, pilot);
        assertEquals(0, ImmuneToAttritionLessThan(scn, onyx), scn.epsilon);
    }
}
