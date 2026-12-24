package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.timing.Action;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_2_143_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tat", "1_127");
                    put("revolution", "1_62");
                    put("revolution2", "1_62");
                }},
                new HashMap<>() {{
                    put("ds", "2_143");
                }},
                40,
                40,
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
    public void DeathStarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ds").getBlueprint();

        assertEquals(Title.Death_Star, card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.DARK_FORCE);
            add(Icon.MOBILE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
    }

    @Test
    public void DeathStarExtraRegularMoveMayUseHyperspeedOutsideMovePhase() {
        var scn = GetScenario();
        var ds = scn.GetDSCard("ds");
        var tat = scn.GetLSCard("tat");

        scn.StartGame();
        scn.MoveLocationToTable(ds);
        scn.MoveLocationToTable(tat);
        scn.DSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.CONTROL);

        Action duringControl = ds.getBlueprint().getRegularMoveAction(
                scn.DS, scn.game(), ds, false, 0, false, false, Filters.any);
        assertNull(duringControl);

        Action extraRegular = ds.getBlueprint().getRegularMoveAction(
                scn.DS, scn.game(), ds, false, 0, true, false, Filters.any);
        assertNotNull(extraRegular);
    }

    @Test
    public void DeathStarAsStartingLocationLetsLightSideGoFirst() {
        var scn = new VirtualTableScenario(new HashMap<>(), new HashMap<>(), 40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DSStartingLocation("2_143"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        //test1: Light Side takes the first turn
        //test2: the Death Star is at parsec 0

        scn.StartGame();

        assertEquals(scn.LS, scn.GetCurrentPlayer()); //test1
        assertEquals(1, scn.GetLSTurnCount()); //test1
        assertEquals(0, scn.GetDSTurnCount()); //test1
        assertEquals(0, scn.GetDSStartingLocation().getParsec(), scn.epsilon); //test2
    }

    @Test
    public void DeathStarDeploysAtParsecZeroAndMovesOneParsecPerMovePhase() {
        var scn = GetScenario();
        //test1: another starting location, so Dark Side goes first
        //test2: deployed from hand it is at parsec 0
        //test3: it moves one parsec, not two
        //test4: moving uses 1 Force

        var ds = scn.GetDSCard("ds");

        scn.StartGame();
        assertEquals(scn.DS, scn.GetCurrentPlayer()); //test1
        scn.MoveCardsToDSHand(ds);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(ds);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, ds);
        assertEquals(0, ds.getParsec(), scn.epsilon); //test2

        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(ds);
        scn.DSExpectDecision("Choose parsec to move to");
        assertEquals(List.of("1"), scn.DSGetMultipleChoices()); //test3
        scn.DSChoose("1");
        scn.PassAllResponses();
        assertEquals(1, ds.getParsec(), scn.epsilon); //test3
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test4
    }

    @Test
    public void DeathStarIsImmuneToRevolution() {
        var scn = GetScenario();

        var ds = scn.GetDSCard("ds");
        var tat = scn.GetLSCard("tat");
        var revolution = scn.GetLSCard("revolution");

        scn.StartGame();
        scn.MoveLocationToTable(ds);
        scn.MoveLocationToTable(tat);
        scn.MoveCardsToLSHand(revolution);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSDeployCard(revolution);

        assertTrue(scn.LSHasCardChoiceAvailable(tat));
        assertTrue(scn.LSHasCardChoiceNotAvailable(ds));
    }
}
