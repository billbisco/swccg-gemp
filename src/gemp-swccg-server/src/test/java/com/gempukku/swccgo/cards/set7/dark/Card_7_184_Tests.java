package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_184_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("operative", "7_184");
                    put("prison", "1113_22");
                    put("dock", "1113_20");
                    put("facility", "1113_21");
                    put("evazan", "1_172");
                    put("desert", "1_293");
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
    public void KesselOperativeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("operative").getBlueprint();

        assertEquals("Kessel Operative", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MERCENARY);
            add(Keyword.OPERATIVE);
        }});
    }

    private float ForceDrainAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, scn.DS);
    }

    @Test
    public void KesselOperativeAddsOneToYourForceDrainsAtKesselSiteOnly() {
        var scn = GetScenario();
        //test1: at a site on another planet nothing is added
        //test2: at a Kessel site +1 there
        //test3: not at another Kessel site
        var operative = scn.GetDSCard("operative");
        var prison = scn.GetDSCard("prison");
        var facility = scn.GetDSCard("facility");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(prison);
        scn.MoveLocationToTable(facility);
        scn.MoveCardsToLocation(prison, scn.GetDSFiller(1));
        scn.MoveCardsToLocation(facility, scn.GetDSFiller(2));
        scn.MoveCardsToLocation(dsLocation, operative);
        float before = ForceDrainAt(scn, prison);
        float other = ForceDrainAt(scn, facility);
        float home = ForceDrainAt(scn, dsLocation);
        assertEquals(1, home, scn.epsilon); //test1
        scn.MoveCardsToLocation(prison, operative);
        assertEquals(before + 1, ForceDrainAt(scn, prison), scn.epsilon); //test2
        assertEquals(other, ForceDrainAt(scn, facility), scn.epsilon); //test3
    }

    @Test
    public void KesselOperativeHasPowerPlusOneAtKesselSiteOrPlusTwoWithYourSmugglerOnKessel() {
        var scn = GetScenario();
        //test1: +1 at a Kessel site only
        //test2: a smuggler on another planet changes nothing
        //test3: +2 while one is on Kessel
        var operative = scn.GetDSCard("operative");
        var prison = scn.GetDSCard("prison");
        var facility = scn.GetDSCard("facility");
        var evazan = scn.GetDSCard("evazan");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(prison);
        scn.MoveLocationToTable(facility);
        scn.MoveCardsToLocation(dsLocation, operative, evazan);
        assertEquals(1, scn.GetPower(operative)); //test1
        scn.MoveCardsToLocation(prison, operative);
        assertEquals(2, scn.GetPower(operative)); //test2
        scn.MoveCardsToLocation(facility, evazan);
        assertEquals(3, scn.GetPower(operative)); //test3
    }

    @Test
    public void KesselOperativeDeploysSiteToKesselFromReserveDeckOnceDuringEachOfYourDeployPhases() {
        var scn = GetScenario();
        //test1: only a site that can go to Kessel
        //test2: once this phase
        //test3: again next turn
        var operative = scn.GetDSCard("operative");
        var prison = scn.GetDSCard("prison");
        var dock = scn.GetDSCard("dock");
        var desert = scn.GetDSCard("desert");

        scn.StartGame();
        scn.MoveLocationToTable(prison);
        scn.MoveCardsToLocation(prison, operative);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(dock, desert);
        scn.DSUseCardAction(operative);
        assertEquals(2, scn.DSGetSelectableCount()); //test1: Docking Bay and Extraction Facility
        scn.DSChooseCard(dock);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, dock);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(operative)); //test2
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(operative)); //test3
    }

    @Test
    public void KesselOperativeMayNotDeploySiteFromReserveDeckAwayFromKessel() {
        var scn = GetScenario();
        var operative = scn.GetDSCard("operative");
        var prison = scn.GetDSCard("prison");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(prison);
        scn.MoveCardsToLocation(dsLocation, operative);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(operative));
    }
}
