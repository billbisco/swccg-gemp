package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tarfful", "216_42");
                    put("yoda", "207_10");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("back", "1_272");
                    put("box", "1_262");
                }},
                20,
                20,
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
    public void TarffulStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tarfful").getBlueprint();

        assertEquals("Tarfful", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_16);
            add(Icon.ALIEN);
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        assertEquals(Species.WOOKIEE, card.getSpecies());
    }

    @Test
    public void TarffulRoarOfFourIsUsedAsDefenseValue() {
        var scn = GetScenario();
        var tarfful = scn.GetLSCard("tarfful");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, tarfful);
        assertEquals(4, scn.GetDefense(tarfful));
    }

    @Test
    public void TarffulNamesInterruptThatMayNotBePlayedForRemainderOfBattle() {
        var scn = GetScenario();
        var tarfful = scn.GetLSCard("tarfful");
        var vader = scn.GetDSCard("vader");
        var back = scn.GetDSCard("back");
        var box = scn.GetDSCard("box");
        var dsSite = scn.GetDSStartingLocation();

        //test1: named Interrupt; test2: another one; test3: after the battle
        scn.StartGame();
        scn.MoveCardsToDSHand(back, box);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
        scn.DSActivateForceCheat(3);
        scn.MoveCardsToLocation(dsSite, tarfful, vader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(tarfful);
        scn.LSChoose("The Empire's Back");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(back)); //test1
        assertTrue(scn.DSCardPlayAvailable(box)); //test2
        scn.PassWeaponsSegmentActions();
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(back)); //test3
    }

    @Test
    public void TarffulPlacesYodaAboutToBeLostInOwnersHandOncePerGame() {
        var scn = GetScenario();
        var tarfful = scn.GetLSCard("tarfful");
        var yoda = scn.GetLSCard("yoda");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, tarfful);
        scn.MoveCardsToLocation(dsSite, yoda, vader);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareDSDestiny(7);
        scn.SkipToDamageSegment(true);
        scn.DSPass();
        scn.LSChooseCard(yoda);
        scn.LSUseCardAction(tarfful);
        scn.PassAllResponses();
        assertInHand(yoda);
    }
}
