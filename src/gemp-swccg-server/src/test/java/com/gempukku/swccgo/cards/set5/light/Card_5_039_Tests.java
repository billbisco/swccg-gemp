package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sabacc", "5_39");
                    put("smuggler", "2_6");
                    put("gambler", "1_9");
                    put("thief", "1_14");
                    put("other", "1_28");
                    put("lando", "5_5");
                    put("vane", "5_30");
                    put("location", "5_80");
                    put("four", "1_71");
                    put("five", "2_53");
                }},
                new HashMap<>() {{
                    put("ugnaught", "5_105");
                    put("five2", "1_318");
                    put("starfighter", "1_304");
                    put("weapon", "1_317");
                    put("device", "1_201");
                    put("one", "1_194");
                    put("two", "1_196");
                    put("opponentsGambler", "5_99");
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
    public void CloudCitySabaccStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sabacc").getBlueprint();

        assertEquals("Cloud City Sabacc", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The given character plays sabacc against an unseen adversary; each player draws two cards. */
    private void PlaySabacc(VirtualTableScenario scn, PhysicalCardImpl player, PhysicalCardImpl yours1, PhysicalCardImpl yours2, PhysicalCardImpl theirs1, PhysicalCardImpl theirs2) {
        var sabacc = scn.GetLSCard("sabacc");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), player);
        scn.MoveCardsToLSHand(sabacc);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(yours1, yours2);
        scn.MoveCardsToTopOfDSReserveDeck(theirs1, theirs2);
        scn.LSPlayCard(sabacc);
        scn.LSChooseCard(player);
        scn.PassAllResponses();
        DeclineMoreCards(scn);
    }

    /** Nobody draws another sabacc card. */
    private void DeclineMoreCards(VirtualTableScenario scn) {
        scn.DSExpectDecision("Do you want to draw another sabacc card?");
        scn.DSChooseNo();
        scn.LSExpectDecision("Do you want to draw another sabacc card?");
        scn.LSChooseNo();
    }

    @Test
    public void CloudCitySabaccWinnerTakesStarfighterFromLosersHandAsStakes() {
        var scn = GetScenario();
        //test1: 4 + 5 beats 3
        //test2: only the starfighter is among the stakes, and it goes to the winner's Used Pile
        //test3: Used Interrupt
        var sabacc = scn.GetLSCard("sabacc");
        var smuggler = scn.GetLSCard("smuggler");
        var four = scn.GetLSCard("four");
        var five = scn.GetLSCard("five");
        var starfighter = scn.GetDSCard("starfighter");
        var two = scn.GetDSCard("two");

        PlaySabacc(scn, smuggler, four, five, starfighter, two);
        assertEquals(9, scn.GetLSSabaccTotal()); //test1
        assertEquals(3, scn.GetDSSabaccTotal());
        scn.PassAllResponses();
        scn.LSChooseCard(four);
        scn.PassAllResponses();
        assertEquals(scn.LS, starfighter.getOwner()); //test2
        assertTrue(scn.GetLSUsedPile().contains(starfighter));
        assertTrue(scn.GetDSUsedPile().contains(two));
        assertTrue(scn.GetLSUsedPile().contains(sabacc)); //test3
    }

    @Test
    public void CloudCitySabaccWinnerMayTakeWeaponOrDeviceAsStakes() {
        var scn = GetScenario();
        var smuggler = scn.GetLSCard("smuggler");
        var four = scn.GetLSCard("four");
        var five = scn.GetLSCard("five");
        var weapon = scn.GetDSCard("weapon");
        var device = scn.GetDSCard("device");

        PlaySabacc(scn, smuggler, four, five, weapon, device);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(weapon, device));
    }

    @Test
    public void CloudCitySabaccWinnerMakesAnyCardLostWhenLoserHasNoStakes() {
        var scn = GetScenario();
        var smuggler = scn.GetLSCard("smuggler");
        var four = scn.GetLSCard("four");
        var five = scn.GetLSCard("five");
        var one = scn.GetDSCard("one");
        var two = scn.GetDSCard("two");

        PlaySabacc(scn, smuggler, four, five, one, two);
        scn.PassAllResponses();
        scn.LSChooseCard(two);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, two);
        assertEquals(scn.DS, two.getOwner());
    }

    @Test
    public void CloudCitySabaccLandoIsWildCardFromOneToSix() {
        var scn = GetScenario();
        //test1: 1 to 6
        //test2: 5 + 6
        var smuggler = scn.GetLSCard("smuggler");
        var lando = scn.GetLSCard("lando");
        var five = scn.GetLSCard("five");
        var one = scn.GetDSCard("one");
        var two = scn.GetDSCard("two");

        PlaySabacc(scn, smuggler, lando, five, one, two);
        scn.LSChooseCard(lando);
        scn.LSExpectDecision("Choose wild card value");
        assertEquals(1, scn.LSGetChoiceMin()); //test1
        assertEquals(6, scn.LSGetChoiceMax());
        scn.LSDecided(6);
        assertEquals(11, scn.GetLSSabaccTotal()); //test2
    }

    @Test
    public void CloudCitySabaccWeatherVaneIsWildCardFromOneToSix() {
        var scn = GetScenario();
        var smuggler = scn.GetLSCard("smuggler");
        var vane = scn.GetLSCard("vane");
        var five = scn.GetLSCard("five");
        var one = scn.GetDSCard("one");
        var two = scn.GetDSCard("two");

        PlaySabacc(scn, smuggler, vane, five, one, two);
        scn.LSChooseCard(vane);
        scn.LSExpectDecision("Choose wild card value");
        assertEquals(1, scn.LSGetChoiceMin());
        assertEquals(6, scn.LSGetChoiceMax());
    }

    @Test
    public void CloudCitySabaccLocationIsCloneCard() {
        var scn = GetScenario();
        //test1: it takes the value of the other card, 5
        var smuggler = scn.GetLSCard("smuggler");
        var location = scn.GetLSCard("location");
        var five = scn.GetLSCard("five");
        var one = scn.GetDSCard("one");
        var two = scn.GetDSCard("two");

        PlaySabacc(scn, smuggler, location, five, one, two);
        scn.LSChooseCard(location);
        scn.LSChooseCard(five);
        assertEquals(10, scn.GetLSSabaccTotal()); //test1
    }

    @Test
    public void CloudCitySabaccUgnaughtIsCloneCard() {
        var scn = GetScenario();
        //test1: 5 + 5, not its destiny of 3
        var smuggler = scn.GetLSCard("smuggler");
        var four = scn.GetLSCard("four");
        var five = scn.GetLSCard("five");
        var ugnaught = scn.GetDSCard("ugnaught");
        var five2 = scn.GetDSCard("five2");

        PlaySabacc(scn, smuggler, four, five, ugnaught, five2);
        scn.DSChooseCard(ugnaught);
        scn.DSChooseCard(five2);
        assertEquals(10, scn.GetDSSabaccTotal()); //test1
    }

    @Test
    public void CloudCitySabaccGamblerMayUseCloneCardAsZero() {
        var scn = GetScenario();
        var gambler = scn.GetLSCard("gambler");
        var location = scn.GetLSCard("location");
        var five = scn.GetLSCard("five");
        var one = scn.GetDSCard("one");
        var two = scn.GetDSCard("two");

        PlaySabacc(scn, gambler, location, five, one, two);
        scn.LSChooseCard(location);
        scn.LSExpectDecision("as the clone card value?");
        scn.LSChooseYes();
        assertEquals(5, scn.GetLSSabaccTotal());
    }

    @Test
    public void CloudCitySabaccRequiresYourGamblerThiefOrSmugglerOnCloudCity() {
        var scn = GetScenario();
        //test1: your smuggler on Tatooine, another character of yours and the opponent's gambler on Cloud City
        var sabacc = scn.GetLSCard("sabacc");
        var smuggler = scn.GetLSCard("smuggler");
        var other = scn.GetLSCard("other");
        var opponentsGambler = scn.GetDSCard("opponentsGambler");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), smuggler);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), other, opponentsGambler);
        scn.MoveCardsToLSHand(sabacc);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(sabacc)); //test1
    }

    @Test
    public void CloudCitySabaccMayBePlayedWithThiefOnCloudCity() {
        var scn = GetScenario();
        var sabacc = scn.GetLSCard("sabacc");
        var thief = scn.GetLSCard("thief");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), thief);
        scn.MoveCardsToLSHand(sabacc);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(sabacc));
    }

    @Test
    public void CloudCitySabaccOpponentMayChooseTheirCharacterToPlay() {
        var scn = GetScenario();
        var sabacc = scn.GetLSCard("sabacc");
        var smuggler = scn.GetLSCard("smuggler");
        var opponentsGambler = scn.GetDSCard("opponentsGambler");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), smuggler, opponentsGambler);
        scn.MoveCardsToLSHand(sabacc);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(sabacc);
        scn.LSChooseCard(smuggler);
        assertTrue(scn.DSHasCardChoiceAvailable(opponentsGambler));
    }
}
