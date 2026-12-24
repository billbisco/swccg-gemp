package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_156_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blaster", "1_152");
                    put("trooper", "1_28");
                    put("wolfman", "1_30");
                    put("lando", "5_5");
                    put("leesub", "1_16");
                }},
                new HashMap<>() {{
                    put("sabacc", "6_156");
                    put("chamber", "6_162");
                    put("klaatu", "6_112");
                    put("xizor", "10_45");
                    put("pote", "6_119");
                    put("labria", "1_184");
                    put("vader", "1_168");
                    put("deck", "6_167");
                    put("desert", "6_169");
                    put("jabba", "6_109");
                    put("skrilling", "6_123");
                    put("skrilling2", "6_123");
                    put("entrance", "6_165");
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
    public void JabbasPalaceSabaccStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sabacc").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side holds the Interrupt; the cards are at the Audience Chamber. */
    private void AtAudienceChamber(VirtualTableScenario scn, PhysicalCardImpl... cards) {
        var sabacc = scn.GetDSCard("sabacc");
        var chamber = scn.GetDSCard("chamber");
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToDSHand(sabacc);
        scn.MoveCardsToLocation(chamber, cards);
    }

    /** Dark Side plays sabacc with the character against an unseen adversary; both players keep two cards. */
    private void DSPlaysSabacc(VirtualTableScenario scn, PhysicalCardImpl player, PhysicalCardImpl dark1, PhysicalCardImpl dark2,
            PhysicalCardImpl light1, PhysicalCardImpl light2) {
        var sabacc = scn.GetDSCard("sabacc");
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(dark1, dark2);
        scn.MoveCardsToTopOfLSReserveDeck(light1, light2);
        scn.DSPlayCard(sabacc);
        scn.DSChooseCard(player);
        scn.PassAllResponsesUntil("Do you want to draw another sabacc card?");
        scn.LSChooseNo();
        scn.DSChooseNo();
    }

    @Test
    public void JabbasPalaceSabaccRequiresGamblerGangsterSmugglerOrInformationBrokerAtAJabbasPalaceSite() {
        var scn = GetScenario();
        //test1: each of the four may play, Vader may not
        //test2: not opponent's gambler
        var lando = scn.GetLSCard("lando");
        var sabacc = scn.GetDSCard("sabacc");
        var klaatu = scn.GetDSCard("klaatu");
        var xizor = scn.GetDSCard("xizor");
        var pote = scn.GetDSCard("pote");
        var labria = scn.GetDSCard("labria");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        AtAudienceChamber(scn, klaatu, xizor, pote, labria, vader, lando);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(sabacc);
        assertTrue(scn.DSHasCardChoicesAvailable(klaatu, xizor, pote, labria)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(vader, lando)); //test2
    }

    @Test
    public void JabbasPalaceSabaccCannotBePlayedWithoutSuchCharacterAtAJabbasPalaceSite() {
        var scn = GetScenario();
        //test1: a gambler at another site
        var sabacc = scn.GetDSCard("sabacc");
        var klaatu = scn.GetDSCard("klaatu");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        AtAudienceChamber(scn, vader);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), klaatu);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(sabacc)); //test1
    }

    @Test
    public void JabbasPalaceSabaccLetsOpponentChooseACharacterMeetingTheRequirementsToPlay() {
        var scn = GetScenario();
        //test1: opponent chooses, only among gamblers, gangsters, smugglers and information brokers
        var lando = scn.GetLSCard("lando");
        var leesub = scn.GetLSCard("leesub");
        var trooper = scn.GetLSCard("trooper");
        var sabacc = scn.GetDSCard("sabacc");
        var klaatu = scn.GetDSCard("klaatu");
        scn.StartGame();
        AtAudienceChamber(scn, klaatu, lando, trooper);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leesub);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(sabacc);
        scn.DSChooseCard(klaatu);
        scn.LSExpectDecision("Choose character to play sabacc"); //test1
        assertTrue(scn.LSHasCardChoiceAvailable(lando));
        assertTrue(scn.LSHasCardChoicesNotAvailable(trooper, leesub, klaatu));
        assertEquals(0, scn.LSGetChoiceMin());
    }

    @Test
    public void JabbasPalaceSabaccTreatsPassengerDeckAsWildCardOfOneToSix() {
        var scn = GetScenario();
        var klaatu = scn.GetDSCard("klaatu");
        var deck = scn.GetDSCard("deck");
        scn.StartGame();
        AtAudienceChamber(scn, klaatu);
        DSPlaysSabacc(scn, klaatu, deck, scn.GetDSDestiny(5), scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(deck);
        scn.DSExpectDecision("Choose wild card value");
        assertEquals("1", scn.DSGetFirstADParam("min"));
        assertEquals("6", scn.DSGetFirstADParam("max"));
        scn.DSDecided(6);
        assertEquals(5 + 6, scn.GetDSSabaccTotal());
    }

    @Test
    public void JabbasPalaceSabaccTreatsDesertAsWildCard() {
        var scn = GetScenario();
        var klaatu = scn.GetDSCard("klaatu");
        var desert = scn.GetDSCard("desert");
        scn.StartGame();
        AtAudienceChamber(scn, klaatu);
        DSPlaysSabacc(scn, klaatu, desert, scn.GetDSDestiny(5), scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(desert);
        scn.DSDecided(4);
        assertEquals(5 + 4, scn.GetDSSabaccTotal());
    }

    @Test
    public void JabbasPalaceSabaccTreatsAlienAsCloneCard() {
        var scn = GetScenario();
        //test1: an information broker copies the other card and has no choice of 4
        //test2: a Rebel is not a clone card, so opponent's total is fixed
        var trooper = scn.GetLSCard("trooper");
        var labria = scn.GetDSCard("labria");
        var skrilling = scn.GetDSCard("skrilling");
        scn.StartGame();
        AtAudienceChamber(scn, labria);
        var five = scn.GetDSDestiny(5);
        DSPlaysSabacc(scn, labria, skrilling, five, trooper, scn.GetLSDestiny(4));
        scn.DSChooseCard(skrilling);
        scn.DSExpectDecision("Choose card to clone value"); //test1
        scn.DSChooseCard(five);
        assertEquals(5 + 5, scn.GetDSSabaccTotal());
        assertEquals(1 + 4, scn.GetLSSabaccTotal()); //test2
    }

    @Test
    public void JabbasPalaceSabaccTreatsJabbasPalaceSiteAsCloneCard() {
        var scn = GetScenario();
        var labria = scn.GetDSCard("labria");
        var entrance = scn.GetDSCard("entrance");
        scn.StartGame();
        AtAudienceChamber(scn, labria);
        var three = scn.GetDSDestiny(3);
        DSPlaysSabacc(scn, labria, entrance, three, scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(entrance);
        scn.DSChooseCard(three);
        assertEquals(3 + 3, scn.GetDSSabaccTotal());
    }

    @Test
    public void JabbasPalaceSabaccLetsGamblerUseCloneCardAsFour() {
        var scn = GetScenario();
        var klaatu = scn.GetDSCard("klaatu");
        var skrilling = scn.GetDSCard("skrilling");
        scn.StartGame();
        AtAudienceChamber(scn, klaatu);
        DSPlaysSabacc(scn, klaatu, skrilling, scn.GetDSDestiny(5), scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(skrilling);
        scn.DSExpectDecision("4 as the clone card value");
        scn.DSChooseYes();
        assertEquals(5 + 4, scn.GetDSSabaccTotal());
    }

    @Test
    public void JabbasPalaceSabaccLetsGamblerCloneACardInsteadOfFour() {
        var scn = GetScenario();
        var klaatu = scn.GetDSCard("klaatu");
        var skrilling = scn.GetDSCard("skrilling");
        scn.StartGame();
        AtAudienceChamber(scn, klaatu);
        var five = scn.GetDSDestiny(5);
        DSPlaysSabacc(scn, klaatu, skrilling, five, scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(skrilling);
        scn.DSChooseNo();
        scn.DSChooseCard(five);
        assertEquals(5 + 5, scn.GetDSSabaccTotal());
    }

    @Test
    public void JabbasPalaceSabaccLetsJabbaUseAHandOfOnlyCloneCardsAsFours() {
        var scn = GetScenario();
        //test1: one clone card used as a 4
        //test2: the other one not used as a 4 has nothing to clone, so it is 0
        var jabba = scn.GetDSCard("jabba");
        var skrilling = scn.GetDSCard("skrilling");
        var skrilling2 = scn.GetDSCard("skrilling2");
        scn.StartGame();
        AtAudienceChamber(scn, jabba);
        DSPlaysSabacc(scn, jabba, skrilling, skrilling2, scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(skrilling);
        scn.DSChooseYes(); //test1
        scn.DSChooseCard(skrilling2);
        scn.DSChooseNo(); //test2
        assertEquals(4, scn.GetDSSabaccTotal());
    }

    @Test
    public void JabbasPalaceSabaccMakesAHandOfOnlyCloneCardsWorthZeroForOthers() {
        var scn = GetScenario();
        var labria = scn.GetDSCard("labria");
        var skrilling = scn.GetDSCard("skrilling");
        var skrilling2 = scn.GetDSCard("skrilling2");
        scn.StartGame();
        AtAudienceChamber(scn, labria);
        DSPlaysSabacc(scn, labria, skrilling, skrilling2, scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        assertEquals(0, scn.GetDSSabaccTotal());
    }

    @Test
    public void JabbasPalaceSabaccWinnerTakesCharacterWeaponOrNonUniqueAlienAsStakes() {
        var scn = GetScenario();
        //test1: both are stakes in the loser's hand, only one is taken
        //test2: the stakes won go to your Used Pile
        //test3: the Interrupt is lost
        var blaster = scn.GetLSCard("blaster");
        var wolfman = scn.GetLSCard("wolfman");
        var klaatu = scn.GetDSCard("klaatu");
        var sabacc = scn.GetDSCard("sabacc");
        scn.StartGame();
        AtAudienceChamber(scn, klaatu);
        var five = scn.GetDSDestiny(5);
        DSPlaysSabacc(scn, klaatu, five, scn.GetDSDestiny(3), blaster, wolfman);
        scn.LSChooseCard(wolfman);
        scn.LSChooseCard(blaster);
        scn.PassAllResponsesUntil("to place in your Used Pile");
        assertTrue(scn.DSHasCardChoicesAvailable(blaster, wolfman)); //test1
        scn.DSChooseCard(blaster);
        scn.PassAllResponsesUntil("Choose card to place in Used Pile");
        scn.DSChooseCard(five);
        scn.PassAllResponsesUntil("Choose Control action");
        assertInZone(Zone.USED_PILE, blaster); //test2
        assertEquals(scn.DS, blaster.getOwner());
        assertEquals(scn.LS, wolfman.getOwner());
        assertInZone(Zone.LOST_PILE, sabacc); //test3
    }

    @Test
    public void JabbasPalaceSabaccMakesACardLostWhenLosersHandHoldsNoStakes() {
        var scn = GetScenario();
        //test1: a unique alien and a Rebel are not stakes
        var lando = scn.GetLSCard("lando");
        var trooper = scn.GetLSCard("trooper");
        var klaatu = scn.GetDSCard("klaatu");
        scn.StartGame();
        AtAudienceChamber(scn, klaatu);
        DSPlaysSabacc(scn, klaatu, scn.GetDSDestiny(5), scn.GetDSDestiny(3), lando, trooper);
        scn.LSChooseCard(lando);
        scn.LSChooseCard(trooper);
        scn.PassAllResponsesUntil("Choose card to be lost");
        assertTrue(scn.DSHasCardChoicesAvailable(lando, trooper)); //test1
        scn.DSChooseCard(lando);
        scn.PassAllResponsesUntil("Choose card to place in Used Pile");
        assertInZone(Zone.LOST_PILE, lando);
        assertEquals(scn.LS, lando.getOwner());
    }
}
