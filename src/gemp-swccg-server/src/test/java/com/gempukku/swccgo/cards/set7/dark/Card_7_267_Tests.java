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

public class Card_7_267_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeder", "1_149");
                    put("blaster", "1_152");
                    put("trooper", "1_28");
                    put("lando", "5_5");
                    put("leader", "2_18");
                    put("luke", "1_19");
                    put("sandcrawler", "1_150");
                    put("snowspeeder", "3_69");
                }},
                new HashMap<>() {{
                    put("sabacc", "7_267");
                    put("stormtrooper", "1_194");
                    put("klaatu", "6_112");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("rifle", "1_312");
                    put("site", "1_293");
                    put("droid", "1_193");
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
    public void TrooperSabaccStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sabacc").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side holds the Interrupt; the cards are at the Marketplace. */
    private void AtMarketplace(VirtualTableScenario scn, PhysicalCardImpl... cards) {
        var sabacc = scn.GetDSCard("sabacc");
        scn.MoveCardsToDSHand(sabacc);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), cards);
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
    public void TrooperSabaccRequiresAGamblerOrTrooperAtASite() {
        var scn = GetScenario();
        //test1: a trooper or a gambler of yours, not Vader and not opponent's trooper
        var trooper = scn.GetLSCard("trooper");
        var sabacc = scn.GetDSCard("sabacc");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var klaatu = scn.GetDSCard("klaatu");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        AtMarketplace(scn, stormtrooper, klaatu, vader, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(sabacc);
        assertTrue(scn.DSHasCardChoicesAvailable(stormtrooper, klaatu)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(vader, trooper));
    }

    @Test
    public void TrooperSabaccCannotBePlayedWithoutGamblerOrTrooper() {
        var scn = GetScenario();
        var sabacc = scn.GetDSCard("sabacc");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        AtMarketplace(scn, vader);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(sabacc));
    }

    @Test
    public void TrooperSabaccLetsOpponentChooseAGamblerOrTrooper() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var lando = scn.GetLSCard("lando");
        var luke = scn.GetLSCard("luke");
        var sabacc = scn.GetDSCard("sabacc");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        AtMarketplace(scn, stormtrooper, trooper, lando, luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(sabacc);
        scn.DSChooseCard(stormtrooper);
        scn.LSExpectDecision("Choose character to play sabacc");
        assertTrue(scn.LSHasCardChoicesAvailable(trooper, lando));
        assertTrue(scn.LSHasCardChoicesNotAvailable(luke, stormtrooper));
        assertEquals(0, scn.LSGetChoiceMin());
    }

    @Test
    public void TrooperSabaccTreatsImperialLeaderAsWildCardOfTwoToSeven() {
        var scn = GetScenario();
        var klaatu = scn.GetDSCard("klaatu");
        var tarkin = scn.GetDSCard("tarkin");
        scn.StartGame();
        AtMarketplace(scn, klaatu);
        DSPlaysSabacc(scn, klaatu, tarkin, scn.GetDSDestiny(3), scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(tarkin);
        scn.DSExpectDecision("Choose wild card value");
        assertEquals("2", scn.DSGetFirstADParam("min"));
        assertEquals("7", scn.DSGetFirstADParam("max"));
        scn.DSDecided(7);
        assertEquals(3 + 7, scn.GetDSSabaccTotal());
    }

    @Test
    public void TrooperSabaccTreatsRebelLeaderAsWildCard() {
        var scn = GetScenario();
        var leader = scn.GetLSCard("leader");
        var klaatu = scn.GetDSCard("klaatu");
        scn.StartGame();
        AtMarketplace(scn, klaatu);
        DSPlaysSabacc(scn, klaatu, scn.GetDSDestiny(2), scn.GetDSDestiny(3), leader, scn.GetLSDestiny(4));
        scn.LSChooseCard(leader);
        scn.LSDecided(6);
        assertEquals(4 + 6, scn.GetLSSabaccTotal());
    }

    @Test
    public void TrooperSabaccLetsTrooperUseWeaponAsWildCard() {
        var scn = GetScenario();
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");
        scn.StartGame();
        AtMarketplace(scn, stormtrooper);
        DSPlaysSabacc(scn, stormtrooper, rifle, scn.GetDSDestiny(2), scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(rifle);
        scn.DSExpectDecision("as a wild card?");
        scn.DSChooseYes();
        scn.DSDecided(7);
        assertEquals(2 + 7, scn.GetDSSabaccTotal());
    }

    @Test
    public void TrooperSabaccLetsTrooperKeepDestinyNumberOfWeapon() {
        var scn = GetScenario();
        //test1: Blaster Rifle has destiny 3
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var rifle = scn.GetDSCard("rifle");
        scn.StartGame();
        AtMarketplace(scn, stormtrooper);
        DSPlaysSabacc(scn, stormtrooper, rifle, scn.GetDSDestiny(2), scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(rifle);
        scn.DSChooseNo();
        assertEquals(2 + 3, scn.GetDSSabaccTotal()); //test1
    }

    @Test
    public void TrooperSabaccDoesNotLetGamblerUseWeaponAsWildCard() {
        var scn = GetScenario();
        //test1: neither card of the hand needs a value
        var klaatu = scn.GetDSCard("klaatu");
        var rifle = scn.GetDSCard("rifle");
        scn.StartGame();
        AtMarketplace(scn, klaatu);
        DSPlaysSabacc(scn, klaatu, rifle, scn.GetDSDestiny(2), scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        assertEquals(2 + 3, scn.GetDSSabaccTotal()); //test1
    }

    @Test
    public void TrooperSabaccTreatsDroidAsCloneCard() {
        var scn = GetScenario();
        var klaatu = scn.GetDSCard("klaatu");
        var droid = scn.GetDSCard("droid");
        scn.StartGame();
        AtMarketplace(scn, klaatu);
        var three = scn.GetDSDestiny(3);
        DSPlaysSabacc(scn, klaatu, droid, three, scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(droid);
        scn.DSExpectDecision("Choose card to clone value");
        scn.DSChooseCard(three);
        assertEquals(3 + 3, scn.GetDSSabaccTotal());
    }

    @Test
    public void TrooperSabaccTreatsLocationAsCloneCard() {
        var scn = GetScenario();
        var klaatu = scn.GetDSCard("klaatu");
        var site = scn.GetDSCard("site");
        scn.StartGame();
        AtMarketplace(scn, klaatu);
        var five = scn.GetDSDestiny(5);
        DSPlaysSabacc(scn, klaatu, site, five, scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(site);
        scn.DSChooseCard(five);
        assertEquals(5 + 5, scn.GetDSSabaccTotal());
    }

    @Test
    public void TrooperSabaccWinnerTakesTransportVehicleWithoutArmorOrCharacterWeaponAsStakes() {
        var scn = GetScenario();
        //test1: Luke's landspeeder and the blaster are stakes in the loser's hand
        //test2: the stakes won go to your Used Pile, as does the Interrupt
        var speeder = scn.GetLSCard("speeder");
        var blaster = scn.GetLSCard("blaster");
        var klaatu = scn.GetDSCard("klaatu");
        var sabacc = scn.GetDSCard("sabacc");
        scn.StartGame();
        AtMarketplace(scn, klaatu);
        var five = scn.GetDSDestiny(5);
        DSPlaysSabacc(scn, klaatu, five, scn.GetDSDestiny(4), speeder, blaster);
        scn.PassAllResponsesUntil("to place in your Used Pile");
        assertTrue(scn.DSHasCardChoicesAvailable(speeder, blaster)); //test1
        scn.DSChooseCard(speeder);
        scn.PassAllResponsesUntil("Choose card to place in Used Pile");
        scn.DSChooseCard(five);
        scn.PassAllResponsesUntil("Choose Control action");
        assertInZone(Zone.USED_PILE, speeder, sabacc); //test2
        assertEquals(scn.DS, speeder.getOwner());
        assertEquals(scn.LS, blaster.getOwner());
    }

    @Test
    public void TrooperSabaccStakesAreNotTransportVehiclesWithArmorOrOtherVehicles() {
        var scn = GetScenario();
        //test1: a sandcrawler has armor, a snowspeeder is a combat vehicle
        var sandcrawler = scn.GetLSCard("sandcrawler");
        var snowspeeder = scn.GetLSCard("snowspeeder");
        var klaatu = scn.GetDSCard("klaatu");
        scn.StartGame();
        AtMarketplace(scn, klaatu);
        DSPlaysSabacc(scn, klaatu, scn.GetDSDestiny(5), scn.GetDSDestiny(4), sandcrawler, snowspeeder);
        scn.PassAllResponsesUntil("Choose card to be lost");
        assertTrue(scn.DSHasCardChoicesAvailable(sandcrawler, snowspeeder)); //test1
    }
}
