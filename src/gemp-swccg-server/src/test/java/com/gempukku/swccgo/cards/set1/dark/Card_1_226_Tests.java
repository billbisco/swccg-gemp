package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_226_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jungle", "1_137");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("necklace", "1_226");
                    put("bay", "1_297");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("evazan", "1_172");
                    put("dsJungle", "1_298");
                }}
        );
    }

    @Test
    public void OrganasCeremonialNecklaceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("necklace").getBlueprint();

        assertEquals("Organa's Ceremonial Necklace", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FORCE_DRAIN_MULTI_PARTICIPANT);
        }});
    }

    @Test
    public void OrganasCeremonialNecklaceIsStolenWhenTargetedImperialReachesIt() {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        var necklace = scn.GetDSCard("necklace");
        var bay = scn.GetDSCard("bay");
        var trooper = scn.GetDSCard("trooper");
        var evazan = scn.GetDSCard("evazan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: any Yavin 4 site only
        //test2: targets an Imperial, not an alien
        //test3: stolen when he reaches the site
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(jungle, trooper, evazan);
        scn.MoveCardsToDSHand(necklace);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(necklace);
        assertTrue(scn.DSHasCardChoicesAvailable(jungle, bay));
        assertFalse(scn.DSHasCardChoiceAvailable(dsSite)); //test1
        scn.DSChooseCard(bay);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bay, necklace));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSMoveCard(trooper, bay);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, necklace)); //test3
    }

    @Test
    public void OrganasCeremonialNecklaceAddsOneToForceDrainAndMayPassToAdjacentSiteYouControl() {
        var scn = GetScenario();
        var necklace = scn.GetDSCard("necklace");
        var bay = scn.GetDSCard("bay");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var dsJungle = scn.GetDSCard("dsJungle");

        scn.StartGame();
        //test1: adds 1 where present
        //test2: passes for free to the Imperial at the adjacent site
        //test3: adds 1 to the Force drain there too
        scn.MoveLocationToTable(dsJungle);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, trooper);
        scn.MoveCardsToLocation(dsJungle, trooper2);
        scn.AttachCardsTo(bay, necklace);
        necklace.setTargetedCard(com.gempukku.swccgo.common.TargetId.UTINNI_EFFECT_TARGET_1, null, trooper, Filters.any);
        scn.SkipToPhase(Phase.CONTROL);
        int bayDrain = Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), bay, scn.DS));
        int jungleDrain = Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), dsJungle, scn.DS));
        scn.DSForceDrainAt(bay);
        scn.PassForceDrainStartResponses();
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper2, necklace)); //test2
        assertEquals(bayDrain + 1, scn.GetForceDrainTotal()); //test1
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSForceDrainAt(dsJungle);
        scn.PassAllResponsesUntil("pass");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(jungleDrain + 1, scn.GetForceDrainTotal()); //test3
        assertTrue(scn.IsAttachedTo(trooper2, necklace));
    }
}
