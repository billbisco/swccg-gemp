package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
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

/** I Will Not Defer */
public class Card_12_043_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("palpatine", "12_28"); // Senator Palpatine
                    put("luke", "1_19"); // Luke Skywalker
                    put("other", "12_23"); // Queen Amidala, Ruler Of Naboo (AI)
                    put("card", "12_43"); // I Will Not Defer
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
    public void IWillNotDeferStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("I Will Not Defer", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private VirtualTableScenario GetStarted() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        return scn;
    }

    private int DrainAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        int life = scn.GetDSLifeForceRemaining();
        scn.LSForceDrainAt(site);
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return life - scn.GetDSLifeForceRemaining();
    }

    @Test
    public void IWillNotDeferSenatorFromHandAddsTwoToTheNextForceDrainAtABattleground() {
        var scn = GetStarted();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("other"));
        scn.MoveCardsToLSHand(scn.GetLSCard("palpatine"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard("palpatine")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        assertEquals(scn.GetDSIconsOnLocation(scn.GetDSStartingLocation()) + 2, DrainAt(scn, scn.GetDSStartingLocation()));
        // Only the next Force drain
        scn.DSPass();
        assertEquals(scn.GetDSIconsOnLocation(scn.GetLSStartingLocation()), DrainAt(scn, scn.GetLSStartingLocation()));
    }

    private VirtualTableScenario GetBattle(boolean peaceAgenda, boolean darkInitiates) {
        var scn = GetStarted();
        if (peaceAgenda)
            scn.StackCardsOn(scn.GetLSCard("card"), scn.GetLSCard("palpatine"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        if (darkInitiates) {
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
        }
        else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(scn.GetDSStartingLocation());
        }
        return scn;
    }

    @Test
    public void IWillNotDeferPeaceAgendaActivatesUpToTwoForceWhenOpponentInitiatesBattle() {
        var scn = GetBattle(true, true);
        int force = scn.GetLSForcePileCount();
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSDecided(2);
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetLSCard("card")));
        assertEquals(force + 2, scn.GetLSForcePileCount());
    }

    @Test
    public void IWillNotDeferActivatesNoForceWithoutAPeaceAgendaOrInYourOwnBattle() {
        var none = GetBattle(false, true);
        assertFalse(ResponseSteps.isOfferedInResponses(none, none.GetLSCard("card")));
        var yours = GetBattle(true, false);
        assertFalse(ResponseSteps.isOfferedInResponses(yours, yours.GetLSCard("card")));
    }
}
