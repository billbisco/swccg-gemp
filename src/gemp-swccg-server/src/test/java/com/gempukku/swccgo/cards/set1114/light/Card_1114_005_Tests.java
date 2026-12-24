package com.gempukku.swccgo.cards.set1114.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1114_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("homeone", "9_74");
                    put("obiwan", "1_21");
                    put("ackbar", "1230_63");
                    put("luke", "1_19");
                    put("walex", "1114_5");
                }},
                new HashMap<>() {{
                    put("executor", "4_167");
                    put("redraw", "1105_30");
                    put("vader", "1_168");
                    put("dantooine", "1_282");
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
    public void GeneralWalexBlissexStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("walex").getBlueprint();
        assertEquals("General Walex Blissex", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void GeneralWalexBlissexAddsOneToThePowerOfAnythingHePilots() {
        var scn = GetScenario();
        var homeone = scn.GetLSCard("homeone");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), homeone);
        int power = scn.GetPower(homeone);
        scn.BoardAsPilot(homeone, scn.GetLSCard("walex"));
        assertEquals(power + 1, scn.GetPower(homeone));
    }

    /**
     * Light Side has Home One (piloted by Admiral Ackbar, who adds a battle destiny) at Dantooine against Executor.
     * Dark Side initiates and holds an Interrupt that can cancel and redraw, or reduce, a just drawn destiny. Stops when
     * Light Side's first battle destiny was drawn and Dark Side may respond.
     */
    private VirtualTableScenario opponentMayRespondToYourFirstBattleDestiny(boolean walexPilots) {
        var scn = GetScenario();
        var dantooine = scn.GetDSCard("dantooine");
        var homeone = scn.GetLSCard("homeone");
        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, homeone, scn.GetDSCard("executor"));
        scn.BoardAsPilot(homeone, scn.GetLSCard("ackbar"));
        if (walexPilots) {
            scn.BoardAsPilot(homeone, scn.GetLSCard("walex"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("redraw"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(dantooine);
        for (int destiny : new int[]{5, 5, 5}) {
            scn.PrepareLSDestiny(destiny);
        }
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.PassAllResponsesUntil("battle destiny?");
        scn.LSChooseYes();
        passToOpponentsResponseToADrawnDestiny(scn);
        return scn;
    }

    private static void passToOpponentsResponseToADrawnDestiny(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && !(scn.DSDecisionAvailable("Optional responses") && scn.DSCardPlayAvailable(scn.GetDSCard("redraw"))); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("redraw"), "Subtract 3"));
    }

    @Test
    public void GeneralWalexBlissexFirstBattleDestinyMayNotBeCanceledOrReducedByAnInterrupt() {
        var scn = opponentMayRespondToYourFirstBattleDestiny(true);
        var redraw = scn.GetDSCard("redraw");
        assertFalse(scn.DSCardPlayAvailable(redraw, "Cancel destiny"));
        scn.DSPlayCard(redraw, "Subtract 3");
        scn.PassAllResponsesUntil("");
        assertEquals(5 + 5, scn.GetLSTotalDestiny());
    }

    @Test
    public void GeneralWalexBlissexNotPilotingLeavesTheFirstBattleDestinyUnprotected() {
        var scn = opponentMayRespondToYourFirstBattleDestiny(false);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("redraw"), "Cancel destiny"));
    }

    @Test
    public void GeneralWalexBlissexOpponentLosesOneForceForCancelingALaterBattleDestiny() {
        var scn = opponentMayRespondToYourFirstBattleDestiny(true);
        int reserve = scn.GetLSReserveDeckCount();
        for (int i = 0; i < 20 && scn.GetLSReserveDeckCount() == reserve; i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        passToOpponentsResponseToADrawnDestiny(scn);
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("redraw"), "Cancel destiny");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }
}
