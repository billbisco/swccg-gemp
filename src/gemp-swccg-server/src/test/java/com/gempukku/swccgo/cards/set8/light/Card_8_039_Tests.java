package com.gempukku.swccgo.cards.set8.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wonder", "8_39");
                    put("han", "1_11");
                    put("one", "8_41");
                    put("count", "8_37");
                    put("warroom", "1_139");
                    put("trooper", "1_28");
                    put("docking", "1_129");
                }},
                new HashMap<>() {{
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

        assertEquals("I Wonder Who They Found", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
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
    public void IWonderWhoTheyFoundDeploysOnHanOrYourWarRoomAndTakesOneOfItsEffectsIntoHandOnceEachDeployPhase() {
        var scn = GetScenario();
        var wonder = scn.GetLSCard("wonder");
        var han = scn.GetLSCard("han");
        var one = scn.GetLSCard("one");
        var count = scn.GetLSCard("count");
        var warroom = scn.GetLSCard("warroom");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(warroom);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han, trooper);
        scn.MoveCardsToLSHand(wonder);
        scn.MoveCardsToBottomOfLSReserveDeck(one, count);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(wonder);
        assertTrue(scn.LSHasCardChoicesAvailable(han, warroom));
        assertTrue(scn.LSHasCardChoiceNotAvailable(trooper));
        scn.LSChooseCard(warroom);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(warroom, wonder));
        scn.DSPass();
        scn.LSUseCardAction(wonder, "Take card into hand");
        assertTrue(scn.LSHasCardChoicesAvailable(one, count));
        scn.LSChooseCard(count);
        scn.PassAllResponses();
        assertInHand(count);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(wonder));
    }

    @Test
    public void IWonderWhoTheyFoundMakesHanImmuneToAttritionLessThanFourOnlyAtExteriorBattlegroundSite() {
        var scn = GetScenario();
        var wonder = scn.GetLSCard("wonder");
        var han = scn.GetLSCard("han");
        var mq = scn.game().getModifiersQuerying();

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han);
        scn.AttachCardsTo(han, wonder);
        assertEquals(4, mq.getImmunityToAttritionLessThan(scn.gameState(), han), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        assertEquals(0, mq.getImmunityToAttritionLessThan(scn.gameState(), han), scn.epsilon);
    }
}
