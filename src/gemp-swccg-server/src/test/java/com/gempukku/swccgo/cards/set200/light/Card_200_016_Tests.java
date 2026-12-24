package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_016_Tests {
    /** Carbon Chamber Testing with its cards; Light Side answers "Deploy The Mythrol?" as given, or is not asked if null. */
    private static StartingSetup CarbonChamberTesting(Boolean deployMythrol) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return StartingSetup.CarbonChamberObjective.Cards();
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                StartingSetup.CarbonChamberObjective.Setup(scn);
                if (deployMythrol == null)
                    return;
                scn.LSExpectDecision("Deploy The Mythrol?");
                if (deployMythrol)
                    scn.LSChooseYes();
                else
                    scn.LSChooseNo();
                scn.PassAllResponses();
            }
        };
    }

    private static final StartingSetup MYTHROL_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("mythrol", "200_16"); // The Mythrol
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario(StartingSetup darkSideStart) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("startingEffect", "200_35"); // Anger, Fear, Aggression, a Starting Effect
                    put("wedge", "15_16"); // Wedge
                    put("solo", "15_14"); // Solo
                    put("din", "214_18"); // Din Djarin
                }},
                new HashMap<>() {{
                    put("fett", "15_157"); // Boba Fett, a bounty hunter
                    put("guard", "15_161"); // Emperor's Royal Guard
                    put("droid", "1_163"); // 5D6-RA-7 (Fivedesix), ability 0
                    put("leader", "2_140"); // Stunning Leader
                    put("despair", "201_28"); // Despair, [Set 1]
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, darkSideStart,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                MYTHROL_OUTSIDE_DECK, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    private VirtualTableScenario GetDeployedScenario() {
        var scn = GetScenario(CarbonChamberTesting(true));
        scn.StartGame();
        return scn;
    }

    /** Light Side controls Security Tower and releases The Mythrol in its control phase, up to the choice of its fate. */
    private void Release(VirtualTableScenario scn) {
        var tower = scn.GetDSCard("tower");
        scn.MoveCardsToLocation(tower, scn.GetLSCard("wedge"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(tower, "Release a captive");
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("mythrol")))
            scn.LSChooseCard(scn.GetLSCard("mythrol"));
        scn.PassAllResponses();
        if (scn.LSReleaseDecisionAvailable())
            scn.LSChooseRally();
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose the fate of");
    }

    private void ReleaseAndFlip(VirtualTableScenario scn) {
        Release(scn);
        scn.LSChoose("Flip");
        scn.PassAllResponses();
    }

    @Test
    public void TheMythrolStatsAndKeywordsAreCorrect() {
        //test1: front
        //test2: back
        var scn = GetScenario(CarbonChamberTesting(true));
        var card = scn.GetLSCard("mythrol").getBlueprint();
        assertEquals("The Mythrol", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(0, card.getAbility(), scn.epsilon);
        assertEquals(0, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        assertEquals(Species.MYTHROL, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>()); //test1

        var back = scn.GetLSCard("mythrol").getOtherSideBlueprint();
        assertEquals("The Mythrol", back.getTitle());
        assertEquals(Uniqueness.UNIQUE, back.getUniqueness());
        assertEquals(7, back.getDestiny(), scn.epsilon);
        assertEquals(2, back.getPower(), scn.epsilon);
        assertEquals(1, back.getAbility(), scn.epsilon);
        assertEquals(0, back.getDeployCost(), scn.epsilon);
        assertEquals(2, back.getForfeit(), scn.epsilon);
        assertEquals(Species.MYTHROL, back.getSpecies());
        scn.BlueprintIconCheck(back, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(back, new ArrayList<>() {{
            add(Keyword.ACCOUNTANT);
        }}); //test2
    }

    @Test
    public void TheMythrolReplacesJabbasPrizeFrozenAndImprisonedInSecurityTower() {
        var scn = GetDeployedScenario();
        var mythrol = scn.GetLSCard("mythrol");
        assertEquals(scn.GetDSCard("tower"), mythrol.getAttachedTo());
        assertTrue(mythrol.isImprisoned());
        assertTrue(mythrol.isFrozen());
        assertTrue(mythrol.isCaptive());
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("prize"));
    }

    @Test
    public void TheMythrolGoesUnderYourStartingEffectWhenNotRevealed() {
        var scn = GetScenario(CarbonChamberTesting(false));
        scn.StartGame();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("startingEffect"), scn.GetLSCard("mythrol")));
        assertEquals(scn.GetDSCard("tower"), scn.GetDSCard("prize").getAttachedTo());
    }

    @Test
    public void TheMythrolGoesUnderYourStartingEffectWithoutJabbasPrize() {
        var scn = GetScenario(StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("startingEffect"), scn.GetLSCard("mythrol")));
    }

    @Test
    public void TheMythrolMayBeFlippedWhenJustReleased() {
        var scn = GetDeployedScenario();
        var mythrol = scn.GetLSCard("mythrol");
        ReleaseAndFlip(scn);
        assertTrue(mythrol.isFlipped());
        assertFalse(mythrol.isCaptive());
        assertAtLocation(scn.GetDSCard("tower"), mythrol);
        assertEquals(2, scn.GetPower(mythrol));
    }

    @Test
    public void TheMythrolMayBePlacedOutOfPlayWhenJustReleased() {
        var scn = GetDeployedScenario();
        Release(scn);
        scn.LSChoose("Place out of play");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("mythrol"));
    }

    /** Dark Side initiates a battle at the given site and plays Stunning Leader. */
    private void PlayStunningLeaderAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToDSHand(scn.GetDSCard("leader"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("fett"), scn.GetDSCard("guard"), scn.GetLSCard("solo"), scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        if (scn.LSDecisionAvailable("BATTLE_INITIATED"))
            scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("leader"));
        scn.PassAllResponses();
    }

    @Test
    public void TheMythrolCancelsStunningLeaderHere() {
        var scn = GetDeployedScenario();
        PlayStunningLeaderAt(scn, scn.GetDSCard("tower"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("leader"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("solo"), scn.GetDSCard("fett")));
    }

    @Test
    public void TheMythrolDoesNotCancelStunningLeaderElsewhere() {
        var scn = GetDeployedScenario();
        PlayStunningLeaderAt(scn, scn.GetDSCard("chamber"));
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("solo")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSFiller(1)));
    }

    @Test
    public void TheMythrolIsPlacedOutOfPlayWhenItWouldLeaveTheTable() {
        var scn = GetDeployedScenario();
        var mythrol = scn.GetLSCard("mythrol");
        ReleaseAndFlip(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("tower"), scn.GetDSCard("fett"), scn.GetDSCard("guard"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("tower"));
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        for (int i = 0; i < 6 && !scn.AwaitingLSBattleDamagePayment(); ++i)
            scn.PassResponses("optional");
        scn.LSChooseCard(mythrol);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, mythrol);
    }

    private boolean LSMayPlaceMythrolOutOfPlay(VirtualTableScenario scn) {
        return scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("mythrol"), "Place The Mythrol out of play");
    }

    /** Dark Side deploys this character to Security Tower; may Light Side respond with The Mythrol? */
    private boolean MayRespondToDeployed(VirtualTableScenario scn, String name, PhysicalCardImpl site) {
        var card = scn.GetDSCard(name);
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.EnsureLSForcePile(1);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        scn.DSChooseCard(site);
        for (int i = 0; i < 8 && !scn.AwaitingDSDeployPhaseActions() && !scn.AwaitingLSDeployPhaseActions(); ++i) {
            if (LSMayPlaceMythrolOutOfPlay(scn))
                return true;
            if (scn.LSAnyDecisionsAvailable())
                scn.LSPass();
            else
                scn.DSPass();
        }
        assertAtLocation(site, card);
        return false;
    }

    @Test
    public void TheMythrolMayBePlacedOutOfPlayForOneForceWhenOpponentDeploysCardWithAbilityHere() {
        var scn = GetDeployedScenario();
        ReleaseAndFlip(scn);
        assertTrue(MayRespondToDeployed(scn, "guard", scn.GetDSCard("tower")));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("mythrol"), "Place The Mythrol out of play");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("mythrol"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertFalse(scn.LSDecisionAvailable("Activate 2 Force?"));
    }

    @Test
    public void TheMythrolIgnoresCardDeployedWithoutAbility() {
        var scn = GetDeployedScenario();
        ReleaseAndFlip(scn);
        assertFalse(MayRespondToDeployed(scn, "droid", scn.GetDSCard("tower")));
    }

    @Test
    public void TheMythrolIgnoresCardDeployedElsewhere() {
        var scn = GetDeployedScenario();
        ReleaseAndFlip(scn);
        assertFalse(MayRespondToDeployed(scn, "guard", scn.GetDSCard("chamber")));
    }

    @Test
    public void TheMythrolMayActivateTwoForceWhenBountyHunterIsDeployedHere() {
        var scn = GetDeployedScenario();
        ReleaseAndFlip(scn);
        assertTrue(MayRespondToDeployed(scn, "fett", scn.GetDSCard("tower")));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("mythrol"), "Place The Mythrol out of play");
        scn.PassAllResponsesUntil("Activate 2 Force?");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("mythrol"));
        assertEquals(force - 1 + 2, scn.GetLSForcePileCount());
    }

    @Test
    public void TheMythrolMayActivateTwoForceWhenDinDjarinIsDeployedHereOrDecline() {
        var scn = GetDeployedScenario();
        var din = scn.GetLSCard("din");
        ReleaseAndFlip(scn);
        scn.MoveCardsToLSHand(din);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(din);
        scn.LSChooseCard(scn.GetDSCard("tower"));
        for (int i = 0; i < 8 && !LSMayPlaceMythrolOutOfPlay(scn); ++i) {
            if (scn.LSAnyDecisionsAvailable())
                scn.LSPass();
            else
                scn.DSPass();
        }
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("mythrol"), "Place The Mythrol out of play");
        scn.PassAllResponsesUntil("Activate 2 Force?");
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("mythrol"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void TheMythrolCountsAsFrozenCaptiveForDespair() {
        var scn = GetDeployedScenario();
        var walkway = scn.GetLSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("despair"));
        scn.MoveCardsToLocation(walkway, scn.GetDSCard("fett"));
        scn.CaptureCardWith(scn.GetDSCard("fett"), scn.GetLSCard("mythrol"));
        scn.FreezeCard(scn.GetLSCard("mythrol"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(walkway);
        scn.PassForceDrainStartResponses();
        assertEquals(scn.GetLSIconsOnLocation(walkway) + 1, scn.GetForceDrainTotal());
    }
}
