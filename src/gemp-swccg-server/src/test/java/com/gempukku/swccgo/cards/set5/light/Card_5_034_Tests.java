package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

/** As Good As Gone */
public class Card_5_034_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_34");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("kabe", "1_14");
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
                VirtualTableScenario.Open);
    }

    @Test
    public void AsGoodAsGoneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("As Good As Gone", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AsGoodAsGoneReturnsYourSmugglerGamblerOrThiefToHandForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("kabe"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("han"), scn.GetLSCard("kabe")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("han"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }

    @Test
    public void AsGoodAsGoneMayBePlayedOnlyInYourMovePhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void AsGoodAsGoneMayNotTargetMissingSmuggler() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        scn.MakeCardGoMissing(scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
