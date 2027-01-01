package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sanctuary", "4_17");
                    put("field", "4_81");
                    put("fieldTwo", "4_81");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("fieldThree", "4_155");
                    put("tie", "1_304");
                    put("imperialClass", "1_302");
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
    public void AsteroidSanctuaryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sanctuary").getBlueprint();

        assertEquals("Asteroid Sanctuary", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    /** Three asteroid sectors at Tatooine; the Effect in Light Side's hand. */
    private VirtualTableScenario GetSectorScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        for (PhysicalCardImpl sector : new PhysicalCardImpl[]{scn.GetLSCard("field"), scn.GetLSCard("fieldTwo"), scn.GetDSCard("fieldThree")}) {
            var placement = scn.gameState().getLocationPlacement(scn.game(), sector, null, null).stream()
                    .filter(candidate -> "Tatooine".equals(candidate.getParentSystem()))
                    .findFirst().orElseThrow();
            scn.MoveLocationToTable(sector, placement);
        }
        return scn;
    }

    @Test
    public void AsteroidSanctuaryDeploysOnlyOnAsteroidSectorYouControl() {
        var scn = GetSectorScenario();
        var sanctuary = scn.GetLSCard("sanctuary");
        //test1: controlled sector
        //test2: contested and empty sectors, and a controlled system
        scn.MoveCardsToLocation(scn.GetLSCard("field"), scn.GetLSCard("corvette"));
        scn.MoveCardsToLocation(scn.GetLSCard("fieldTwo"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(sanctuary);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(sanctuary);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("field"))); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("fieldTwo"), scn.GetDSCard("fieldThree"), scn.GetLSCard("tatooine"))); //test2
        scn.LSChooseCard(scn.GetLSCard("field"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("field"), sanctuary));
    }

    @Test
    public void AsteroidSanctuaryMakesOpponentLoseForceForEachSectorNotOccupiedByOpponent() {
        //test1: the unoccupied sectors count, the occupied one does not
        //test2: only once
        var scn = GetSectorScenario();
        var sanctuary = scn.GetLSCard("sanctuary");
        scn.AttachCardsTo(scn.GetLSCard("field"), sanctuary);
        scn.MoveCardsToLocation(scn.GetLSCard("field"), scn.GetLSCard("corvette"));
        scn.MoveCardsToLocation(scn.GetLSCard("fieldTwo"), scn.GetDSCard("tie"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(sanctuary, "lose 2 Force");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount()); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(sanctuary)); //test2
    }

    @Test
    public void AsteroidSanctuaryForceLossHappensAtEndOfControlPhaseIfNotUsedBefore() {
        var scn = GetSectorScenario();
        scn.AttachCardsTo(scn.GetLSCard("field"), scn.GetLSCard("sanctuary"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.PassControlActions();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 3, scn.GetDSLostPileCount());
    }

    @Test
    public void AsteroidSanctuaryIsCanceledOnlyWhenOpponentControlsTheLocation() {
        for (boolean contested : new boolean[]{true, false}) {
            var scn = GetSectorScenario();
            var sanctuary = scn.GetLSCard("sanctuary");
            var field = scn.GetLSCard("field");
            scn.AttachCardsTo(field, sanctuary);
            if (contested)
                scn.MoveCardsToLocation(field, scn.GetLSCard("corvette"));
            scn.MoveCardsToLocation(field, scn.GetDSCard("imperialClass"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(contested, scn.IsAttachedTo(field, sanctuary));
        }
    }
}
