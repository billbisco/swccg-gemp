package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_12_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_30");
                    put("senate", "12_75");
                    put("guard", "12_3");
                    put("rebel", "1_28");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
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
    public void SupremeChancellorValorumStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Supreme Chancellor Valorum", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private void battle(VirtualTableScenario scn, PhysicalCardImpl character) {
        var senate = scn.GetLSCard("senate");
        var card = scn.GetLSCard("card");
        var lsite = scn.GetLSStartingLocation();
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, card);
        scn.MoveCardsToLocation(lsite, character, vader);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsite);
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
    }

    @Test
    public void SupremeChancellorValorumInSenateMajorityCancelsABattleDestinyWhereYouHaveARepublicCharacterForTwoForce() {
        var scn = GetScenario();
        var guard = scn.GetLSCard("guard");
        var card = scn.GetLSCard("card");

        battle(scn, guard);
        int force = scn.GetLSForcePileCount();
        dbg(scn);
        scn.LSUseCardAction(card, "Cancel battle destiny");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void SupremeChancellorValorumMayNotCancelBattleDestinyWhereYouHaveNoRepublicCharacter() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var card = scn.GetLSCard("card");

        battle(scn, rebel);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(card));
        scn.PassAllResponses();
        dbg(scn);
    }

    @Test
    public void SupremeChancellorValorumOpponentMayUseForceToReducePoliticsAndEndTheSenateMajority() {
        var scn = GetScenario();
        var senate = scn.GetLSCard("senate");
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, card);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(5, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), card), scn.epsilon);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card, "Reduce politics");
        scn.DSDecided(3);
        scn.PassAllResponses();
        assertEquals(2, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), card), scn.epsilon);
        assertEquals(force - 3, scn.GetDSForcePileCount());
        scn.SkipToLSTurn();
        assertEquals(5, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), card), scn.epsilon);
    }

    private static void dbg(VirtualTableScenario scn) {
        for (String p : new String[]{scn.DS, scn.LS}) {
            var d = scn.GetAwaitingDecision(p);
            if (d == null) continue;
            var a = d.getDecisionParameters();
            var b = new StringBuilder();
            for (String k : new String[]{"actionText", "results", "cardId", "blueprintId", "selectable", "max"}) if (a.get(k) != null) b.append(" ").append(k).append("=").append(String.join(",", a.get(k)));
            System.out.println("DBG " + scn.GetCurrentPhase() + " " + p + " " + d.getText() + b);
        }
    }
}
