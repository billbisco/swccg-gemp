package com.gempukku.swccgo.cards.set218.dark;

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

public class Card_218_032_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wedge", "15_16"); // Wedge
                    put("solo", "15_14"); // Solo
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("sense", "1_109"); // Sense
                }},
                new HashMap<>() {{
                    put("good", "218_32"); // He's No Good To Me Dead
                    put("fett", "15_157"); // Boba Fett
                    put("hunter", "5_91"); // Boba Fett, a warrior
                    put("rifle", "1_312"); // Blaster Rifle
                    put("rifle2", "1_312"); // Blaster Rifle
                    put("vader", "15_165"); // Lord Vader, Lord Of The Sith
                    put("ig88", "4_101"); // IG-88
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HesNoGoodToMeDeadStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("good").getBlueprint();
        assertEquals("He's No Good To Me Dead", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** This character fires a Blaster Rifle at Wedge with a destiny of 2, against a defense value of 3. */
    private void FireAtWedge(VirtualTableScenario scn, String shooter, boolean played) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("good"));
        scn.MoveCardsToLocation(site, scn.GetDSCard(shooter), scn.GetDSCard("vader"), scn.GetLSCard("wedge"), scn.GetLSCard("ben"));
        if (!shooter.equals("hunter"))
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("hunter"));
        scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard("rifle"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        if (played) {
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSPlayCard(scn.GetDSCard("good"));
            scn.PassAllResponses();
            assertInZone(Zone.USED_PILE, scn.GetDSCard("good"));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(scn.GetDSCard("rifle"));
        scn.DSChooseCard(scn.GetLSCard("wedge"));
        scn.PassAllResponses();
    }

    @Test
    public void HesNoGoodToMeDeadAddsToFettsWeaponDestinyAndResetsForfeitOfHitTarget() {
        var with = GetScenario();
        FireAtWedge(with, "hunter", true);
        assertTrue(with.GetLSCard("wedge").isHit());
        assertEquals(0, with.GetForfeit(with.GetLSCard("wedge")));

        var without = GetScenario();
        FireAtWedge(without, "hunter", false);
        assertFalse(without.GetLSCard("wedge").isHit());
    }

    @Test
    public void HesNoGoodToMeDeadDoesNotHelpOtherCharacters() {
        var scn = GetScenario();
        FireAtWedge(scn, "ig88", true);
        assertFalse(scn.GetLSCard("wedge").isHit());
    }

    /** Light Side battles Boba Fett, who escorts Solo unless told otherwise; may Dark Side cancel the battle? */
    private boolean MayCancelBattle(VirtualTableScenario scn, boolean captive) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("good"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("fett"), scn.GetLSCard("solo"), scn.GetLSCard("ben"), scn.GetLSCard("wedge"));
        if (captive)
            scn.CaptureCardWith(scn.GetDSCard("fett"), scn.GetLSCard("solo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 3 && !scn.DSAnyDecisionsAvailable(); ++i)
            scn.LSPass();
        return scn.DSCardPlayAvailable(scn.GetDSCard("good"), "Cancel battle");
    }

    @Test
    public void HesNoGoodToMeDeadCancelsBattleWhereFettEscortsCaptiveAndLetsOpponentMoveForFree() {
        var scn = GetScenario();
        var good = scn.GetDSCard("good");
        assertTrue(MayCancelBattle(scn, true));
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.DSPlayCard(good, "Cancel battle");
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertInZone(Zone.USED_PILE, good);
        assertEquals(0, MoveCost(scn, scn.GetLSCard("wedge")), scn.epsilon);
        assertEquals(1, MoveCost(scn, scn.GetDSCard("fett")), scn.epsilon);
    }

    /** Cost of moving the character between the starting locations by landspeed. */
    private float MoveCost(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(scn.gameState(), card, scn.GetDSStartingLocation(), scn.GetLSStartingLocation(), false, 0);
    }

    @Test
    public void HesNoGoodToMeDeadDoesNotCancelBattleWithoutCaptive() {
        assertFalse(MayCancelBattle(GetScenario(), false));
    }

    @Test
    public void HesNoGoodToMeDeadCancelsBattleOnlyOncePerGame() {
        var scn = GetScenario();
        var good = scn.GetDSCard("good");
        var site = scn.GetDSStartingLocation();
        assertTrue(MayCancelBattle(scn, true));
        scn.DSPlayCard(good, "Cancel battle");
        scn.PassAllResponses();
        scn.MoveCardsToDSHand(good);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 3 && !scn.DSAnyDecisionsAvailable(); ++i)
            scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(good, "Cancel battle"));
    }
}
