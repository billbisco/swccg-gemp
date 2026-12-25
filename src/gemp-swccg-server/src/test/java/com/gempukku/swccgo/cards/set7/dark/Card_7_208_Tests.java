package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_208_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("droopy", "6_11");
                }},
                new HashMap<>() {{
                    put("sy", "7_208");
                    put("bib", "6_98");
                    put("jquille", "6_110");
                    put("trooper", "1_194");
                    put("box", "1_262");
                    put("box2", "1_262");
                    put("rystall", "7_200");
                    put("akrev", "7_164");
                    put("eisley", "1_295");
                    put("cantina", "1_290");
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
    public void SySnootlesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sy").getBlueprint();

        assertEquals("Sy Snootles", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.MUSICIAN);
        }});
        assertEquals(Species.PALOWICK, card.getSpecies());
    }

    @Test
    public void SySnootlesDeploysJQuilleOrBibFortunaFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var sy = scn.GetDSCard("sy");
        var bib = scn.GetDSCard("bib");
        var jquille = scn.GetDSCard("jquille");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        //test1: only J'Quille and Bib may be chosen; test2: deployed where Sy is present; test3: once
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, sy);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(10);
        scn.MoveCardsToTopOfDSReserveDeck(bib, jquille, trooper);
        scn.DSUseCardAction(sy, "Deploy card from Reserve Deck");
        assertEquals(2, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(bib);
        scn.PassAllResponses();
        assertAtLocation(dsSite, bib); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(sy)); //test3
    }

    private VirtualTableScenario LightSideDrainsAtMosEisley(boolean thirdMusician, boolean related) {
        var scn = GetScenario();
        scn.StartGame();
        var eisley = scn.GetDSCard("eisley");
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, scn.GetLSCard("han"));
        scn.MoveCardsToLocation(related ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("sy"), scn.GetDSCard("rystall"), scn.GetLSCard("droopy"));
        if (thirdMusician) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("akrev"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("box"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(eisley);
        scn.DSExpectDecision("");
        return scn;
    }

    @Test
    public void SySnootlesAllowsOmmniBoxToCancelForceDrainAtRelatedSiteWithThreeMusicians() {
        var scn = LightSideDrainsAtMosEisley(true, true);
        var box = scn.GetDSCard("box");
        int lost = scn.GetDSLostPileCount();
        assertTrue(scn.DSCardPlayAvailable(box));
        scn.DSPlayCard(box);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost, scn.GetDSLostPileCount());
        assertInZone(Zone.USED_PILE, box);
    }

    @Test
    public void SySnootlesDoesNotCancelForceDrainWithOnlyTwoMusiciansOfYourOwn() {
        var scn = LightSideDrainsAtMosEisley(false, true);
        var box = scn.GetDSCard("box");
        assertFalse(scn.DSCardPlayAvailable(box));
    }

    @Test
    public void SySnootlesDoesNotCancelForceDrainAtUnrelatedSite() {
        var scn = LightSideDrainsAtMosEisley(true, false);
        var box = scn.GetDSCard("box");
        assertFalse(scn.DSCardPlayAvailable(box));
    }

    @Test
    public void SySnootlesAllowsOmmniBoxToCancelOnlyOneForceDrainEachTurn() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var sy = scn.GetDSCard("sy");
        var box = scn.GetDSCard("box");
        var box2 = scn.GetDSCard("box2");
        var rystall = scn.GetDSCard("rystall");
        var akrev = scn.GetDSCard("akrev");
        var eisley = scn.GetDSCard("eisley");
        var cantina = scn.GetDSCard("cantina");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(eisley, han);
        scn.MoveCardsToLocation(cantina, leia);
        scn.MoveCardsToLocation(dsSite, sy, rystall, akrev);
        scn.MoveCardsToDSHand(box, box2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(eisley);
        scn.DSPlayCard(box);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSForceDrainAt(cantina);
        assertFalse(scn.DSCardPlayAvailable(box2));
    }
}
