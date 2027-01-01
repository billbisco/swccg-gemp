package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rey", "204_9");
                    put("falcon", "1_143");
                    put("yavin", "1_135");
                    put("shipyard", "204_27");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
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
    public void ReyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rey").getBlueprint();

        assertEquals("Rey", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.RESISTANCE);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.SCAVENGER);
        }});
        assertTrue(card.hasPersona(Persona.REY));
    }

    @Test
    public void ReyAddsThreeToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var rey = scn.GetLSCard("rey");
        var falcon = scn.GetLSCard("falcon");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(yavin, falcon);
        scn.BoardAsPilot(falcon, rey);
        assertEquals(3 + 3, scn.GetPower(falcon));
    }

    @Test
    public void ReyMayTakeAnyCardFromUsedPileIntoHandWhenDeployed() {
        var scn = GetScenario();
        var rey = scn.GetLSCard("rey");
        var luke = scn.GetLSCard("luke");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(rey);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(rey);
        scn.LSChooseCard(lsSite);
        scn.PassResponses("Use 4 Force");
        scn.MoveCardsToTopOfLSUsedPile(luke);
        scn.DSPass();
        scn.LSUseCardAction(rey, "Used Pile");
        scn.PassAllResponses();
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertInHand(luke);
    }

    @Test
    public void ReyDrawsBottomCardOfForcePileOncePerTurn() {
        var scn = GetScenario();
        var rey = scn.GetLSCard("rey");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, rey);
        scn.SkipToLSTurn(Phase.CONTROL);
        var bottom = scn.GetLSForcePile().getLast();
        scn.LSUseCardAction(rey, "Draw bottom card");
        scn.PassAllResponses();
        assertTrue(scn.GetLSHand().contains(bottom));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(rey));
    }

    @Test
    public void ReyTotalBattleDestinyPlusOneHereAndImmunityToAttrition() {
        var scn = GetScenario();
        var rey = scn.GetLSCard("rey");
        var shipyard = scn.GetLSCard("shipyard");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        //test1: total battle destiny; test2: less than 3; test3: less than 6 on Jakku
        scn.StartGame();
        scn.MoveLocationToTable(shipyard);
        scn.MoveCardsToLocation(dsSite, rey, trooper);
        var modifiers = scn.game().getModifiersQuerying();
        assertEquals(3, modifiers.getImmunityToAttritionLessThan(scn.gameState(), rey), scn.epsilon); //test2
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(3 + 1, scn.GetLSTotalDestiny()); //test1
        scn.MoveCardsToLocation(shipyard, rey);
        assertEquals(6, modifiers.getImmunityToAttritionLessThan(scn.gameState(), rey), scn.epsilon); //test3
    }
}
