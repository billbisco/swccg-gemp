package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Colonel Dyer */
public class Card_8_093_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hut", "8_71"); // Endor: Chief Chirpa's Hut
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("han", "1_11"); // Han Solo
                    put("dense", "8_72"); // Endor: Dense Forest
                    put("great", "8_74"); // Endor: Great Forest
                }},
                new HashMap<>() {{
                    put("bunker", "8_160"); // Endor: Bunker
                    put("forest", "8_161"); // Endor: Dark Forest
                    put("endor", "8_157"); // Endor
                    put("rumors", "8_127"); // Ominous Rumors
                    put("scout", "8_92"); // Biker Scout Trooper
                    put("trooper", "1_194"); // Stormtrooper
                    put("card", "8_93"); // Colonel Dyer
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ColonelDyerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Colonel Dyer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    /** Dyer and Luke at the Dark Forest; an [Endor] trooper and a Stormtrooper at the Bunker next to it. Luke starts a battle. */
    @Test
    public void ColonelDyerLetsEndorTroopersMoveHereAsAReact() {
        var scn = GetScenario();
        scn.StartGame();
        var forest = scn.GetDSCard("forest");
        var bunker = scn.GetDSCard("bunker");
        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(forest);
        assertTrue(scn.IsAdjacentTo(bunker, forest));
        scn.MoveCardsToLocation(forest, scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(bunker, scn.GetDSCard("scout"), scn.GetDSCard("trooper"));
        scn.EnsureDSForcePile(4);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(forest);
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("scout"));
        scn.PassAllResponses();
        assertAtLocation(forest, scn.GetDSCard("scout"));
        assertAtLocation(bunker, scn.GetDSCard("trooper"));
        assertTrue(scn.IsActiveBattle());
    }

    /** Light Side controls three Endor sites, which cancels Ominous Rumors; Dyer is at the Bunker or elsewhere. */
    private boolean RumorsStays(boolean atBunker) {
        var scn = GetScenario();
        scn.StartGame();
        for (String location : new String[] {"endor", "bunker", "forest"})
            scn.MoveLocationToTable(scn.GetDSCard(location));
        scn.MoveLocationToTable(scn.GetLSCard("dense"));
        scn.MoveLocationToTable(scn.GetLSCard("great"));
        scn.AttachCardsTo(scn.GetDSCard("endor"), scn.GetDSCard("rumors"));
        scn.MoveCardsToLocation(atBunker ? scn.GetDSCard("bunker") : scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSCard("great"), scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.IsAttachedTo(scn.GetDSCard("endor"), scn.GetDSCard("rumors"));
    }

    @Test
    public void ColonelDyerKeepsOminousRumorsFromBeingCanceledWhileAtBunker() {
        assertTrue(RumorsStays(true));
        assertFalse(RumorsStays(false));
    }

    /** The same while Dyer is at an Endor battleground site, but not at an Endor site that is no battleground. */
    @Test
    public void ColonelDyerKeepsOminousRumorsFromBeingCanceledWhileAtAnEndorBattlegroundSite() {
        for (boolean battleground : new boolean[] {true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var endor = scn.GetDSCard("endor");
            var forest = scn.GetDSCard("forest");
            var hut = scn.GetLSCard("hut");
            scn.MoveLocationToTable(endor);
            scn.MoveLocationToTable(forest);
            for (String location : new String[] {"hut", "dense", "great"})
                scn.MoveLocationToTable(scn.GetLSCard(location));
            assertTrue(Filters.battleground_site.accepts(scn.game(), forest));
            assertFalse(Filters.battleground_site.accepts(scn.game(), hut));
            scn.AttachCardsTo(endor, scn.GetDSCard("rumors"));
            scn.MoveCardsToLocation(battleground ? forest : hut, scn.GetDSCard("card"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.MoveCardsToLocation(battleground ? hut : forest, scn.GetLSCard("luke"));
            scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetLSCard("leia"));
            scn.MoveCardsToLocation(scn.GetLSCard("great"), scn.GetLSCard("han"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(battleground, scn.IsAttachedTo(endor, scn.GetDSCard("rumors")));
        }
    }
}
