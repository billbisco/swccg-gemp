package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Stinger (V) (Legacy Block 4, 1240_63 / 601_211): latest text. */
public class Card_601_211_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "2_3");
                    put("site", "1_128");
                }},
                new HashMap<>() {{
                    put("stinger", "601_211");
                    put("guri", "10_41");
                    put("pilot", "1_174");
                }},
                20,
                20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void StingerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("stinger").getBlueprint();
        
        assertEquals("Stinger", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NAV_COMPUTER);
            add(Icon.INDEPENDENT);
            add(Icon.SCOMP_LINK);
            add(Icon.REFLECTIONS_II);
            add(Icon.STARSHIP);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void StingerVHasTheLatestText() {
        var card = GetScenario().GetDSCard("stinger").getBlueprint();
        assertTrue(card.hasVirtualSuffix());
        assertNull(card.getLegacyVersion());
        assertEquals("May add 1 pilot. Guri deploys -3 aboard. While Guri piloting, during any control phase may draw top card of Reserve Deck (if Chewie or Leia on table, Force Pile instead) and immune to attrition < 5.", card.getGameText());
    }

    private float ImmunityToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void StingerVLetsGuriDeployAboardFor3LessAndIsImmuneToAttritionLessThan5WithHer() {
        //test1: no immunity without her
        //test2: she deploys aboard for 3
        //test3: with her piloting, immune to attrition < 5, and there is no room for a second pilot
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var guri = scn.GetDSCard("guri");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stinger);
        scn.MoveCardsToDSHand(guri, scn.GetDSCard("pilot"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(0, ImmunityToAttritionLessThan(scn, stinger), scn.epsilon); //test1
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("pilot"))); //test3
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(guri);
        scn.DSChooseCard(stinger);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(stinger, guri)); //test2
        assertEquals(force - 3, scn.GetDSForcePileCount()); //test2
        assertEquals(5, ImmunityToAttritionLessThan(scn, stinger), scn.epsilon); //test3
        scn.LSPass();
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("pilot"))); //test3
    }

    private VirtualTableScenario Piloted(String pilot, boolean chewieOnTable) {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stinger);
        scn.BoardAsPilot(stinger, scn.GetDSCard(pilot));
        if (chewieOnTable) {
            scn.MoveLocationToTable(scn.GetLSCard("site"));
            scn.MoveCardsToLocation(scn.GetLSCard("site"), scn.GetLSCard("chewie"));
        }
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void StingerVWithGuriDrawsTopCardOfReserveDeckOnceDuringEachControlPhase() {
        //test1: during your control phase, once
        //test2: during opponent's control phase too
        //test3: not with another pilot
        var scn = Piloted("guri", false);
        var stinger = scn.GetDSCard("stinger");
        var top = scn.GetTopOfDSReserveDeck();
        assertFalse(scn.DSCardActionAvailable(stinger, "Force Pile")); //test1
        scn.DSUseCardAction(stinger, "Draw top card of Reserve Deck");
        scn.PassAllResponses();
        assertInHand(top); //test1
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(stinger)); //test1

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        top = scn.GetTopOfDSReserveDeck();
        scn.DSUseCardAction(stinger, "Draw top card of Reserve Deck");
        scn.PassAllResponses();
        assertInHand(top); //test2

        scn = Piloted("pilot", false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("stinger"))); //test3
    }

    @Test
    public void StingerVDrawsTopCardOfForcePileInsteadWhileChewieOnTable() {
        var scn = Piloted("guri", true);
        var stinger = scn.GetDSCard("stinger");
        var top = scn.GetTopOfDSForcePile();
        assertFalse(scn.DSCardActionAvailable(stinger, "Reserve Deck"));
        scn.DSUseCardAction(stinger, "Draw top card of Force Pile");
        scn.PassAllResponses();
        assertInHand(top);
    }

    private int ForceUsedForStingerWith(String pilot) {
        var scn = GetScenario();
        var stinger = scn.GetDSCard("stinger");
        var card = scn.GetDSCard(pilot);
        scn.StartGame();
        scn.MoveCardsToDSHand(stinger, card);
        scn.DSActivateForceCheat(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(stinger);
        scn.DSChooseCard(card);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(stinger, card));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void StingerVDeploysSimultaneouslyWithGuriForThreeLess() {
        //test1: 2 for Stinger, 6 - 3 for Guri
        //test2: full cost with another pilot: 2 + 2
        assertEquals(2 + 3, ForceUsedForStingerWith("guri")); //test1
        assertEquals(2 + 2, ForceUsedForStingerWith("pilot")); //test2
    }
}
