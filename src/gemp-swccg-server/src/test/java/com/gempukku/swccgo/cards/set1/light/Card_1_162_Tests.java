package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Timer Mine */
public class Card_1_162_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_162"); // Timer Mine
                    put("droid", "1_18"); // LIN-V8K (Elleyein-Veeatekay)
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TimerMineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Timer Mine", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.AUTOMATED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MINE);
        }});
    }

    /** Timer Mine is deployed at Marketplace with the droid, Luke and four Dark Side characters there, and it is Light Side's next turn. */
    private void DeployAndAwaitExplosion(VirtualTableScenario scn, int destiny) {
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("droid"), scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.PrepareLSDestiny(destiny);
        scn.SkipToLSTurn();
        scn.PassAllResponses();
    }

    @Test
    public void TimerMineLosesOpponentsCharactersOfOpponentsChoiceEqualToDestinyAtStartOfOwnersNextTurn() {
        var scn = GetScenario();
        scn.StartGame();
        DeployAndAwaitExplosion(scn, 2);
        assertEquals(3, scn.DSGetCardChoiceCount());
        scn.DSChooseCards(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSFiller(1));
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSFiller(1)));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSFiller(2)));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("droid"));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }

    @Test
    public void TimerMineIsLostWithoutLosingCharactersWhenDestinyIsZero() {
        var scn = GetScenario();
        scn.StartGame();
        DeployAndAwaitExplosion(scn, 0);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSFiller(1), scn.GetDSFiller(2));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }

    @Test
    public void TimerMineMayNotDeployWithoutMiningDroidAtSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }
}
