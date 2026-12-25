package com.gempukku.swccgo.cards.set1114.dark;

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

public class Card_1114_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); put("frigate", "9_80");
                    put("corvette", "1_140");
                    put("yt", "8_80");
                }},
                new HashMap<>() {{
                    put("accuser", "1114_16");
                    put("tatooine", "1_289");
                    put("endor", "8_157");
                    put("tie", "1_304");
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
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, card.getExpansionSet());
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
    public void AccuserIsPowerAndForfeitPlusOneForEachRebelStarshipHere() {
        var scn = GetScenario();
        var accuser = scn.GetDSCard("accuser");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        // not here, not a Rebel starship, not opponent's
        scn.MoveCardsToLocation(scn.GetDSCard("endor"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(tatooine, accuser, scn.GetLSCard("yt"), scn.GetDSCard("tie"));
        assertEquals(7, scn.GetPower(accuser));
        assertEquals(9, scn.GetForfeit(accuser));
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("corvette"));
        assertEquals(8, scn.GetPower(accuser));
        assertEquals(10, scn.GetForfeit(accuser));
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("xwing"));
        assertEquals(9, scn.GetPower(accuser));
        assertEquals(11, scn.GetForfeit(accuser));
    }

    @Test
    public void AccuserHasAPermanentPilotOfAbilityTwoAndPrintedCapacity() {
        var scn = GetScenario();
        var accuser = scn.GetDSCard("accuser");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), accuser);
        assertEquals(2, scn.game().getModifiersQuerying().getAbility(scn.gameState(), accuser, true), scn.epsilon);
        assertEquals(6, accuser.getBlueprint().getPilotCapacity());
        assertEquals(8, accuser.getBlueprint().getPassengerCapacity());
        assertEquals(2, accuser.getBlueprint().getVehicleCapacity());
        assertTrue(accuser.getBlueprint().getLore().startsWith("Patrol ship. Modified for optimal crisis response time."));
    }

    @Test
    public void AccuserDeploysForFullCostWithoutDeathStarII() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveCardsToDSHand(scn.GetDSCard("accuser"));
        assertEquals(8, scn.GetDeployCost(scn.GetDSCard("accuser")));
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
