package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_39_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wonder", "8_39");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("warroom", "1_139");
                    put("count", "8_37");
                    put("one", "8_41");
                    put("too", "9_35");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("dswarroom", "1_287");
                    put("plains", "3_148");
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
    public void IWonderWhoTheyFoundStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wonder").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void IWonderWhoTheyFoundDeploysOnHanOrYourWarRoomOnly() {
        var scn = GetScenario();
        var wonder = scn.GetLSCard("wonder");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var warroom = scn.GetLSCard("warroom");
        var dswarroom = scn.GetDSCard("dswarroom");

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveLocationToTable(dswarroom);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han, luke);
        scn.MoveCardsToLSHand(wonder);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(wonder);
        assertTrue(scn.LSHasCardChoicesAvailable(han, warroom));
        assertFalse(scn.LSHasCardChoiceAvailable(luke));
        assertFalse(scn.LSHasCardChoiceAvailable(dswarroom));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(warroom);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(warroom, wonder));
    }

    @Test
    public void IWonderWhoTheyFoundTakesOneCardIntoHandOnceDuringEachOfYourDeployPhases() {
        var scn = GetScenario();
        //test1: exactly the three printed titles
        //test2: once per deploy phase
        //test3: again in the next one
        var wonder = scn.GetLSCard("wonder");
        var han = scn.GetLSCard("han");
        var count = scn.GetLSCard("count");
        var one = scn.GetLSCard("one");
        var too = scn.GetLSCard("too");

        scn.StartGame();
        scn.AttachCardsTo(han, wonder);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han);
        scn.MoveCardsToBottomOfLSReserveDeck(count, one, too);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(wonder, "Take card into hand"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(wonder, "Take card into hand");
        assertEquals(3, scn.LSGetSelectableCount()); //test1
        assertTrue(scn.LSHasCardChoicesAvailable(count, one, too));
        scn.LSChooseCard(one);
        scn.PassAllResponses();
        assertInHand(one);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(wonder, "Take card into hand")); //test2
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(wonder, "Take card into hand")); //test3
    }

    @Test
    public void IWonderWhoTheyFoundCannotTakeCardDuringOpponentsDeployPhase() {
        var scn = GetScenario();
        var wonder = scn.GetLSCard("wonder");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.AttachCardsTo(han, wonder);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(wonder, "Take card into hand"));
    }

    @Test
    public void IWonderWhoTheyFoundMakesHanImmuneToAttritionLessThanFourAtExteriorBattlegroundSiteOnly() {
        var scn = GetScenario();
        //test1: wherever the Effect is, at an exterior battleground site
        //test2: not at an interior battleground site or an exterior site that is no battleground
        var wonder = scn.GetLSCard("wonder");
        var han = scn.GetLSCard("han");
        var warroom = scn.GetLSCard("warroom");
        var plains = scn.GetDSCard("plains");

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveLocationToTable(plains);
        scn.AttachCardsTo(warroom, wonder);
        var query = scn.game().getModifiersQuerying();
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), han), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han);
        assertEquals(4, query.getImmunityToAttritionLessThan(scn.gameState(), han), scn.epsilon); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), han), scn.epsilon); //test2
        scn.MoveCardsToLocation(plains, han);
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), han), scn.epsilon);
    }

    @Test
    public void IWonderWhoTheyFoundDoesNotMakeAnotherRebelImmuneToAttrition() {
        var scn = GetScenario();
        var wonder = scn.GetLSCard("wonder");
        var han = scn.GetLSCard("han");
        var warroom = scn.GetLSCard("warroom");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.AttachCardsTo(warroom, wonder);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han, trooper);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), trooper), scn.epsilon);
    }
}
