package com.gempukku.swccgo.cards.set112.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_112_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("honor", "9_33");
                    put("generic", "101_1");
                    put("tatooineSite", "1_133");
                }},
                new HashMap<>() {{
                    put("escape", "112_16");
                    put("trooper", "1_194");
                    put("scout", "3_156");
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
    public void NoEscapeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("escape").getBlueprint();

        assertEquals("No Escape", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle("Alter"));
    }

    @Test
    public void NoEscapeTakesTopCardOfLostPileIntoHandWhenDeployed() {
        var scn = GetScenario();
        var escape = scn.GetDSCard("escape");
        var trooper = scn.GetDSCard("trooper");
        var scout = scn.GetDSCard("scout");

        scn.StartGame();
        scn.MoveCardsToDSHand(escape);
        scn.MoveCardsToTopOfDSLostPile(scout, trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(escape);
        scn.PassResponses("Deploying");
        scn.LSPass();
        scn.DSUseCardAction(escape, "Lost Pile");
        scn.PassAllResponses();
        assertInHand(trooper);
        assertInZone(Zone.LOST_PILE, scout);
    }

    @Test
    public void NoEscapeTakingTopCardOfLostPileIsOptional() {
        var scn = GetScenario();
        var escape = scn.GetDSCard("escape");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToDSHand(escape);
        scn.MoveCardsToTopOfDSLostPile(trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(escape);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(escape));
    }
}
