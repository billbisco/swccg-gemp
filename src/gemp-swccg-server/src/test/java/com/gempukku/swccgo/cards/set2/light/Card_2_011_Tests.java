package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ickabel", "2_11");
                    put("figrin", "1_9");
                    put("doikk", "2_7");
                    put("luke", "1_19");
                    put("camp", "1_131");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("canyon", "1_293");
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
    public void IckabelGontStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ickabel").getBlueprint();

        assertEquals("Ickabel G'ont", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.BITH, card.getSpecies());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.ICKABEL_GONT); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
    }

    private void Drain(VirtualTableScenario scn, PhysicalCardImpl site, int expectedForce) {
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(site, vader);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        assertEquals(force - expectedForce, scn.GetDSForcePileCount());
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
    public void IckabelGontOpponentUsesForceForEachOtherMusicianPresentToForceDrainAtAdjacentSite() {
        var scn = GetScenario();
        //test1: two other musicians; Luke is not one
        var ickabel = scn.GetLSCard("ickabel");
        var figrin = scn.GetLSCard("figrin");
        var doikk = scn.GetLSCard("doikk");
        var luke = scn.GetLSCard("luke");
        var camp = scn.GetLSCard("camp");
        var canyon = scn.GetDSCard("canyon");

        PutSitesOnTable(scn);
        scn.MoveCardsToLocation(camp, ickabel, figrin, doikk, luke);
        Drain(scn, canyon, 2); //test1
    }

    @Test
    public void IckabelGontOpponentUsesNoForceWithoutOtherMusicians() {
        var scn = GetScenario();
        var ickabel = scn.GetLSCard("ickabel");
        var luke = scn.GetLSCard("luke");
        var camp = scn.GetLSCard("camp");
        var canyon = scn.GetDSCard("canyon");

        PutSitesOnTable(scn);
        scn.MoveCardsToLocation(camp, ickabel, luke);
        Drain(scn, canyon, 0);
    }

    @Test
    public void IckabelGontOpponentUsesNoForceToForceDrainAtSiteThatIsNotAdjacent() {
        var scn = GetScenario();
        var ickabel = scn.GetLSCard("ickabel");
        var figrin = scn.GetLSCard("figrin");
        var camp = scn.GetLSCard("camp");

        PutSitesOnTable(scn);
        scn.MoveCardsToLocation(camp, ickabel, figrin);
        Drain(scn, scn.GetLSStartingLocation(), 0);
    }
}
