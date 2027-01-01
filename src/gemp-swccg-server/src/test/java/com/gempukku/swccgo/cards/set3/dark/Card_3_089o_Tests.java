package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_3_089o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("cabbel", "3_89o");
                    put("tyrant", "3_153");
                    put("devastator", "1_302");
                    put("hoth", "3_143");
                    put("atat", "3_156");
                    put("leader", "1_164");
                    put("tk", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void LieutenantCabbelPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cabbel").getBlueprint();

        assertEquals("Lieutenant Cabbel", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LieutenantCabbelPrintedAddsTwoToPowerOfStarshipHePilotsAndArmorOnlyOnTyrant() {
        for (String ship : new String[]{"tyrant", "devastator"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("hoth"));
            scn.MoveCardsToLocation(scn.GetDSCard("hoth"), scn.GetDSCard(ship));
            scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("cabbel"));
            assertEquals(8 + 2, scn.GetPower(scn.GetDSCard(ship)));
            assertEquals(ship.equals("tyrant") ? 6 + 1 : 6, scn.game().getModifiersQuerying().getArmor(scn.gameState(), scn.GetDSCard(ship)), scn.epsilon);
        }
    }

    @Test
    public void LieutenantCabbelPrintedDoesNotAddToPowerOfVehicleHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("atat"));
        int power = scn.GetPower(scn.GetDSCard("atat"));
        scn.BoardAsPilot(scn.GetDSCard("atat"), scn.GetDSCard("cabbel"));
        assertEquals(power, scn.GetPower(scn.GetDSCard("atat")));
    }

    @Test
    public void LieutenantCabbelPrintedSubtractsOneFromOpponentsTotalBattleDestinyWithImperialLeader() {
        for (String other : new String[]{"leader", "tk"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("cabbel"), scn.GetDSCard(other), scn.GetLSCard("luke"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            scn.PrepareLSDestiny(5);
            scn.SkipToEndOfPowerSegment(true);
            assertEquals(other.equals("leader") ? 4 : 5, scn.GetLSTotalDestiny());
        }
    }
}
