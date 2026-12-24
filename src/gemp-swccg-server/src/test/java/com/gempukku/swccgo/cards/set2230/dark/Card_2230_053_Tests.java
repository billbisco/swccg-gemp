package com.gempukku.swccgo.cards.set2230.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Accuser (V) (Virtual Block 3 sheet, Dec 2009), a version of 1230_53. */
public class Card_2230_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("accuser", "2230_53");
                    put("tatooine", "1_289");
                    put("endor", "8_157");
                    put("ds2", "9_142");
                }},
                10, 10,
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
    public void AccuserStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("accuser").getBlueprint();
        assertEquals("Accuser", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.STARSHIP); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AccuserDeploysMinusThreeIfDeathStarIIOnTable() {
        var scn = GetScenario();
        var accuser = scn.GetDSCard("accuser");
        var endor = scn.GetDSCard("endor");
        var ds2 = scn.GetDSCard("ds2");
        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveLocationToTable(ds2);
        assertEquals(5, scn.GetDeployCost(accuser), scn.epsilon);
    }

    private VirtualTableScenario GetFleetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("accuser", "2230_53");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AccuserIsPowerAndForfeitPlusOneForEachRebelStarshipHere() {
        var scn = GetFleetScenario();
        var accuser = scn.GetDSCard("accuser");
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, accuser, scn.GetDSCard("tie"));
        int power = scn.GetPower(accuser);
        int forfeit = scn.GetForfeit(accuser);
        assertEquals(accuser.getBlueprint().getPower(), power, scn.epsilon);
        assertEquals(accuser.getBlueprint().getForfeit(), forfeit, scn.epsilon);

        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetLSCard("xwing2"));
        assertEquals(power + 2, scn.GetPower(accuser));
        assertEquals(forfeit + 2, scn.GetForfeit(accuser));
    }

    @Test
    public void AccuserHasPermanentPilotAndPrintedCapacity() {
        var scn = GetFleetScenario();
        var accuser = scn.GetDSCard("accuser");
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, accuser);
        assertEquals(2, scn.GetDSAbilityAtLocation(system));
        assertEquals(6, accuser.getBlueprint().getPilotCapacity());
        assertEquals(8, accuser.getBlueprint().getPassengerCapacity());
        assertEquals(2, accuser.getBlueprint().getVehicleCapacity());
        assertEquals(4, accuser.getBlueprint().getStarfighterOrTIECapacity());
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2230_53");
                    put("current", "1230_53");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AccuserIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("version").getBlueprint(),
                "Deploys -3 if Death Star II on table. May add 6 pilots, 8 passengers, 2 vehicles, and 4 TIEs. Permanent pilot aboard provides ability of 2. Power and forfeit +1 for each Rebel starship here.",
                "1230_53", "", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21));
    }

    @Test
    public void AccuserAndItsCurrentPrintingAreTheSameUniqueCard() {
        var scn = GetVersionScenario();
        var version = scn.GetDSCard("version");
        var current = scn.GetDSCard("current");
        scn.StartGame();
        assertFalse(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), version);
        assertTrue(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
    }
}
