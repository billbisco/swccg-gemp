package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("arcona", "2_1");
                    put("jawa", "1_12");
                    put("jawa2", "1_12");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("camp", "1_131");
                }},
                new HashMap<>() {{
                    put("ghana", "11_57");
                    put("vader", "1_168");
                    put("canyon", "1_293");
                    put("dsjawa", "1_182");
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
    public void GhanaGleemortStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ghana").getBlueprint();

        assertEquals("Ghana Gleemort", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.GAMORREAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.TATOOINE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Generation(VirtualTableScenario scn) {
        var canyon = scn.GetDSCard("canyon");
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), canyon, scn.DS);
    }

    private void PutSitesOnTable(VirtualTableScenario scn) {
        var camp = scn.GetLSCard("camp");
        var canyon = scn.GetDSCard("canyon");
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveLocationToTable(canyon);
        assertTrue(scn.IsAdjacentTo(camp, canyon));
    }

    @Test
    public void GhanaGleemortAddsToYourForceGenerationForEachOfOpponentsAliensAtSameAndAdjacentSites() {
        var scn = GetScenario();
        //test1: none
        //test2: at the same site
        //test3: at an adjacent site
        //test4: not a Rebel, your own alien, or an alien elsewhere
        var arcona = scn.GetLSCard("arcona");
        var jawa = scn.GetLSCard("jawa");
        var jawa2 = scn.GetLSCard("jawa2");
        var luke = scn.GetLSCard("luke");
        var camp = scn.GetLSCard("camp");
        var ghana = scn.GetDSCard("ghana");
        var canyon = scn.GetDSCard("canyon");
        var dsjawa = scn.GetDSCard("dsjawa");

        PutSitesOnTable(scn);
        float printed = Generation(scn);
        scn.MoveCardsToLocation(canyon, ghana);
        assertEquals(printed, Generation(scn), scn.epsilon); //test1
        scn.MoveCardsToLocation(canyon, jawa);
        assertEquals(printed + 1, Generation(scn), scn.epsilon); //test2
        scn.MoveCardsToLocation(camp, arcona);
        assertEquals(printed + 2, Generation(scn), scn.epsilon); //test3
        scn.MoveCardsToLocation(canyon, luke, dsjawa);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jawa2);
        assertEquals(printed + 2, Generation(scn), scn.epsilon); //test4
    }

    @Test
    public void GhanaGleemortLosesOneForceToCancelForceDrainAtAdjacentSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var camp = scn.GetLSCard("camp");
        var ghana = scn.GetDSCard("ghana");
        var canyon = scn.GetDSCard("canyon");

        PutSitesOnTable(scn);
        scn.MoveCardsToLocation(canyon, ghana);
        scn.MoveCardsToLocation(camp, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(camp);
        scn.DSUseCardAction(ghana, "Cancel Force drain");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertFalse(scn.IsActiveForceDrain());
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void GhanaGleemortCannotCancelForceDrainAtSiteThatIsNotAdjacent() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var ghana = scn.GetDSCard("ghana");
        var canyon = scn.GetDSCard("canyon");

        PutSitesOnTable(scn);
        scn.MoveCardsToLocation(canyon, ghana);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(ghana));
        scn.PassAllResponses();
        assertTrue(scn.GetForceDrainTotal() > 0);
    }
}
