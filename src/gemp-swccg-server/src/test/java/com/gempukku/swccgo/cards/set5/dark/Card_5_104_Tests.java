package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_5_104_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trashls", "1_125");
                }},
                new HashMap<>() {{
                    put("ugloste", "5_104");
                    put("ugnaught", "5_105");
                    put("ugnaught2", "5_105");
                    put("trooper", "1_194");
                    put("chamber", "5_166");
                    put("incinerator", "5_170");
                    put("crawler", "1_309");
                    put("junkheap", "2_149");
                    put("freezing", "5_114");
                    put("vader", "1_168");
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
    public void UglosteStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ugloste").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void UglostePowerPlusTwoAtTheFourSitesNamed() {
        var scn = GetScenario();
        //test1: 1 elsewhere
        //test2: 3 at Trash Compactor, Incinerator, Carbonite Chamber and Droid Junkheap
        var trashls = scn.GetLSCard("trashls");
        var ugloste = scn.GetDSCard("ugloste");
        var chamber = scn.GetDSCard("chamber");
        var incinerator = scn.GetDSCard("incinerator");
        var crawler = scn.GetDSCard("crawler");
        var junkheap = scn.GetDSCard("junkheap");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(trashls);
        scn.MoveLocationToTable(incinerator);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(site, crawler);
        scn.MoveLocationToTable(junkheap);
        scn.MoveCardsToLocation(site, ugloste);
        assertEquals(1, scn.GetPower(ugloste)); //test1
        for (var where : new PhysicalCardImpl[]{trashls, incinerator, chamber, junkheap}) {
            scn.MoveCardsToLocation(where, ugloste);
            assertEquals(3, scn.GetPower(ugloste)); //test2
        }
    }

    @Test
    public void UglosteFunctionsAsALeaderWhenPresentWithAnotherUgnaught() {
        var scn = GetScenario();
        //test1: not alone or with other characters
        var ugloste = scn.GetDSCard("ugloste");
        var ugnaught = scn.GetDSCard("ugnaught");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(site, ugloste, trooper);
        scn.MoveCardsToLocation(chasm, ugnaught);
        assertFalse(q.hasKeyword(scn.gameState(), ugloste, Keyword.LEADER)); //test1
        scn.MoveCardsToLocation(site, ugnaught);
        assertTrue(q.hasKeyword(scn.gameState(), ugloste, Keyword.LEADER));
        assertFalse(q.hasKeyword(scn.gameState(), ugnaught, Keyword.LEADER));
    }

    @Test
    public void UglosteMakesOtherUgnaughtsPresentForfeitPlusTwo() {
        var scn = GetScenario();
        //test1: not himself, a stormtrooper or an Ugnaught elsewhere
        var ugloste = scn.GetDSCard("ugloste");
        var ugnaught = scn.GetDSCard("ugnaught");
        var ugnaught2 = scn.GetDSCard("ugnaught2");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, ugloste, ugnaught, trooper);
        scn.MoveCardsToLocation(chasm, ugnaught2);
        assertEquals(2 + 2, scn.GetForfeit(ugnaught));
        assertEquals(3, scn.GetForfeit(ugloste)); //test1
        assertEquals(2, scn.GetForfeit(trooper));
        assertEquals(2, scn.GetForfeit(ugnaught2));
    }

    /** Dark Side attempts to 'freeze' Luke (ability 4) at the Carbonite Chamber with one Ugnaught there and draws a 7, +2 for controlling the site (more than 10 is needed). */
    private void DSFreezesLuke(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var ugnaught = scn.GetDSCard("ugnaught");
        var chamber = scn.GetDSCard("chamber");
        var freezing = scn.GetDSCard("freezing");
        var vader = scn.GetDSCard("vader");
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, freezing);
        scn.MoveCardsToLocation(chamber, vader, ugnaught);
        scn.CaptureCardWith(vader, luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(freezing);
        scn.DSChooseCard(luke);
        scn.PassAllResponsesUntil("");
    }

    @Test
    public void UglosteDoublesBonusOfOtherUgnaughtsPresentToCarbonFreezingDestiny() {
        var scn = GetScenario();
        //test1: 7 + 2 + 2
        var luke = scn.GetLSCard("luke");
        var ugloste = scn.GetDSCard("ugloste");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, ugloste);
        DSFreezesLuke(scn);
        assertTrue(luke.isFrozen()); //test1
    }

    @Test
    public void UglosteUgnaughtsBonusToCarbonFreezingDestinyIsNotDoubledWithoutHim() {
        var scn = GetScenario();
        //test1: 7 + 2 + 1
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        DSFreezesLuke(scn);
        assertFalse(luke.isFrozen()); //test1
    }
}
