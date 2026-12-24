package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Why Didn't You Tell Me? */
public class Card_5_162_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("leia", "1_17"); // Leia Organa
                    put("sacrifice", "1_99"); // Noble Sacrifice
                    put("gift", "1_82"); // Gift Of The Mentor
                    put("ben", "1_100"); // Old Ben
                }},
                new HashMap<>() {{
                    put("card", "5_162"); // Why Didn't You Tell Me?
                    put("yours", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WhyDidntYouTellMeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Why Didn't You Tell Me?", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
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

    /** You battle the given characters with Vader, and both players draw one battle destiny. The initial attrition has just been calculated and you hold the Interrupt. */
    private VirtualTableScenario GetAttritionCalculated(String... participants) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("yours"));
        for (String name : participants)
            scn.MoveCardsToLocation(site, scn.GetLSCard(name));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.LSActivateForceCheat(0);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(2);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(true);
        return scn;
    }

    private void DrawDestinies(VirtualTableScenario scn, int... destinies) {
        for (int i = destinies.length; i > 0; --i)
            scn.PrepareDSDestiny(destinies[i - 1]);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassForceUseResponses();
        scn.PassCardPlayResponses();
        for (int i = 0; i < destinies.length; ++i)
            scn.PassDestinyDrawResponses();
    }

    @Test
    public void WhyDidntYouTellMeSubtractsOneDestinyFromOpponentsAttritionAndTotalPower() {
        var scn = GetAttritionCalculated("luke", "obi");
        scn.LSPass();
        int yourPower = scn.GetDSTotalPower();
        int power = scn.GetLSTotalPower();
        int attrition = scn.GetUnpaidDSAttrition();
        int opponentsAttrition = scn.GetUnpaidLSAttrition();
        int force = scn.GetDSForcePileCount();
        assertTrue(attrition >= 1);
        DrawDestinies(scn, 1);
        assertEquals(power - 1, scn.GetLSTotalPower());
        assertEquals(attrition - 1, scn.GetUnpaidDSAttrition());
        assertEquals(yourPower, scn.GetDSTotalPower());
        assertEquals(opponentsAttrition, scn.GetUnpaidLSAttrition());
        assertEquals(force - 0, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void WhyDidntYouTellMeDoesNotReduceAttritionOrTotalPowerBelowZero() {
        var scn = GetAttritionCalculated("luke");
        scn.LSPass();
        DrawDestinies(scn, 7);
        assertEquals(0, scn.GetLSTotalPower());
        assertEquals(0, scn.GetUnpaidDSAttrition());
    }

    /** May you play the Interrupt while the players respond to the initial attrition? */
    private boolean MayBePlayed(VirtualTableScenario scn) {
        if (scn.GetDecidingPlayer().equals(scn.LS))
            scn.LSPass();
        return scn.DSCardPlayAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void WhyDidntYouTellMeRequiresLukeInBattle() {
        var scn = GetAttritionCalculated("obi", "leia");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertFalse(MayBePlayed(scn));
    }

    @Test
    public void WhyDidntYouTellMeRequiresLukeToBeDefending() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("obi"), scn.GetDSCard("yours"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(2);
        scn.LSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(true);
        assertFalse(MayBePlayed(scn));
    }


    /** Your opponent plays the Interrupt and you respond by canceling it. */
    private void CancelPlayed(VirtualTableScenario scn, String name, PhysicalCardImpl... targets) {
        var interrupt = scn.GetLSCard(name);
        scn.LSPlayCard(interrupt);
        for (PhysicalCardImpl target : targets)
            scn.LSChooseCard(target);
        scn.PassForceUseResponses();
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, interrupt);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void WhyDidntYouTellMeCancelsGiftOfTheMentorAsUsedInterrupt() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("gift"));
        scn.SkipToLSTurn(Phase.CONTROL);
        CancelPlayed(scn, "gift");
    }

    @Test
    public void WhyDidntYouTellMeCancelsNobleSacrificeAsUsedInterrupt() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("motti"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sacrifice"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("motti"));
        scn.DSChooseCard(site);
        scn.PassForceUseResponses();
        var sacrifice = scn.GetLSCard("sacrifice");
        scn.LSPlayCard(sacrifice);
        scn.LSChooseCard(scn.GetDSCard("motti"));
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassResponses("ABOUT_TO_BE_PLACED_OUT_OF_PLAY_FROM_TABLE");
        scn.PassResponses("PLACED_OUT_OF_PLAY_FROM_TABLE");
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, sacrifice);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void WhyDidntYouTellMeCancelsOldBenAsUsedInterrupt() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("yours"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("ben"));
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.DSPass();
        CancelPlayed(scn, "ben");
    }
}
