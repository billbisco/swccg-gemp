package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Jawa */
public class Card_12_108_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("jawa", "12_108");
                    put("jawa2", "1_182"); // Jawa
                    put("cantina", "1_290"); // Cantina
                    put("street", "12_177"); // Tatooine: Mos Espa Docking Bay
                    put("storm", "1_194"); // Stormtrooper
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
    public void JawaCoruscantDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("jawa").getBlueprint();
        
        assertEquals("Jawa", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        assertEquals(Species.JAWA, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.ALIEN);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void JawaCoruscantDarkDeploysOnlyOnTatooineForOneForceFromEachPlayersForcePile() {
        var scn = GetScenario();
        var jawa = scn.GetDSCard("jawa");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(jawa);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int dark = scn.GetDSForcePileCount();
        int light = scn.GetLSForcePileCount();
        scn.DSDeployCard(jawa);
        assertTrue(scn.DSHasCardChoiceAvailable(dstart));
        assertTrue(scn.DSHasCardChoiceNotAvailable(lstart));
        scn.DSChooseCard(dstart);
        scn.PassAllResponses();
        assertAtLocation(dstart, jawa);
        assertEquals(dark - 1, scn.GetDSForcePileCount());
        assertEquals(light - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void JawaCoruscantDarkPowerPlusOneOnTatooine() {
        var scn = GetScenario();
        var jawa = scn.GetDSCard("jawa");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, jawa);
        assertEquals(1 + 1, scn.GetPower(jawa));
        scn.MoveCardsToLocation(lstart, jawa);
        assertEquals(1, scn.GetPower(jawa));
    }

    /** Luke Force drains at the Cantina, next to the Marketplace where the Jawa is. */
    private void LightSideForceDrainsAtAdjacentSite(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var cantina = scn.GetDSCard("cantina");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        assertTrue(scn.IsAdjacentTo(cantina, dstart));
        scn.MoveCardsToLocation(cantina, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.LSForceDrainAt(cantina);
    }

    @Test
    public void JawaCoruscantDarkWithAnotherJawaReducesForceDrainAtAdjacentSiteForTwoForce() {
        var scn = GetScenario();
        var jawa = scn.GetDSCard("jawa");
        var jawa2 = scn.GetDSCard("jawa2");
        var cantina = scn.GetDSCard("cantina");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, jawa, jawa2);
        LightSideForceDrainsAtAdjacentSite(scn);
        int force = scn.GetDSForcePileCount();
        while (scn.DSGetDecision() == null) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSUseCardAction(jawa, "Reduce");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertEquals(scn.GetDSIconsOnLocation(cantina) - 1, scn.GetForceDrainTotal());
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void JawaCoruscantDarkDoesNotReduceForceDrainWithoutAnotherJawa() {
        var scn = GetScenario();
        var jawa = scn.GetDSCard("jawa");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, jawa, storm);
        LightSideForceDrainsAtAdjacentSite(scn);
        while (!scn.AwaitingDSForceLossPayment()) {
            assertFalse(scn.DSGetDecision() != null && scn.DSCardActionAvailable(jawa));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
