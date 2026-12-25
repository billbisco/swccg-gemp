package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pile", "4_39");
                    put("swamp", "4_87");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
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
    public void StonePileStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pile").getBlueprint();

        assertEquals("Stone Pile", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void StonePilePlacesTwoCardsFromOpponentsHandBeneathItAndReturnsThemWhenOpponentOccupiesTheSite() {
        var scn = GetScenario();
        var pile = scn.GetLSCard("pile");
        var swamp = scn.GetLSCard("swamp");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLSHand(pile);
        scn.MoveCardsToDSHand(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        int hand = scn.GetDSHandCount();
        scn.LSDeployCard(pile);
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(swamp);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(swamp, pile));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertEquals(2, scn.GetStackedCards(pile).size());
        assertEquals(hand - 2, scn.GetDSHandCount());

        scn.MoveCardsToLocation(swamp, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        assertInZone(Zone.LOST_PILE, pile);
        assertEquals(hand, scn.GetDSHandCount());
    }
}
