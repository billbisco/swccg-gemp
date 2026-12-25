package com.gempukku.swccgo.cards.set7.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_117_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("deathStar", "7_117");
                    put("plans", "1_46");
                    put("attackRun", "2_42");
                    put("warRoom", "1_139");
                    put("trench", "2_62");
                    put("red1", "1_144");
                    put("leader", "1_29");
                    put("torpedoes", "1_158");
                    put("revolution", "1_62");
                    put("t1", "2_19");
                    put("t2", "2_19");
                    put("t3", "2_19");
                }},
                new HashMap<>() {{
                    put("other", "2_143");
                }},
                20, 60,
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
        var card = scn.GetLSCard("deathStar").getBlueprint();

        assertEquals("Death Star", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getParsec());
        assertEquals(1, card.getHyperspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.MOBILE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DeathStarLightDeploysOnlyIfDeathStarPlansCompleted() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("deathStar"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("deathStar")));
        scn.game().getModifiersQuerying().completedUtinniEffect(scn.LS, scn.GetLSCard("plans"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("deathStar")));
    }

    @Test
    public void DeathStarLightMayNotDeployWhileDeathStarOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("other"));
        scn.MoveCardsToLSHand(scn.GetLSCard("deathStar"));
        scn.game().getModifiersQuerying().completedUtinniEffect(scn.LS, scn.GetLSCard("plans"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("deathStar")));
    }

    /** Light Side blows away the Death Star with an Attack Run; returns the Force Dark Side loses. */
    private int ForceLost() {
        var scn = GetScenario();
        var deathStar = scn.GetLSCard("deathStar");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("warRoom"));
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetLSCard("attackRun"));
        scn.MoveCardsToLocation(scn.GetLSCard("warRoom"), scn.GetLSCard("t1"), scn.GetLSCard("t2"), scn.GetLSCard("t3"));
        scn.MoveCardsToLocation(deathStar, scn.GetLSCard("red1"));
        scn.BoardAsPilot(scn.GetLSCard("red1"), scn.GetLSCard("leader"));
        scn.AttachCardsTo(scn.GetLSCard("red1"), scn.GetLSCard("torpedoes"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(7);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("attackRun"));
        scn.PassAllResponses();
        scn.PassResponses("Choose provide cover action");
        scn.PassAllResponses();
        int life = scn.GetDSLifeForceRemaining();
        for (int i = 0; i < 20 && !scn.AwaitingDSForceLossPayment(); ++i) {
            if (scn.GetCurrentDecision().getText().contains("performed first"))
                scn.PlayerDecided(scn.GetDecidingPlayer(), "0");
            scn.PassAllResponses();
        }
        scn.DSPayRemainingForceLossFromReserveDeck();
        return life - scn.GetDSLifeForceRemaining();
    }

    @Test
    public void DeathStarLightAddsEightToForceDarkSideLosesWhenBlownAway() {
        //two for each dark side icon at the Death Star (2) and Trench (1), and 8 more
        assertEquals(2 * (2 + 1) + 8, ForceLost());
    }

    @Test
    public void DeathStarLightIsImmuneToRevolution() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("deathStar"));
        scn.MoveCardsToLSHand(scn.GetLSCard("revolution"));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("revolution"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("deathStar")));
    }

    @Test
    public void DeathStarLightMayBeMovedByDarkSide() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("deathStar"));
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSCardActionAvailable(scn.GetLSCard("deathStar")));
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("deathStar")));
    }
}
