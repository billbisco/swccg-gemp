package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_8_172_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("scout", "8_172");
                    put("arnet", "8_101");
                    put("stormtrooper", "1_194");
                    put("pilot", "8_111");
                    put("camp", "11_93");
                    put("vader", "1_168");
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
    public void TempestScout1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scout").getBlueprint();

        assertEquals("Tempest Scout 1", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.VEHICLE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }

    @Test
    public void TempestScout1MovesAsReactForFree() {
        var scn = GetScenario();
        var scout = scn.GetDSCard("scout");
        var pilot = scn.GetDSCard("pilot");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var camp = scn.GetDSCard("camp");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(camp, scout);
        scn.BoardAsPilot(scout, pilot);
        scn.MoveCardsToLocation(site, luke, stormtrooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.LSInitiateBattle(site);
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSUseCardAction(scout, "react");
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, scout);
        assertTrue(scn.IsParticipatingInBattle(scout));
    }

    /** Tempest Scout 1 battles Luke and Dark Side draws 3 for battle destiny. */
    private VirtualTableScenario BattleWithPilot(String name) {
        var scn = GetScenario();
        var scout = scn.GetDSCard("scout");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scout, luke, trooper, scn.GetDSCard("stormtrooper"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(scout, scn.GetDSCard(name));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void TempestScout1IsImmuneToAttritionLessThanFourOnlyWithArnetPiloting() {
        for (var name : List.of("arnet", "pilot")) {
            var scn = BattleWithPilot(name);
            assertEquals(name.equals("arnet") ? 4 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("scout")), scn.epsilon);
        }
    }

    @Test
    public void TempestScout1AddsOneToAttritionAgainstOpponentOnlyWithArnetPiloting() {
        for (var name : List.of("arnet", "pilot")) {
            var scn = BattleWithPilot(name);
            scn.PrepareDSDestiny(2);
            scn.PrepareLSDestiny(1);
            scn.SkipToDamageSegment(true);
            // Vader adds 1 to the draw
            assertEquals(name.equals("arnet") ? 4 : 3, scn.GetUnpaidLSAttrition());
        }
    }
}
