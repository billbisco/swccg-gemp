package com.gempukku.swccgo.cards.set9.dark;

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

public class Card_9_165_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("saber4", "9_165");
                    put("pilot", "9_108");
                    put("tie", "1_304");
                    put("saber3", "9_164");
                    put("other", "1_173");
                    put("kessel", "1_288");
                    put("destroyer", "1_302");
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
    public void Saber4StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("saber4").getBlueprint();

        assertEquals("Saber 4", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SABER_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    private void battle(VirtualTableScenario scn, boolean opponentInitiates, PhysicalCardImpl... yours) {
        var kessel = scn.GetDSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(kessel, yours);
        scn.MoveCardsToDSHand(scn.GetDSCard("saber4"), scn.GetDSCard("pilot"));
        scn.DSActivateForceCheat(8);
        if (opponentInitiates) scn.SkipToLSTurn(Phase.BATTLE); else scn.SkipToPhase(Phase.BATTLE);
        if (opponentInitiates) scn.LSInitiateBattle(kessel); else scn.DSInitiateBattle(kessel);
    }


    @Test
    public void Saber4DeploysWithAPilotAsAReactToABattleWhereYouHaveATie() {
        var scn = GetScenario();
        var saber4 = scn.GetDSCard("saber4");
        var pilot = scn.GetDSCard("pilot");
        var tie = scn.GetDSCard("tie");
        var kessel = scn.GetDSCard("kessel");
        battle(scn, true, tie);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(saber4);
        scn.DSChooseCard(pilot);
        scn.DSChooseCard(kessel);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(saber4));
        assertTrue(scn.IsAboardAsPilot(saber4, pilot));
        assertEquals(force - 3, scn.GetDSForcePileCount()); //Kessel makes your starships deploy -1 here
    }

    @Test
    public void Saber4ReactsForFreeWhenYourTieIsInSaberSquadron() {
        var scn = GetScenario();
        var saber4 = scn.GetDSCard("saber4");
        var pilot = scn.GetDSCard("pilot");
        var saber3 = scn.GetDSCard("saber3");
        var other = scn.GetDSCard("other");
        var kessel = scn.GetDSCard("kessel");
        scn.BoardAsPilot(saber3, other);
        battle(scn, true, saber3);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(saber4);
        scn.DSChooseCard(pilot);
        scn.DSChooseCard(kessel);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(saber4));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void Saber4CannotReactToABattleYouInitiated() {
        var scn = GetScenario();
        var saber4 = scn.GetDSCard("saber4");
        var tie = scn.GetDSCard("tie");
        battle(scn, false, tie);
        assertFalse(scn.DSCardActionAvailable(saber4));
    }

    @Test
    public void Saber4CannotReactToABattleWhereYouHaveNoTie() {
        var scn = GetScenario();
        var saber4 = scn.GetDSCard("saber4");
        var destroyer = scn.GetDSCard("destroyer");
        battle(scn, true, destroyer);
        assertFalse(scn.IsParticipatingInBattle(saber4));
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void Saber4IsImmuneToAttritionLessThanFourOnlyWithDs1814Piloting() {
        var scn = GetScenario();
        var saber4 = scn.GetDSCard("saber4");
        var pilot = scn.GetDSCard("pilot");
        var other = scn.GetDSCard("other");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, saber4);
        scn.BoardAsPilot(saber4, other);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), saber4), 0.001);
        scn.MoveCardsToDSHand(other);
        scn.BoardAsPilot(saber4, pilot);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), saber4), 0.001);
    }
}
