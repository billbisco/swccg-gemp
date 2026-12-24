package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Captive Pursuit */
public class Card_5_037_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pursuit", "5_37"); // Captive Pursuit
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("array", "5_108"); // Interrogation Array
                    put("delivery", "5_123"); // Special Delivery
                    put("dungeon", "6_164"); // Jabba's Palace: Dungeon
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CaptivePursuitStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pursuit").getBlueprint();

        assertEquals("Captive Pursuit", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** A stormtrooper escorts captive Leia; a battle was just initiated there by Light against him and Vader or alone. */
    private VirtualTableScenario GetBattleScenario(boolean vader) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetLSCard("leia"), scn.GetLSCard("luke"));
        scn.CaptureCardWith(scn.GetDSFiller(1), scn.GetLSCard("leia"));
        if (vader)
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("pursuit"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSExpectDecision("BATTLE_INITIATED");
        scn.DSPass();
        return scn;
    }

    private void Play(VirtualTableScenario scn) {
        scn.LSPlayUsedInterrupt(scn.GetLSCard("pursuit"));
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("pursuit"));
        assertTrue(scn.GetLSCard("leia").isCaptive());
    }

    @Test
    public void CaptivePursuitUsedReleasesCaptiveIfYouWinBattle() {
        var scn = GetBattleScenario(false);
        Play(scn);
        // Luke's power 3 against 1
        scn.SkipToEndOfPowerSegment(false);
        while (!scn.LSReleaseDecisionAvailable())
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("leia").isCaptive());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
    }

    @Test
    public void CaptivePursuitUsedDoesNotReleaseCaptiveIfYouLoseBattle() {
        var scn = GetBattleScenario(true);
        Play(scn);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("leia").isCaptive());
        assertTrue(scn.IsAttachedTo(scn.GetDSFiller(1), scn.GetLSCard("leia")));
    }

    @Test
    public void CaptivePursuitUsedNeedsCaptivePresentAtTheBattle() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1), scn.GetLSCard("leia"));
        scn.CaptureCardWith(scn.GetDSFiller(1), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(site, scn.GetDSFiller(2), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("pursuit"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(2);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSExpectDecision("BATTLE_INITIATED");
        scn.DSPass();
        scn.LSExpectDecision("BATTLE_INITIATED");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("pursuit")));
    }

    @Test
    public void CaptivePursuitLostCancelsInterrogationArrayAndSpecialDelivery() {
        for (String name : new String[]{"array", "delivery"}) {
            var scn = GetScenario();
            var card = scn.GetDSCard(name);
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("dungeon"));
            scn.AttachCardsTo(scn.GetDSCard("dungeon"), card);
            scn.MoveCardsToLSHand(scn.GetLSCard("pursuit"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertFalse(scn.LSPlayUsedInterruptAvailable(scn.GetLSCard("pursuit")));
            scn.LSPlayLostInterrupt(scn.GetLSCard("pursuit"));
            scn.LSChooseCard(card);
            scn.PassAllResponses();
            assertInZone(Zone.TOP_OF_LOST_PILE, card);
            assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("pursuit"));
        }
    }
}
