package com.gempukku.swccgo.cards.set203.light;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** CT-5555 (Fives) */
public class Card_203_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "203_2"); // CT-5555 (Fives)
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("trooper", "1_194"); // Stormtrooper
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
    public void FivesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("CT-5555 (Fives)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.VIRTUAL_SET_3);
            add(Icon.WARRIOR);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLONE_TROOPER);
            add(Keyword.SPY);
        }});
    }

    @Test
    public void FivesTakesDrawnDestinyOfFiveIntoHand() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        DrawBattleDestiny(scn, 5);
        var destiny = scn.GetLSDestiny(5);
        scn.LSUseCardAction(card, "into hand");
        scn.PassAllResponses();
        assertInHand(destiny);
    }

    @Test
    public void FivesOffersNothingForDestinyOfFour() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        DrawBattleDestiny(scn, 4);
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(card, "into hand"));
    }

    @Test
    public void FivesDestinyOfFiveCancelsImmunityOfDarkJediPresentUntilEndOfTurn() {
        var scn = GetScenario();
        var emperor = scn.GetDSCard("emperor");

        TargetEmperor(scn, 5);
        assertFalse(scn.IsImmuneToAttrition(emperor));
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(VirtualTableScenario.DS, scn.GetCurrentPlayer());
        assertTrue(scn.IsImmuneToAttrition(emperor));
    }

    @Test
    public void FivesAnotherDestinyLeavesImmunityOfDarkJedi() {
        var scn = GetScenario();
        var emperor = scn.GetDSCard("emperor");

        TargetEmperor(scn, 4);
        assertTrue(scn.IsImmuneToAttrition(emperor));
    }

    private void DrawBattleDestiny(VirtualTableScenario scn, int destiny) {
        var card = scn.GetLSCard("card");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(destiny);
        scn.PassWeaponsSegmentActions();
        scn.PassPowerSegmentActions();
        scn.PassAllResponses();
        scn.LSChooseYes();
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().contains("esponses") && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(card)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    private void TargetEmperor(VirtualTableScenario scn, int destiny) {
        var card = scn.GetLSCard("card");
        var emperor = scn.GetDSCard("emperor");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, emperor);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(card, "Dark Jedi");
        scn.LSChooseCard(emperor);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }
}
