package com.gempukku.swccgo.cards.set7.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Coordinated Attack */
public class Card_7_248_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("homeOne", "9_74"); // Home One
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "7_248"); // Coordinated Attack
                    put("tie1", "1_304"); // TIE Fighter
                    put("cannon", "2_158"); // Enhanced TIE Laser Cannon
                    put("devastator", "1_301"); // Devastator
                    put("marketplace", "12_176"); // Tatooine: Marketplace
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CoordinatedAttackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Coordinated Attack", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** A TIE Fighter (armed or not) and Devastator battle Home One and an X-wing at Dantooine. */
    private VirtualTableScenario GetBattleScenario(boolean armed) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("tie1"), scn.GetDSCard("devastator"), scn.GetLSCard("homeOne"), scn.GetLSCard("xwing"));
        if (armed)
            scn.AttachCardsTo(scn.GetDSCard("tie1"), scn.GetDSCard("cannon"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn;
    }

    private void PlayUsed(VirtualTableScenario scn) {
        scn.DSPlayUsedInterrupt(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("devastator")));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("xwing")));
        scn.DSChooseCard(scn.GetLSCard("homeOne"));
        scn.PassAllResponses();
    }

    @Test
    public void CoordinatedAttackUsedReducesTargetsPowerByFourInsteadOfFiringTheWeapon() {
        var scn = GetBattleScenario(true);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("cannon"), "Fire"));
        int force = scn.GetDSForcePileCount();
        PlayUsed(scn);
        assertEquals(9 - 4, scn.GetPower(scn.GetLSCard("homeOne")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("xwing")));
        assertEquals(force, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("cannon")));
    }

    @Test
    public void CoordinatedAttackUsedLastsUntilEndOfTurn() {
        var scn = GetBattleScenario(true);
        PlayUsed(scn);
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(9 - 4, scn.GetPower(scn.GetLSCard("homeOne")));
        scn.SkipToLSTurn();
        assertEquals(9, scn.GetPower(scn.GetLSCard("homeOne")));
    }

    @Test
    public void CoordinatedAttackUsedRequiresAStarshipWeaponInTheBattle() {
        var scn = GetBattleScenario(false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void CoordinatedAttackUsedMayNotBePlayedAfterTheWeaponFired() {
        var scn = GetBattleScenario(true);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("cannon"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }

    /** Light Side draws a 3 for battle destiny at Dantooine (or at Marketplace); Dark Side has this much Force. */
    private VirtualTableScenario GetDestinyScenario(boolean atSystem, int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("marketplace"));
        var location = atSystem ? scn.GetDSStartingLocation() : scn.GetDSCard("marketplace");
        if (atSystem)
            scn.MoveCardsToLocation(location, scn.GetLSCard("homeOne"), scn.GetDSCard("devastator"), scn.GetDSCard("tie1"));
        else
            scn.MoveCardsToLocation(location, scn.GetLSCard("luke"), scn.GetDSFiller(1));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DrainDSForcePileTo(force);
        scn.LSInitiateBattle(location);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        return scn;
    }

    @Test
    public void CoordinatedAttackLostCancelsOneBattleDestinyJustDrawnForThreeForce() {
        var scn = GetDestinyScenario(true, 3);
        scn.DSPlayLostInterrupt(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSTotalDestiny());
        assertEquals(0, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void CoordinatedAttackLostIsOptional() {
        var scn = GetDestinyScenario(true, 3);
        assertTrue(scn.DSPlayLostInterruptAvailable(scn.GetDSCard("card")));
        scn.DSDecline();
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSTotalDestiny());
        assertInZone(Zone.HAND, scn.GetDSCard("card"));
    }

    @Test
    public void CoordinatedAttackLostRequiresThreeForceAndASystemOrSector() {
        var poor = GetDestinyScenario(true, 2);
        poor.DSExpectDecision("DESTINY_DRAWN");
        assertFalse(poor.DSCardPlayAvailable(poor.GetDSCard("card")));
        var atSite = GetDestinyScenario(false, 3);
        atSite.DSExpectDecision("DESTINY_DRAWN");
        assertFalse(atSite.DSCardPlayAvailable(atSite.GetDSCard("card")));
    }
}
