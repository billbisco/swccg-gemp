package com.gempukku.swccgo.cards.set2.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

public class Card_2_088_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("curse", "2_88");
                    put("black4", "2_151");
                    put("black3", "1_300");
                    put("lone", "1_257");
                    put("vader", "1_168");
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
    public void Ds614StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("curse").getBlueprint();

        assertEquals("DS-61-4", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    private VirtualTableScenario BattlePiloting(String name) {
        var scn = GetScenario();
        var curse = scn.GetDSCard("curse");
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard(name), xwing);
        scn.BoardAsPilot(scn.GetDSCard(name), curse);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        return scn;
    }

    @Test
    public void Ds614AddsThreeToPowerAndDrawsNoBattleDestinyPilotingAnotherStarfighter() {
        var scn = BattlePiloting("black3");
        var black3 = scn.GetDSCard("black3");
        assertEquals(4, scn.GetPower(black3));
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void Ds614DrawsBattleDestinyPilotingBlack4() {
        var scn = BattlePiloting("black4");
        var black4 = scn.GetDSCard("black4");
        assertEquals(5, scn.GetPower(black4));
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void Ds614TakesLonePilotIntoHandForOneForce() {
        var scn = GetScenario();
        var curse = scn.GetDSCard("curse");
        var black4 = scn.GetDSCard("black4");
        var lone = scn.GetDSCard("lone");
        var vader = scn.GetDSCard("vader");
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, black4);
        scn.BoardAsPilot(black4, curse);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(lone, vader);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(curse, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(lone);
        scn.PassAllResponses();
        assertInHand(lone);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }
}
