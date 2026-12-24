package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Lieutenant Venka */
public class Card_4_105_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                    put("deathstar", "7_117"); // Death Star
                    put("trench", "2_62"); // Death Star Trench
                    put("red1", "9_81"); // Red Squadron 1
                    put("wedge", "9_31"); // Wedge Antilles, Red Squadron Leader
                    put("run", "2_42"); // Attack Run
                    put("torpedoes", "1_158"); // Proton Torpedoes
                }},
                new HashMap<>() {{
                    put("lieutenantVenka", "4_105");
                    put("tarkin", "102_11"); // Tarkin
                    put("bast", "1_165"); // Chief Bast
                    put("station", "4_160"); // Executor: Control Station
                    put("fear", "1_216"); // Fear Will Keep Them In Line
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("motti", "1_164"); // Admiral Motti
                    put("stormtrooper", "1_194"); // Stormtrooper
                    put("tatooine", "1_289"); // Tatooine
                    put("fett", "1_194"); // Stormtrooper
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
    public void LieutenantVenkaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lieutenantVenka").getBlueprint();
        
        assertEquals("Lieutenant Venka", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void LieutenantVenkaPowerPlusTwoAtExecutorSite() {
        var scn = GetScenario();
        var lieutenantVenka = scn.GetDSCard("lieutenantVenka");
        var station = scn.GetDSCard("station");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(station);
        scn.MoveCardsToLocation(dstart, lieutenantVenka);
        assertEquals(2, scn.GetPower(lieutenantVenka));
        scn.MoveCardsToLocation(station, lieutenantVenka);
        assertEquals(2 + 2, scn.GetPower(lieutenantVenka));
    }

    @Test
    public void LieutenantVenkaPowerPlusTwoAtSameSiteAsTarkinOrChiefBastOnly() {
        var scn = GetScenario();
        //test1: not at another site
        //test2: Tarkin
        //test3: Chief Bast
        //test4: both together add 2 only
        var lieutenantVenka = scn.GetDSCard("lieutenantVenka");
        var tarkin = scn.GetDSCard("tarkin");
        var bast = scn.GetDSCard("bast");
        var fett = scn.GetDSCard("fett");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, lieutenantVenka, fett);
        scn.MoveCardsToLocation(lstart, tarkin, bast);
        assertEquals(2, scn.GetPower(lieutenantVenka)); //test1
        scn.MoveCardsToLocation(dstart, tarkin);
        assertEquals(2 + 2, scn.GetPower(lieutenantVenka)); //test2
        scn.MoveCardsToLocation(lstart, tarkin);
        scn.MoveCardsToLocation(dstart, bast);
        assertEquals(2 + 2, scn.GetPower(lieutenantVenka)); //test3
        scn.MoveCardsToLocation(dstart, tarkin);
        assertEquals(2 + 2, scn.GetPower(lieutenantVenka)); //test4
    }

    @Test
    public void LieutenantVenkaPowerPlusTwoAfterTheDeathStarIsBlownAway() {
        var scn = GetScenario();
        var deathstar = scn.GetLSCard("deathstar");
        var trench = scn.GetLSCard("trench");
        var red1 = scn.GetLSCard("red1");
        var wedge = scn.GetLSCard("wedge");
        var run = scn.GetLSCard("run");
        var torpedoes = scn.GetLSCard("torpedoes");
        var lieutenantVenka = scn.GetDSCard("lieutenantVenka");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, lieutenantVenka);
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, run);
        scn.MoveCardsToLSHand(wedge);
        scn.MoveCardsToLocation(deathstar, red1);
        scn.BoardAsPilot(red1, wedge);
        scn.AttachCardsTo(red1, torpedoes);
        scn.SkipToLSTurn(Phase.MOVE);
        assertEquals(2, scn.GetPower(lieutenantVenka));
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(run);
        scn.PassAllResponses();
        scn.PassResponses("Choose provide cover action");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.game().getModifiersQuerying().isBlownAway(scn.gameState(), Filters.title(Title.Death_Star, true)));
        assertEquals(2 + 2, scn.GetPower(lieutenantVenka));
    }

    /** Fear Will Keep Them In Line is on a Star Destroyer at Tatooine; Admiral Motti battles at a Tatooine site and draws a destiny of 2. */
    private VirtualTableScenario MottiBattles(boolean withVenka) {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var fear = scn.GetDSCard("fear");
        var destroyer = scn.GetDSCard("destroyer");
        var motti = scn.GetDSCard("motti");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var tatooine = scn.GetDSCard("tatooine");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        scn.AttachCardsTo(destroyer, fear);
        scn.MoveCardsToLocation(dstart, motti, stormtrooper, trooper);
        if (withVenka)
        scn.MoveCardsToLocation(lstart, scn.GetDSCard("lieutenantVenka"));
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(2);
        scn.SkipToDamageSegment(true);
        return scn;
    }

    @Test
    public void LieutenantVenkaMakesFearWillKeepThemInLineAlsoAddOneToAttrition() {
        var scn = GetScenario();
        assertEquals(2, MottiBattles(false).GetUnpaidLSAttrition());
        assertEquals(2 + 1, MottiBattles(true).GetUnpaidLSAttrition());
    }

    @Test
    public void LieutenantVenkaFearWillKeepThemInLineIsDestinyPlusTwo() {
        var scn = GetScenario();
        var lieutenantVenka = scn.GetDSCard("lieutenantVenka");
        var fear = scn.GetDSCard("fear");
        var destroyer = scn.GetDSCard("destroyer");
        var lstart = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(fear);
        int destiny = scn.GetDestiny(fear);
        int other = scn.GetDestiny(destroyer);
        scn.MoveCardsToLocation(lstart, lieutenantVenka);
        assertEquals(4 + 2, scn.GetDestiny(fear));
        assertEquals(4, destiny);
        assertEquals(other, scn.GetDestiny(destroyer));
    }
}
