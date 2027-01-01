package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_067_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mask", "1_67");
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("bay", "1_129");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                }},
                10,
                10,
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
    public void TuskenBreathMaskStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mask").getBlueprint();

        assertEquals("Tusken Breath Mask", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
    }

    private void WinBattle(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToLSHand(scn.GetLSCard("mask"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetDSCard("stormtrooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.LSExpectDecision("Battle winner and loser determined");
    }

    @Test
    public void TuskenBreathMaskDeploysWhereBattleJustWonTargetingCharacterNotAtTatooine() {
        var scn = GetScenario();
        var mask = scn.GetLSCard("mask");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        //test1: only your characters away from Tatooine may be targeted
        //test2: deploys on the battle site
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        WinBattle(scn, site);
        scn.LSPlayCard(mask);
        scn.LSChooseCard(site);
        assertFalse(scn.LSHasCardChoiceAvailable(obi)); //test1
        scn.LSChooseCard(luke);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(site, mask)); //test2
    }

    @Test
    public void TuskenBreathMaskMayNotBeDeployedOutsideOfWinningBattle() {
        var scn = GetScenario();
        var mask = scn.GetLSCard("mask");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSHand(mask);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), obi);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertFalse(scn.LSCardPlayAvailable(mask));
    }

    @Test
    public void TuskenBreathMaskMayNotBeDeployedAtNonTatooineSite() {
        var scn = GetScenario();
        var mask = scn.GetLSCard("mask");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(mask);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToLocation(site, obi, stormtrooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.DSExpectDecision("Choose Force to lose or a card from battle to forfeit");
    }

    @Test
    public void TuskenBreathMaskTargetTakesMaskUponReachingAndGainsBonusOnlyOnTatooine() {
        var scn = GetScenario();
        var mask = scn.GetLSCard("mask");
        var luke = scn.GetLSCard("luke");
        var bay = scn.GetLSCard("bay");

        //test1: no bonus before the target reaches the mask
        //test2: attached to the target on reaching it
        //test3: power and forfeit +2 and immunity to attrition of exactly 3
        //test4: no bonus while away from Tatooine, mask stays
        var site = scn.GetDSStartingLocation();
        var querying = scn.game().getModifiersQuerying();

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.AttachCardsTo(site, mask);
        mask.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, null, luke, Filters.sameCardId(luke));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(3, scn.GetPower(luke)); //test1
        scn.MoveCardsToLocation(site, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(luke, mask)); //test2
        assertEquals(5, scn.GetPower(luke)); //test3
        assertEquals(9, scn.GetForfeit(luke));
        assertEquals(3, querying.getImmunityToAttritionOfExactly(scn.gameState(), luke), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        assertTrue(scn.IsAttachedTo(luke, mask)); //test4
        assertEquals(3, scn.GetPower(luke));
        assertEquals(7, scn.GetForfeit(luke));
    }
}
