package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_151_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("card", "2_151");
                    put("pilot", "1_173");
                    put("tie", "1_304");
                    put("black2", "1_299");
                    put("black3", "1_300");
                    put("other", "1_174");
                    put("destroyer", "1_302");
                    put("kessel", "1_288");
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
    public void Black4StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Black 4", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.NO_HYPERDRIVE);
            add(Keyword.BLACK_SQUADRON);
        }});
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
    }

    private void battle(VirtualTableScenario scn, boolean opponentInitiates, PhysicalCardImpl... yours) {
        var kessel = scn.GetDSCard("kessel");
        var xwing = scn.GetLSCard("xwing");
        var card = scn.GetDSCard("card");
        var pilot = scn.GetDSCard("pilot");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, xwing);
        scn.MoveCardsToLocation(kessel, yours);
        scn.MoveCardsToDSHand(card, pilot);
        scn.DSActivateForceCheat(8);
        if (opponentInitiates) scn.SkipToLSTurn(Phase.BATTLE); else scn.SkipToPhase(Phase.BATTLE);
        if (opponentInitiates) scn.LSInitiateBattle(kessel); else scn.DSInitiateBattle(kessel);
    }

    @Test
    public void Black4DeploysWithAPilotAsAReactToABattleWhereYouHaveATie() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var card = scn.GetDSCard("card");
        var pilot = scn.GetDSCard("pilot");
        var kessel = scn.GetDSCard("kessel");

        battle(scn, true, tie);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card);
        scn.DSChooseCard(pilot);
        scn.DSChooseCard(kessel);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(card));
        assertTrue(scn.IsAboardAsPilot(card, pilot));
        assertEquals(force - 3, scn.GetDSForcePileCount()); //Kessel makes your starships deploy -1 here
    }

    @Test
    public void Black4DeploysForFreeAsAReactWhenYourTieIsBlack3() {
        var scn = GetScenario();
        var black3 = scn.GetDSCard("black3");
        var other = scn.GetDSCard("other");
        var card = scn.GetDSCard("card");
        var pilot = scn.GetDSCard("pilot");
        var kessel = scn.GetDSCard("kessel");

        scn.BoardAsPilot(black3, other);
        battle(scn, true, black3);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(card);
        scn.DSChooseCard(pilot);
        scn.DSChooseCard(kessel);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(card));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void Black4CannotReactToABattleWhereYouHaveNoTie() {
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");

        battle(scn, true, destroyer);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void Black4CannotReactToABattleYouInitiated() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var card = scn.GetDSCard("card");

        battle(scn, false, tie);
        scn.PassBattleStartResponses();
        assertFalse(scn.DSCardActionAvailable(card));
    }
}
