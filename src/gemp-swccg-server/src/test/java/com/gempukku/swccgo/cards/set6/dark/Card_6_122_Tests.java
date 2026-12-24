package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_122_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("crumb", "6_122");
                    put("vader", "1_168");
                    put("dune", "1_293");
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
    public void SalaciousCrumbStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("crumb").getBlueprint();

        assertEquals("Salacious Crumb", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.KOWAKIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SalaciousCrumbOpponentMayInitiateBattleAtSameSiteForFree() {
        var scn = GetScenario();
        //test1: with no Force, only there
        var luke = scn.GetLSCard("luke");
        var obi = scn.GetLSCard("obi");
        var crumb = scn.GetDSCard("crumb");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, crumb, luke);
        scn.MoveCardsToLocation(lsLocation, vader, obi);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(dsLocation)); //test1
        assertFalse(scn.LSCanInitiateBattle(lsLocation));
    }

    @Test
    public void SalaciousCrumbYouDoNotInitiateBattleForFree() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var crumb = scn.GetDSCard("crumb");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, crumb, luke);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSInitiateBattle(dsLocation);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    /** Light Side battles at the Marketplace and draws the destiny. */
    private void BattleAndDrawDestiny(VirtualTableScenario scn, int destiny) {
        var luke = scn.GetLSCard("luke");
        var obi = scn.GetLSCard("obi");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, luke, obi, scn.GetDSFiller(1));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsLocation);
        scn.PassAllResponses();
        scn.PrepareLSDestiny(destiny);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
    }

    @Test
    public void SalaciousCrumbOpponentMustUseOneForceForEvenBattleDestinyAtSameSite() {
        var scn = GetScenario();
        var crumb = scn.GetDSCard("crumb");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, crumb);
        BattleAndDrawDestiny(scn, 4);
        int force = scn.GetLSForcePileCount();
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSDestiny(4).getZone() != Zone.LOST_PILE && scn.GetLSDestiny(4).getZone() != Zone.TOP_OF_LOST_PILE);
    }

    @Test
    public void SalaciousCrumbOddBattleDestinyOfOpponentAtAdjacentSiteIsLost() {
        var scn = GetScenario();
        var crumb = scn.GetDSCard("crumb");
        var dune = scn.GetDSCard("dune");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(dune, crumb);
        assertTrue(scn.IsAdjacentTo(dune, dsLocation));
        BattleAndDrawDestiny(scn, 5);
        int force = scn.GetLSForcePileCount();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSDestiny(5));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void SalaciousCrumbDoesNotAffectBattleDestinyElsewhere() {
        var scn = GetScenario();
        var crumb = scn.GetDSCard("crumb");

        scn.StartGame();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(lsLocation, crumb);
        BattleAndDrawDestiny(scn, 5);
        scn.PassAllResponses();
        assertTrue(scn.GetLSDestiny(5).getZone() != Zone.LOST_PILE && scn.GetLSDestiny(5).getZone() != Zone.TOP_OF_LOST_PILE);
    }
}
