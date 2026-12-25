package com.gempukku.swccgo.cards.set601.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_601_152_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("prophetess", "601_152");
                    put("destroyer", "1_302");
                    put("tatooine", "1_289");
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
    public void ProphetessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("prophetess").getBlueprint();

        assertEquals("Prophetess", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void ProphetessDeploysMinusOneAndForfeitPlusThreeAtSite() {
        var scn = GetScenario();
        var prophetess = scn.GetDSCard("prophetess");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");
        var dsSite = scn.GetDSStartingLocation();

        //test1: to a site; test2: aboard a starship at a system
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        scn.MoveCardsToDSHand(prophetess);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(prophetess, dsSite);
        assertEquals(force - 2, scn.GetDSForcePileCount()); //test1
        assertEquals(2 + 3, scn.GetForfeit(prophetess)); //test1
        scn.BoardAsPassenger(destroyer, prophetess);
        assertEquals(2, scn.GetForfeit(prophetess)); //test2
    }

    @Test
    public void ProphetessPeeksAtOpponentsReserveDeckAndMayShuffleItOncePerTurn() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var prophetess = scn.GetDSCard("prophetess");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, prophetess);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(luke);
        scn.DSUseCardAction(prophetess);
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSExpectDecision("Do you want to shuffle");
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertEquals(luke, scn.GetTopOfLSReserveDeck());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(prophetess));
    }
}
