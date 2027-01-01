package com.gempukku.swccgo.cards.set205.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Overseeing It Personally (V) */
public class Card_205_018_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "205_18");
                    put("emperor", "9_109");
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
                    put("ozzel", "3_82");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OverseeingItPersonallyVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Overseeing It Personally", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void OverseeingItPersonallyVDeploysOnlyOnYourLeader() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("tarkin"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("tarkin"), scn.GetDSCard("card")));
    }

    @Test
    public void OverseeingItPersonallyVKeepsOpponentFromCancelingOrReducingForceDrainAtSameBattleground() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"));
        assertFalse(scn.game().getModifiersQuerying().cantCancelForceDrainAtLocation(scn.game().getGameState(), scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.LS, scn.DS));
        scn.AttachCardsTo(scn.GetDSCard("tarkin"), scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().cantCancelForceDrainAtLocation(scn.game().getGameState(), scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.LS, scn.DS));
        assertFalse(scn.game().getModifiersQuerying().cantCancelForceDrainAtLocation(scn.game().getGameState(), scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.DS, scn.DS));
    }

    @Test
    public void OverseeingItPersonallyVOnEmperorMayBePlacedInLostPileToRetrieveImperialLeader() {
        //test1: on Tarkin there is no such action
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tarkin"), scn.GetDSCard("emperor"));
        scn.AttachCardsTo(scn.GetDSCard("tarkin"), scn.GetDSCard("card"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("ozzel"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"))); //test1
        scn.AttachCardsTo(scn.GetDSCard("emperor"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("ozzel"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
        assertFalse(scn.GetDSLostPile().contains(scn.GetDSCard("ozzel")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("trooper")));
    }
}
