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

/** Dune Sea Sabacc */
public class Card_6_153_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ljawa", "1_12"); // Jawa
                    put("belt", "1_40"); // Tatooine Utility Belt
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
                    put("r5", "2_15"); // R5-D4 (Arfive-Defour)
                }},
                new HashMap<>() {{
                    put("duneSeaSabacc", "6_153");
                    put("djawa", "1_182"); // Jawa
                    put("djawa2", "1_182"); // Jawa
                    put("sandcrawler", "1_309"); // Sandcrawler
                    put("tube", "2_114"); // Magnetic Suction Tube
                    put("junkheap", "2_149"); // Droid Junkheap
                    put("pack", "1_219"); // Jawa Pack
                    put("blaster", "2_159"); // Jawa Blaster
                    put("utinni", "1_276"); // Utinni
                    put("cantina", "1_290"); // Cantina
                    put("probe", "3_90"); // Probe Droid
                    put("vader", "1_168"); // Darth Vader
                    put("deathstar", "1_286"); // Death Star: Level 4 Military Corridor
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
    public void DuneSeaSabaccStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("duneSeaSabacc").getBlueprint();
        
        assertEquals("Dune Sea Sabacc", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DuneSeaSabaccRequiresYourJawaAtATatooineSite() {
        var scn = GetScenario();
        //test1: opponent's Jawa is not enough
        //test2: nor your Jawa at another site
        //test3: only your Jawas at Tatooine sites may be chosen
        var ljawa = scn.GetLSCard("ljawa");
        var duneSeaSabacc = scn.GetDSCard("duneSeaSabacc");
        var djawa = scn.GetDSCard("djawa");
        var djawa2 = scn.GetDSCard("djawa2");
        var vader = scn.GetDSCard("vader");
        var deathstar = scn.GetDSCard("deathstar");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(duneSeaSabacc);
        scn.MoveLocationToTable(deathstar);
        scn.MoveCardsToLocation(dstart, ljawa, vader);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(duneSeaSabacc)); //test1
        scn.MoveCardsToLocation(deathstar, djawa2);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(duneSeaSabacc)); //test2
        scn.MoveCardsToLocation(dstart, djawa);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPlayCard(duneSeaSabacc);
        assertTrue(scn.DSHasCardChoiceAvailable(djawa)); //test3
        assertTrue(scn.DSHasCardChoicesNotAvailable(ljawa, vader, djawa2));
    }

    @Test
    public void DuneSeaSabaccLetsOpponentsJawaAtATatooineSitePlay() {
        var scn = GetScenario();
        var ljawa = scn.GetLSCard("ljawa");
        var trooper = scn.GetLSCard("trooper");
        var duneSeaSabacc = scn.GetDSCard("duneSeaSabacc");
        var djawa = scn.GetDSCard("djawa");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(duneSeaSabacc);
        scn.MoveCardsToLocation(dstart, djawa, ljawa, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(duneSeaSabacc);
        scn.DSChooseCard(djawa);
        scn.LSExpectDecision("Choose character to play sabacc");
        assertTrue(scn.LSHasCardChoiceAvailable(ljawa));
        assertTrue(scn.LSHasCardChoicesNotAvailable(trooper, djawa));
    }

    /** Passes one decision at a time, so that no choice is skipped. */
    private void PassUntil(VirtualTableScenario scn, String text) {
        while (!scn.GetCurrentDecision().getText().contains(text)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    /** Dark Side's Jawa plays sabacc against an unseen adversary; both players keep two cards. */
    private void DSPlaysSabacc(VirtualTableScenario scn, PhysicalCardImpl dark1, PhysicalCardImpl dark2, PhysicalCardImpl light1, PhysicalCardImpl light2) {
        var duneSeaSabacc = scn.GetDSCard("duneSeaSabacc");
        var djawa = scn.GetDSCard("djawa");
        var dstart = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(duneSeaSabacc);
        scn.MoveCardsToLocation(dstart, djawa);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(dark1, dark2);
        scn.MoveCardsToTopOfLSReserveDeck(light1, light2);
        scn.DSPlayCard(duneSeaSabacc);
        scn.DSChooseCard(djawa);
        PassUntil(scn, "Do you want to draw another sabacc card?");
        scn.LSChooseNo();
        scn.DSChooseNo();
    }

    private void CheckWildCard(String name) {
        var scn = GetScenario();
        scn.StartGame();
        var wild = scn.GetDSCard(name);
        DSPlaysSabacc(scn, wild, scn.GetDSDestiny(5), scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(wild);
        scn.DSExpectDecision("Choose wild card value");
        assertEquals("0", scn.DSGetFirstADParam("min"));
        assertEquals("7", scn.DSGetFirstADParam("max"));
        scn.DSDecided(7);
        assertEquals(5 + 7, scn.GetDSSabaccTotal());
    }

    private void CheckCloneCard(String name) {
        var scn = GetScenario();
        scn.StartGame();
        var clone = scn.GetDSCard(name);
        var five = scn.GetDSDestiny(5);
        DSPlaysSabacc(scn, clone, five, scn.GetLSDestiny(3), scn.GetLSDestiny(4));
        scn.DSChooseCard(clone);
        scn.DSChooseCard(five);
        assertEquals(5 + 5, scn.GetDSSabaccTotal());
    }

    @Test
    public void DuneSeaSabaccSandcrawlerSitesMagneticSuctionTubeAndJawaPackAreWildCardsOfZeroToSeven() {
        var scn = GetScenario();
        CheckWildCard("junkheap");
        CheckWildCard("tube");
        CheckWildCard("pack");
    }

    @Test
    public void DuneSeaSabaccTatooineLocationsSandcrawlersJawaWeaponsAndUtinniAreCloneCards() {
        var scn = GetScenario();
        CheckCloneCard("cantina");
        CheckCloneCard("sandcrawler");
        CheckCloneCard("blaster");
        CheckCloneCard("utinni");
    }

    @Test
    public void DuneSeaSabaccStakesAreADeviceOrADroidWithoutArmor() {
        var scn = GetScenario();
        //test1: both are stakes, a Rebel is not
        var belt = scn.GetLSCard("belt");
        var r5 = scn.GetLSCard("r5");
        var duneSeaSabacc = scn.GetDSCard("duneSeaSabacc");
        scn.StartGame();
        var six = scn.GetDSDestiny(6);
        DSPlaysSabacc(scn, six, scn.GetDSDestiny(4), belt, r5);
        PassUntil(scn, "to place in your Used Pile");
        assertTrue(scn.DSHasCardChoicesAvailable(belt, r5)); //test1
        scn.DSChooseCard(r5);
        PassUntil(scn, "Choose card to place in Used Pile");
        assertEquals(scn.LS, belt.getOwner());
        scn.DSChooseCard(six);
        PassUntil(scn, "Choose Control action");
        assertEquals(scn.DS, r5.getOwner());
        assertInZone(Zone.USED_PILE, r5, duneSeaSabacc);
    }

    @Test
    public void DuneSeaSabaccDroidWithArmorIsNotStakes() {
        var scn = GetScenario();
        var probe = scn.GetDSCard("probe");
        scn.StartGame();
        DSPlaysSabacc(scn, probe, scn.GetDSDestiny(1), scn.GetLSDestiny(5), scn.GetLSDestiny(4));
        PassUntil(scn, "Choose card to be lost");
        assertTrue(scn.LSHasCardChoiceAvailable(probe));
    }
}
