package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Wuher */
public class Card_1_198_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("r2", "1_24"); // R2-X2 (Artoo-Extoo)
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("wuher", "1_198");
                    put("cantina", "1_290"); // Cantina
                    put("storm", "1_194"); // Stormtrooper
                    put("rifle", "1_312"); // Blaster Rifle
                    put("mark", "1_194"); // Stormtrooper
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
    public void WuherStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wuher").getBlueprint();
        
        assertEquals("Wuher", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void WuherAtTheStartOfYourControlPhaseAllWeaponsAndDroidsAtSameSiteAreLost() {
        var scn = GetScenario();
        //test1: nothing before that
        //test2: both sides' weapons and droids, not the characters, not the ones elsewhere
        var luke = scn.GetLSCard("luke");
        var r2 = scn.GetLSCard("r2");
        var blaster = scn.GetLSCard("blaster");
        var wuher = scn.GetDSCard("wuher");
        var storm = scn.GetDSCard("storm");
        var rifle = scn.GetDSCard("rifle");
        var mark = scn.GetDSCard("mark");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToLocation(lstart, mark);
        scn.AttachCardsTo(mark, rifle);
        scn.MoveCardsToLocation(dstart, wuher, luke, r2, storm);
        scn.AttachCardsTo(luke, blaster);
        scn.SkipToLSTurn(Phase.DRAW);
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertAtLocation(dstart, r2); //test1
        assertTrue(scn.IsAttachedTo(luke, blaster));
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.DSPass();
        scn.DSChooseYes();
        scn.LSPass();
        scn.PassAllResponses();
        scn.DSChooseCard(r2);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, r2, blaster); //test2
        assertAtLocation(dstart, luke, storm);
        assertTrue(scn.IsAttachedTo(mark, rifle));
    }

    @Test
    public void WuherInTheCantinaWeaponsAndDroidsAreImmediatelyLost() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var r2 = scn.GetLSCard("r2");
        var blaster = scn.GetLSCard("blaster");
        var wuher = scn.GetDSCard("wuher");
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, wuher, luke);
        scn.MoveCardsToLSHand(r2, blaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(r2);
        scn.LSChooseCard(cantina);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, r2);
    }
}
