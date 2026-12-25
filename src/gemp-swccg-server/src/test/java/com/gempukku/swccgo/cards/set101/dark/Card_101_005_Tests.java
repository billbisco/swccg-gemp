package com.gempukku.swccgo.cards.set101.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_101_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("chewie", "2_3");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "101_5");
                    put("core", "1_283");
                    put("trooper", "1_194");
                    put("tanbris", "1_185");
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
    public void VaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("vader").getBlueprint();

        assertEquals("Vader", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void VaderDeploysOnlyOnDeathStar() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var core = scn.GetDSCard("core");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveCardsToDSHand(vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(vader);
        assertFalse(scn.DSHasCardChoiceAvailable(dsSite));
        scn.DSChooseCard(core);
        scn.PassAllResponses();
        assertAtLocation(core, vader);
    }

    @Test
    public void VaderMayNotDeployWithTwoUniqueOpponentsCharactersOnTable() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var rebel = scn.GetLSCard("rebel");
        var vader = scn.GetDSCard("vader");
        var core = scn.GetDSCard("core");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(core);
        scn.MoveCardsToDSHand(vader);
        scn.MoveCardsToLocation(lsSite, luke, rebel);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(vader));
        scn.MoveCardsToLocation(lsSite, leia);
        scn.DSPass();
        scn.LSPass();
        scn.SkipToLSTurn(Phase.DRAW);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(vader));
    }

    private VirtualTableScenario LoseBattle(int destiny) {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var chewie = scn.GetLSCard("chewie");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, vader, trooper, luke, chewie, leia);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.SkipToPowerSegment();
        scn.SkipBattleDestinyDraws(false);
        scn.PrepareDSDestiny(destiny);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void VaderChokesImperialPresentWhenDestinyIsMoreThanFourInLosingBattle() {
        var scn = LoseBattle(5);
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        System.out.println("DBG " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + (scn.GetCurrentDecision().getDecisionParameters().get("actionText") != null ? java.util.Arrays.toString(scn.GetCurrentDecision().getDecisionParameters().get("actionText")) : ""));
        assertFalse(scn.DSHasCardChoiceAvailable(luke));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(trooper));
    }

    @Test
    public void VaderChokesNobodyWhenDestinyIsFour() {
        var scn = LoseBattle(4);
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        scn.DSExpectDecision("to forfeit");
        assertAtLocation(lsSite, trooper, vader);
    }
}
