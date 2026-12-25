package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dune Sea Sabacc */
public class Card_6_065_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("loadingBay", "2_66"); // Sandcrawler: Loading Bay
                    put("docking", "1_129"); // Tatooine: Docking Bay 94
                    put("crawler", "1_150"); // Sandcrawler
                    put("gun", "2_78"); // Jawa Ion Gun
                    put("jawa", "1_12"); // Jawa
                    put("siesta", "1_51"); // Jawa Siesta
                    put("belt", "1_40"); // Tatooine Utility Belt
                    put("r5", "2_15"); // R5-D4 (Arfive-Defour)
                    put("utinni", "1_118"); // Utinni!
                    put("card", "6_65"); // Dune Sea Sabacc
                }},
                new HashMap<>() {{
                    put("pack", "1_219"); // Jawa Pack
                    put("droid", "2_99"); // R2-Q2 (Artoo-Kyootoo)
                    put("armored", "3_90"); // Probe Droid
                    put("djawa", "1_182"); // Jawa
                    put("trooper", "1_194"); // Stormtrooper
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("sandcrawler", "1_309"); // Sandcrawler
                    put("tube", "2_114"); // Magnetic Suction Tube
                    put("junkheap", "2_149"); // Sandcrawler: Droid Junkheap
                    put("dbelt", "1_205"); // Restraining Bolt
                    put("cell", "1_286"); // Death Star: Level 4 Military Corridor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DuneSeaSabaccStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dune Sea Sabacc", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Passes one decision at a time, so that no choice is skipped. */
    private void PassUntil(VirtualTableScenario scn, String text) {
        for (int i = 0; i < 60 && !scn.GetCurrentDecision().getText().contains(text); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    /** Light Side's Jawa plays against an unseen adversary; both players keep two cards. */
    private VirtualTableScenario Play(PhysicalCardImpl light1, PhysicalCardImpl light2, PhysicalCardImpl dark1, PhysicalCardImpl dark2, VirtualTableScenario scn) {
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jawa"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(light1, light2);
        scn.MoveCardsToTopOfDSReserveDeck(dark1, dark2);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("jawa"));
        PassUntil(scn, "Do you want to draw another sabacc card?");
        for (int i = 0; i < 2; ++i) {
            if (scn.GetDecidingPlayer().equals(scn.LS))
                scn.LSChooseNo();
            else
                scn.DSChooseNo();
        }
        return scn;
    }

    @Test
    public void DuneSeaSabaccRequiresYourJawaAtATatooineSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("cell"));
        scn.MoveCardsToLocation(scn.GetDSCard("cell"), scn.GetLSCard("jawa"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("djawa"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jawa"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("jawa"));
        scn.DSExpectDecision("Choose character to play sabacc");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("djawa")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
    }

    @Test
    public void DuneSeaSabaccJawaSiestaIsAWildCardOfZeroToSeven() {
        var scn = GetScenario();
        scn.StartGame();
        var siesta = scn.GetLSCard("siesta");
        Play(siesta, scn.GetLSDestiny(5), scn.GetDSDestiny(3), scn.GetDSDestiny(4), scn);
        scn.LSChooseCard(siesta);
        scn.LSExpectDecision("Choose wild card value");
        assertEquals("0", scn.LSGetFirstADParam("min"));
        assertEquals("7", scn.LSGetFirstADParam("max"));
        scn.LSDecided(7);
        assertEquals(5 + 7, scn.GetLSSabaccTotal());
    }

    @Test
    public void DuneSeaSabaccUtinniIsACloneCard() {
        var scn = GetScenario();
        scn.StartGame();
        var utinni = scn.GetLSCard("utinni");
        var five = scn.GetLSDestiny(5);
        Play(utinni, five, scn.GetDSDestiny(3), scn.GetDSDestiny(4), scn);
        scn.LSChooseCard(utinni);
        scn.LSChooseCard(five);
        assertEquals(5 + 5, scn.GetLSSabaccTotal());
    }

    @Test
    public void DuneSeaSabaccWinnerTakesADeviceAsTheStakes() {
        var scn = GetScenario();
        scn.StartGame();
        var belt = scn.GetDSCard("dbelt");
        Play(scn.GetLSDestiny(6), scn.GetLSDestiny(4), belt, scn.GetDSDestiny(3), scn);
        PassUntil(scn, "Choose card to place in Used Pile");
        assertEquals(scn.LS, belt.getOwner());
    }

    /** Light Side holds this card and a 5; it is a wild card of 0-7. */
    private void CheckWildCard(String name) {
        var scn = GetScenario();
        scn.StartGame();
        var wild = scn.GetLSCard(name);
        Play(wild, scn.GetLSDestiny(5), scn.GetDSDestiny(3), scn.GetDSDestiny(4), scn);
        scn.LSChooseCard(wild);
        scn.LSExpectDecision("Choose wild card value");
        scn.LSDecided(7);
        assertEquals(name, 5 + 7, scn.GetLSSabaccTotal());
    }

    /** Light Side holds this card and a 5, which it copies. */
    private void CheckCloneCard(String name) {
        var scn = GetScenario();
        scn.StartGame();
        var clone = scn.GetLSCard(name);
        var five = scn.GetLSDestiny(5);
        Play(clone, five, scn.GetDSDestiny(3), scn.GetDSDestiny(4), scn);
        scn.LSChooseCard(clone);
        scn.LSChooseCard(five);
        assertEquals(name, 5 + 5, scn.GetLSSabaccTotal());
    }

    /** Magnetic Suction Tube and Jawa Pack are Dark Side cards, here in Dark Side's hand of cards. */
    @Test
    public void DuneSeaSabaccSandcrawlerSitesMagneticSuctionTubeAndJawaPackAreWildCards() {
        CheckWildCard("loadingBay");
        for (String name : new String[] {"tube", "pack"}) {
            var scn = GetScenario();
            scn.StartGame();
            var wild = scn.GetDSCard(name);
            Play(scn.GetLSDestiny(3), scn.GetLSDestiny(4), wild, scn.GetDSDestiny(5), scn);
            scn.DSChooseCard(wild);
            scn.DSExpectDecision("Choose wild card value");
            assertEquals("0", scn.DSGetFirstADParam("min"));
            assertEquals("7", scn.DSGetFirstADParam("max"));
        }
    }

    @Test
    public void DuneSeaSabaccTatooineLocationsSandcrawlersAndJawaWeaponsAreCloneCards() {
        for (String name : new String[] {"docking", "crawler", "gun"})
            CheckCloneCard(name);
    }

    @Test
    public void DuneSeaSabaccWinnerTakesADroidWithoutArmorAsTheStakes() {
        var scn = GetScenario();
        scn.StartGame();
        var droid = scn.GetDSCard("droid");
        var armored = scn.GetDSCard("armored");
        Play(scn.GetLSDestiny(6), scn.GetLSDestiny(4), droid, armored, scn);
        PassUntil(scn, "Choose card to place in Used Pile");
        assertEquals(scn.LS, droid.getOwner());
        assertEquals(scn.DS, armored.getOwner());
    }
}
