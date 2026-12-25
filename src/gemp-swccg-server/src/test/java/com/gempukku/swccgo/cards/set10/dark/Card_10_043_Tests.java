package com.gempukku.swccgo.cards.set10.dark;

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

/** Kir Kanos */
public class Card_10_043_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("pike", "9_179"); // Force Pike
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("card", "10_43"); // Kir Kanos
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KirKanosStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Kir Kanos", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.REFLECTIONS_II);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROYAL_GUARD);
        }});
    }

    @Test
    public void KirKanosAddsOneBattleDestinyWhenArmedWithAForcePike() {
        for (boolean armed : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSStartingLocation();
            scn.SkipToLSTurn();
            scn.MoveCardsToLocation(site, scn.GetDSCard("card"), scn.GetLSCard("luke"));
            if (armed)
                scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("pike"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            scn.PassAllResponses();
            assertEquals(armed ? 1 : 0, scn.GetDSBattleDestinyCount());
        }
    }

    private VirtualTableScenario GetDeployPhase(boolean withEmperor) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("pike"));
        if (withEmperor)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("emperor"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void KirKanosLosesOneForceOnceInYourDeployPhase() {
        var scn = GetDeployPhase(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Use 1 Force"));
        int life = scn.GetDSLifeForceRemaining();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Lose 1 Force");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(life - 1, scn.GetDSLifeForceRemaining());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void KirKanosGoesToUsedPileWithHisCardsInstead() {
        var scn = GetDeployPhase(false);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Place in Used Pile");
        scn.PassAllResponses();
        scn.DSDecided("temp0"); // the order of Kir Kanos and his Force Pike
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSUsedPileCount());
        assertFalse(scn.GetDSCard("card").getZone().isInPlay());
    }

    @Test
    public void KirKanosMayUseOneForceInsteadWithTheEmperorOnTable() {
        var scn = GetDeployPhase(true);
        int force = scn.GetDSForcePileCount(), life = scn.GetDSLifeForceRemaining();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Use 1 Force");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(life, scn.GetDSLifeForceRemaining());
    }
}
