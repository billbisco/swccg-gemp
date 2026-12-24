package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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
import static org.junit.Assert.assertTrue;

public class Card_213_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
            new HashMap<>() {{
                put("han", "1_11");
                    put("spy", "7_5");
                    put("luke", "1_19");
                    put("trooper", "1_28");
            }},
            new HashMap<>() {{
                put("margo", "213_9");
            }},
            10,
            10,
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
    public void MargoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("margo").getBlueprint();
        
        assertEquals("Margo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CRIMSON_DAWN);
            add(Keyword.FEMALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.MARGO);
        }});
    }

    @Test
    public void MargoDrawDestinyResolvesWhenDestinyDrawFails() {
        //test1: the action resolves with no Reserve Deck to draw from
        //test2: the game continues in opponent's deploy phase
        var scn = GetScenario();

        var margo = scn.GetDSCard("margo");
        var han = scn.GetLSCard("han");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, margo, han);

        scn.SkipToLSTurn(Phase.DEPLOY);
        while (scn.GetDSReserveDeckCount() > 0)
            scn.MoveCardsToTopOfDSUsedPile(scn.GetTopOfDSReserveDeck());
        int forcePileBefore = scn.GetDSForcePileCount();

        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(margo, "Draw Destiny"));
        scn.DSUseCardAction(margo, "Draw Destiny");
        scn.PassAllResponses();

        assertEquals(forcePileBefore - 1, scn.GetDSForcePileCount()); //test1
        assertTrue(scn.AwaitingLSDeployPhaseActions()); //test2
    }

    @Test
    public void MargoBreaksCoverOfOpponentsUndercoverSpyHereForOneForce() {
        var scn = GetScenario();
        //test1: the spy's cover is broken for 1 Force
        //test2: once per deploy phase, whichever choice was used

        var margo = scn.GetDSCard("margo");
        var spy = scn.GetLSCard("spy");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, margo, spy);
        scn.MakeCardGoUndercover(spy);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(margo, "'Break cover'");
        scn.DSChooseCard(spy);
        scn.PassAllResponses();
        assertFalse(spy.isUndercover()); //test1
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test1
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(margo)); //test2
    }

    @Test
    public void MargoMayOnlyBeUsedInOpponentsDeployPhase() {
        var scn = GetScenario();
        //test1: not in your own deploy phase
        //test2: not in opponent's control phase

        var margo = scn.GetDSCard("margo");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), margo, scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(margo)); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(margo)); //test2
    }

    /** Margo faces two Light Side characters and draws the given destiny; returns the Force Light Side then uses to initiate battle. */
    private int ForceUsedToInitiateBattle(VirtualTableScenario scn, int destiny) {
        var margo = scn.GetDSCard("margo");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, margo, scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(margo, "Draw Destiny");
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MargoMakesBattleHereCostOneMoreIfDestinyEqualsNumberOfOpponentsCharacters() {
        //test1: destiny 2 equals the two characters
        //test2: destiny 3 does not
        assertEquals(2, ForceUsedToInitiateBattle(GetScenario(), 2)); //test1
        assertEquals(1, ForceUsedToInitiateBattle(GetScenario(), 3)); //test2
    }
}
