package com.gempukku.swccgo.cards.set1230.dark;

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

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1230_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146"); put("frigate", "9_80");
                    put("ywing", "1_147");
                    put("falcon", "1_143");
                }},
                new HashMap<>() {{
                    put("accuser", "1230_53");
                    put("tatooine", "1_289");
                    put("endor", "8_157");
                    put("ds2", "9_142");
                    put("tie", "1_304");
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

    @Test
    public void AccuserDeploysForEightWithoutDeathStarII() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        assertEquals(8, scn.GetDeployCost(scn.GetDSCard("accuser")), scn.epsilon);
    }

    @Test
    public void AccuserIsPowerAndForfeitPlusOneForEachRebelStarshipHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("accuser"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetDSCard("endor"), scn.GetLSCard("falcon"));
        assertEquals(7, scn.GetPower(scn.GetDSCard("accuser")));
        assertEquals(9, scn.GetForfeit(scn.GetDSCard("accuser")));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("xwing"));
        assertEquals(7 + 1, scn.GetPower(scn.GetDSCard("accuser")));
        assertEquals(9 + 1, scn.GetForfeit(scn.GetDSCard("accuser")));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("ywing"));
        assertEquals(7 + 2, scn.GetPower(scn.GetDSCard("accuser")));
        assertEquals(9 + 2, scn.GetForfeit(scn.GetDSCard("accuser")));
    }

    @Test
    public void AccuserPermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("accuser"));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSCard("tatooine")));
    }

    @Test
    public void AccuserCapacityIsAsPrinted() {
        var scn = GetScenario();
        var card = scn.GetDSCard("accuser").getBlueprint();
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        assertEquals(2, card.getVehicleCapacity());
        assertEquals(4, card.getStarfighterOrTIECapacity());
    }

    @Test
    public void AccuserCountsARebelStarfighterInACargoBayHere() {
        var scn = GetScenario();
        var accuser = scn.GetDSCard("accuser");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, accuser, scn.GetLSCard("frigate"));
        int power = scn.GetPower(accuser);
        int forfeit = scn.GetForfeit(accuser);
        scn.BoardAsVehicle(scn.GetLSCard("frigate"), scn.GetLSCard("xwing"));
        assertEquals(power + 1, scn.GetPower(accuser));
        assertEquals(forfeit + 1, scn.GetForfeit(accuser));
    }
}
