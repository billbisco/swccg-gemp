package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_10_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "10_6");
                    put("outrider", "10_17");
                    put("falcon", "1_143");
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("isd", "1_302");
                    put("tie", "1_304");
                    put("vsd", "1_301");
                }},
                60, 60,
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
    public void DashRendarStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dash Rendar", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REFLECTIONS_II);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.SMUGGLER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.DASH);
        }});
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    @Test
    public void DashRendarAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var kessel = scn.GetLSCard("kessel");
        var falcon = scn.GetLSCard("falcon");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, falcon);
        scn.BoardAsPilot(falcon, card);
        assertEquals(6, scn.GetPower(falcon));
    }

    private void battle(VirtualTableScenario scn, PhysicalCardImpl ship) {
        var kessel = scn.GetLSCard("kessel");
        var isd = scn.GetDSCard("isd");
        var vsd = scn.GetDSCard("vsd");
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, ship, isd, vsd);
        scn.BoardAsPilot(ship, card);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(kessel);
    }

    @Test
    public void DashRendarPilotingOutriderDrawsBattleDestinyAndReducesPowerOncePerBattle() {
        var scn = GetScenario();
        var outrider = scn.GetLSCard("outrider");
        var isd = scn.GetDSCard("isd");
        var card = scn.GetLSCard("card");

        battle(scn, outrider);
        int power = scn.GetPower(isd);
        int outriderPower = scn.GetPower(outrider);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.LSUseCardAction(card, "Reduce power");
        scn.LSChooseCard(isd);
        scn.PassAllResponses();
        assertEquals(power - outriderPower, scn.GetPower(isd));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(card, "Reduce power"));
    }

    @Test
    public void DashRendarPilotingAnotherStarshipGivesNeither() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var card = scn.GetLSCard("card");

        battle(scn, falcon);
        assertEquals(0, scn.GetLSBattleDestinyCount());
        assertFalse(scn.LSCardActionAvailable(card));
    }
}
