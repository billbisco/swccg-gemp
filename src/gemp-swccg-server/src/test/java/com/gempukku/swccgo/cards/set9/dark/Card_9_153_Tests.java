package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Black 11 */
public class Card_9_153_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corvette", "1_140"); // Corellian Corvette
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("blackEleven", "9_153");
                    put("deathstar", "2_143"); // Death Star
                    put("bespin", "5_164"); // Bespin
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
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
    public void BlackElevenStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("blackEleven").getBlueprint();
        
        assertEquals("Black 11", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(ModelType.TIE_LN, card.getModelTypes().iterator().next());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    @Test
    public void BlackElevenDeploysMinusOneToMobileSystemsOnly() {
        var scn = GetScenario();
        var blackEleven = scn.GetDSCard("blackEleven");
        var deathstar = scn.GetDSCard("deathstar");
        var bespin = scn.GetDSCard("bespin");
        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToDSHand(blackEleven);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.DrainDSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(blackEleven);
        assertTrue(scn.DSHasCardChoiceAvailable(deathstar));
        assertTrue(scn.DSHasCardChoiceNotAvailable(bespin));
        scn.DSChooseCard(deathstar);
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void BlackElevenPermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        var blackEleven = scn.GetDSCard("blackEleven");
        var bespin = scn.GetDSCard("bespin");
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, blackEleven);
        assertEquals(2, scn.GetDSAbilityAtLocation(bespin));
    }

    /** Black 11 (power 1) and a Star Destroyer battle a Corellian Corvette. */
    private void Battles(VirtualTableScenario scn, PhysicalCardImpl pilot) {
        var corvette = scn.GetLSCard("corvette");
        var blackEleven = scn.GetDSCard("blackEleven");
        var bespin = scn.GetDSCard("bespin");
        var destroyer = scn.GetDSCard("destroyer");
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, blackEleven, destroyer, corvette);
        scn.BoardAsPilot(destroyer, pilot);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(bespin);
        scn.SkipToPowerSegment();
        scn.PassPowerSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw");
        scn.DSChooseNo();
    }

    @Test
    public void BlackElevenWithVaderInBattleMayDrawDestinyAndSubtractItFromOpponentsTotalPower() {
        var scn = GetScenario();
        var blackEleven = scn.GetDSCard("blackEleven");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        Battles(scn, vader);
        while (!scn.DSDecisionAvailable("Optional responses") || !scn.DSCardActionAvailable(blackEleven)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PrepareDSDestiny(3);
        int power = scn.GetLSTotalPower();
        scn.DSUseCardAction(blackEleven);
        while (scn.GetLSTotalPower() == power) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(power - 3, scn.GetLSTotalPower());
    }

    @Test
    public void BlackElevenMayNotDrawDestinyWithoutVaderInBattle() {
        var scn = GetScenario();
        var blackEleven = scn.GetDSCard("blackEleven");
        var motti = scn.GetDSCard("motti");
        scn.StartGame();
        Battles(scn, motti);
        while (!(scn.AwaitingLSBattleDamagePayment() || scn.AwaitingLSAttritionPayment())) {
            assertFalse(scn.DSDecisionAvailable("Optional responses") && scn.DSCardActionAvailable(blackEleven));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
