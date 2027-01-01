package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_134_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("starfighter", "1_147");
                    put("weapon", "1_152");
                    put("device", "1_35");
                    put("one", "1_28");
                    put("two", "3_16");
                    put("opponentsGambler", "5_5");
                }},
                new HashMap<>() {{
                    put("sabacc", "5_134");
                    put("smuggler", "2_82");
                    put("gambler", "6_127");
                    put("thief", "1_195");
                    put("other", "1_194");
                    put("lando", "5_99");
                    put("vane", "5_127");
                    put("location", "7_269");
                    put("four", "1_234");
                    put("five", "1_318");
                    put("ugnaught", "5_105");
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
        var card = scn.GetDSCard("sabacc").getBlueprint();

        assertEquals("Cloud City Sabacc", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
        var sabacc = scn.GetDSCard("sabacc");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), player);
        scn.MoveCardsToDSHand(sabacc);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(yours1, yours2);
        scn.MoveCardsToTopOfLSReserveDeck(theirs1, theirs2);
        scn.DSPlayCard(sabacc);
        scn.DSChooseCard(player);
        scn.PassAllResponses();
        DeclineMoreCards(scn);
    }

    /** Nobody draws another sabacc card. */
    private void DeclineMoreCards(VirtualTableScenario scn) {
        scn.LSExpectDecision("Do you want to draw another sabacc card?");
        scn.LSChooseNo();
        scn.DSExpectDecision("Do you want to draw another sabacc card?");
        scn.DSChooseNo();
    }

    @Test
    public void CloudCitySabaccWinnerTakesStarfighterFromLosersHandAsStakes() {
        var scn = GetScenario();
        //test1: 4 + 5 beats 5
        //test2: only the starfighter is among the stakes, and it goes to the winner's Used Pile
        //test3: Used Interrupt
        var starfighter = scn.GetLSCard("starfighter");
        var two = scn.GetLSCard("two");
        var sabacc = scn.GetDSCard("sabacc");
        var smuggler = scn.GetDSCard("smuggler");
        var four = scn.GetDSCard("four");
        var five = scn.GetDSCard("five");

        PlaySabacc(scn, smuggler, four, five, starfighter, two);
        assertEquals(9, scn.GetDSSabaccTotal()); //test1
        assertEquals(5, scn.GetLSSabaccTotal());
        scn.PassAllResponses();
        scn.DSChooseCard(four);
        scn.PassAllResponses();
        assertEquals(scn.DS, starfighter.getOwner()); //test2
        assertTrue(scn.GetDSUsedPile().contains(starfighter));
        assertTrue(scn.GetLSUsedPile().contains(two));
        assertTrue(scn.GetDSUsedPile().contains(sabacc)); //test3
    }

    @Test
    public void CloudCitySabaccWinnerMayTakeWeaponOrDeviceAsStakes() {
        var scn = GetScenario();
        var weapon = scn.GetLSCard("weapon");
        var device = scn.GetLSCard("device");
        var smuggler = scn.GetDSCard("smuggler");
        var four = scn.GetDSCard("four");
        var five = scn.GetDSCard("five");

        PlaySabacc(scn, smuggler, four, five, weapon, device);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(weapon, device));
    }

    @Test
    public void CloudCitySabaccWinnerMakesAnyCardLostWhenLoserHasNoStakes() {
        var scn = GetScenario();
        var one = scn.GetLSCard("one");
        var two = scn.GetLSCard("two");
        var smuggler = scn.GetDSCard("smuggler");
        var four = scn.GetDSCard("four");
        var five = scn.GetDSCard("five");

        PlaySabacc(scn, smuggler, four, five, one, two);
        scn.PassAllResponses();
        scn.DSChooseCard(two);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, two);
        assertEquals(scn.LS, two.getOwner());
    }

    @Test
    public void CloudCitySabaccLandoIsWildCardFromOneToSix() {
        var scn = GetScenario();
        //test1: 1 to 6
        //test2: 5 + 6
        var one = scn.GetLSCard("one");
        var two = scn.GetLSCard("two");
        var smuggler = scn.GetDSCard("smuggler");
        var lando = scn.GetDSCard("lando");
        var five = scn.GetDSCard("five");

        PlaySabacc(scn, smuggler, lando, five, one, two);
        scn.DSChooseCard(lando);
        scn.DSExpectDecision("Choose wild card value");
        assertEquals(1, scn.DSGetChoiceMin()); //test1
        assertEquals(6, scn.DSGetChoiceMax());
        scn.DSDecided(6);
        assertEquals(11, scn.GetDSSabaccTotal()); //test2
    }

    @Test
    public void CloudCitySabaccWeatherVaneIsWildCardFromOneToSix() {
        var scn = GetScenario();
        var one = scn.GetLSCard("one");
        var two = scn.GetLSCard("two");
        var smuggler = scn.GetDSCard("smuggler");
        var vane = scn.GetDSCard("vane");
        var five = scn.GetDSCard("five");

        PlaySabacc(scn, smuggler, vane, five, one, two);
        scn.DSChooseCard(vane);
        scn.DSExpectDecision("Choose wild card value");
        assertEquals(1, scn.DSGetChoiceMin());
        assertEquals(6, scn.DSGetChoiceMax());
    }

    @Test
    public void CloudCitySabaccLocationIsCloneCard() {
        var scn = GetScenario();
        //test1: it takes the value of the other card, 5
        var one = scn.GetLSCard("one");
        var two = scn.GetLSCard("two");
        var smuggler = scn.GetDSCard("smuggler");
        var location = scn.GetDSCard("location");
        var five = scn.GetDSCard("five");

        PlaySabacc(scn, smuggler, location, five, one, two);
        scn.DSChooseCard(location);
        scn.DSChooseCard(five);
        assertEquals(10, scn.GetDSSabaccTotal()); //test1
    }

    @Test
    public void CloudCitySabaccUgnaughtIsCloneCard() {
        var scn = GetScenario();
        //test1: 5 + 5, not its destiny of 3
        var one = scn.GetLSCard("one");
        var two = scn.GetLSCard("two");
        var smuggler = scn.GetDSCard("smuggler");
        var five = scn.GetDSCard("five");
        var ugnaught = scn.GetDSCard("ugnaught");

        PlaySabacc(scn, smuggler, ugnaught, five, one, two);
        scn.DSChooseCard(ugnaught);
        scn.DSChooseCard(five);
        assertEquals(10, scn.GetDSSabaccTotal()); //test1
    }

    @Test
    public void CloudCitySabaccGamblerMayUseCloneCardAsZero() {
        var scn = GetScenario();
        var one = scn.GetLSCard("one");
        var two = scn.GetLSCard("two");
        var gambler = scn.GetDSCard("gambler");
        var location = scn.GetDSCard("location");
        var five = scn.GetDSCard("five");

        PlaySabacc(scn, gambler, location, five, one, two);
        scn.DSChooseCard(location);
        scn.DSExpectDecision("as the clone card value?");
        scn.DSChooseYes();
        assertEquals(5, scn.GetDSSabaccTotal());
    }

    @Test
    public void CloudCitySabaccRequiresYourGamblerThiefOrSmugglerOnCloudCity() {
        var scn = GetScenario();
        //test1: your smuggler on Tatooine, another character of yours and the opponent's gambler on Cloud City
        var opponentsGambler = scn.GetLSCard("opponentsGambler");
        var sabacc = scn.GetDSCard("sabacc");
        var smuggler = scn.GetDSCard("smuggler");
        var other = scn.GetDSCard("other");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), smuggler);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), other, opponentsGambler);
        scn.MoveCardsToDSHand(sabacc);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(sabacc)); //test1
    }

    @Test
    public void CloudCitySabaccMayBePlayedWithThiefOnCloudCity() {
        var scn = GetScenario();
        var sabacc = scn.GetDSCard("sabacc");
        var thief = scn.GetDSCard("thief");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), thief);
        scn.MoveCardsToDSHand(sabacc);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(sabacc));
    }

    @Test
    public void CloudCitySabaccOpponentMayChooseTheirCharacterToPlay() {
        var scn = GetScenario();
        var opponentsGambler = scn.GetLSCard("opponentsGambler");
        var sabacc = scn.GetDSCard("sabacc");
        var smuggler = scn.GetDSCard("smuggler");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), smuggler, opponentsGambler);
        scn.MoveCardsToDSHand(sabacc);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(sabacc);
        scn.DSChooseCard(smuggler);
        assertTrue(scn.LSHasCardChoiceAvailable(opponentsGambler));
    }
}
