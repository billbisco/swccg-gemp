package com.gempukku.swccgo.cards.set112.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Power Of The Hutt */
public class Card_112_017_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("powerOfTheHutt", "112_17");
                    put("trooper", "1_194"); // Stormtrooper
                    put("boelo", "7_168"); // Boelo
                    put("bib", "6_98"); // Bib
                    put("ephant", "6_101"); // Ephant Mon
                    put("barge", "6_172"); // Jabba's Sail Barge
                    put("cruiser", "7_304"); // Jabbas Space Cruiser
                    put("influence", "112_11"); // Hutt Influence
                    put("klaatu", "6_112"); // Klaatu
                    put("vader", "1_168"); // Darth Vader
                    put("palace", "6_162"); // Audience Chamber
                    put("tatooine", "1_289"); // Tatooine
                    put("bay", "1_291"); // Docking Bay 94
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
    public void PowerOfTheHuttStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("powerOfTheHutt").getBlueprint();
        
        assertEquals("Power Of The Hutt", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JPSD, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void PowerOfTheHuttDeploysOneOfTheListedCardsFromReserveDeckOnceDuringEachOfYourTurns() {
        var scn = GetScenario();
        //test1: only the six listed cards
        //test2: once per turn
        var powerOfTheHutt = scn.GetDSCard("powerOfTheHutt");
        var boelo = scn.GetDSCard("boelo");
        var bib = scn.GetDSCard("bib");
        var ephant = scn.GetDSCard("ephant");
        var barge = scn.GetDSCard("barge");
        var cruiser = scn.GetDSCard("cruiser");
        var influence = scn.GetDSCard("influence");
        var bay = scn.GetDSCard("bay");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(powerOfTheHutt);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
        scn.MoveCardsToTopOfDSReserveDeck(boelo, bib, ephant, barge, cruiser, influence);
        scn.MoveLocationToTable(bay);
        scn.DSUseCardAction(powerOfTheHutt);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(boelo, bib, ephant, barge, cruiser, influence)); //test1
        assertEquals(6, scn.DSGetSelectableCount());
        scn.DSChooseCard(influence);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, influence);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(powerOfTheHutt)); //test2
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(powerOfTheHutt));
    }

    @Test
    public void PowerOfTheHuttYourAliensAboardJabbasSailBargeAreImmuneToAttritionLessThanSix() {
        var scn = GetScenario();
        //test1: aboard
        //test2: not a non-alien, not an alien elsewhere
        var powerOfTheHutt = scn.GetDSCard("powerOfTheHutt");
        var trooper = scn.GetDSCard("trooper");
        var boelo = scn.GetDSCard("boelo");
        var barge = scn.GetDSCard("barge");
        var klaatu = scn.GetDSCard("klaatu");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(powerOfTheHutt);
        scn.MoveCardsToLocation(dstart, barge, boelo);
        scn.BoardAsPassenger(barge, klaatu, trooper);
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), klaatu), scn.epsilon); //test1
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), boelo), scn.epsilon); //test2
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), trooper), scn.epsilon);
    }
}
