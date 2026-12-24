package com.gempukku.swccgo.cards.set1220.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_145_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("impressive", "1220_145");
                    put("obi", "1_21");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("fury", "5_29");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("easy", "5_112");
                    put("barrier", "1_249");
                    put("stunning", "2_140");
                    put("beaten", "5_163");
                    put("sense", "1_267");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("chamber", "5_166");
                    put("trooper", "1_194");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @org.junit.Test
    public void ImpressiveMostImpressiveHasTheLatestText() {
        var scn = new com.gempukku.swccgo.framework.VirtualTableScenario(
                new java.util.HashMap<String, String>() {{ put("latest", "1220_145"); }},
                new java.util.HashMap<String, String>() {{  }},
                10, 10,
                com.gempukku.swccgo.framework.StartingSetup.DefaultLSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.DefaultDSGroundLocation,
                com.gempukku.swccgo.framework.StartingSetup.NoLSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoDSStartingInterrupts,
                com.gempukku.swccgo.framework.StartingSetup.NoLSShields,
                com.gempukku.swccgo.framework.StartingSetup.NoDSShields,
                com.gempukku.swccgo.framework.VirtualTableScenario.Open);
        var card = scn.GetLSCard("latest").getBlueprint();
        org.junit.Assert.assertEquals("Cancel All Too Easy, Imperial Barrier (targeting your Jedi), Stunning Leader (where your Jedi participating), or You Are Beaten (except when canceling Uncontrollable Fury). [Immune to Sense] OR Once per game, if opponent just initiated a battle, you may take the first weapons segment action.",
                card.getGameText());
        org.junit.Assert.assertNull(card.getLegacyVersion());
        // batch R8: the current text is the Master List wording again
        org.junit.Assert.assertTrue(card.getGameText().contains("[Immune to Sense]"));
    }

    @Test
    public void ImpressiveMostImpressiveStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("impressive").getBlueprint();

        assertEquals("Impressive, Most Impressive", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void hitCharacterAtCarboniteChamber(VirtualTableScenario scn) {
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var chamber = scn.GetDSCard("chamber");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, vader, leia);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(scn.GetDSCard("easy"));
        scn.MoveCardsToLSHand(scn.GetLSCard("impressive"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(chamber);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(saber, "Fire");
        scn.DSChooseCard(leia);
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
    }


    @Test
    public void ImpressiveMostImpressiveCancelsAllTooEasyAsItIsPlayed() {
        var scn = GetScenario();
        var easy = scn.GetDSCard("easy");
        var impressive = scn.GetLSCard("impressive");
        var leia = scn.GetLSCard("leia");
        hitCharacterAtCarboniteChamber(scn);
        scn.LSPass();
        scn.DSPlayCard(easy);
        scn.DSChooseCard(leia);
        scn.LSPlayCard(impressive);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, easy);
        assertInZone(Zone.LOST_PILE, impressive);
        assertFalse(leia.isCaptive());
    }

    @Test
    public void ImpressiveMostImpressiveCancelsAllTooEasyOnTable() {
        var scn = GetScenario();
        var easy = scn.GetDSCard("easy");
        var impressive = scn.GetLSCard("impressive");
        var leia = scn.GetLSCard("leia");
        hitCharacterAtCarboniteChamber(scn);
        scn.LSPass();
        scn.DSPlayCard(easy);
        scn.DSChooseCard(leia);
        scn.PassAllResponses();
        scn.DSChooseSeizeCaptive();
        scn.PassAllResponses();
        assertTrue(leia.isCaptive());
        assertTrue(scn.IsAttachedTo(leia, easy));
        scn.SkipToDamageSegment(false);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(impressive, "Cancel");
        scn.LSChooseCard(easy);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, easy);
        assertInZone(Zone.LOST_PILE, impressive);
    }

    @Test
    public void ImpressiveMostImpressiveCancelsImperialBarrierTargetingYourJedi() {
        var scn = GetScenario();
        var barrier = scn.GetDSCard("barrier");
        var sense = scn.GetDSCard("sense");
        var impressive = scn.GetLSCard("impressive");
        var obi = scn.GetLSCard("obi");

        scn.StartGame();
        scn.MoveCardsToDSHand(barrier, sense);
        scn.MoveCardsToLSHand(impressive, obi);
        scn.DSActivateForceCheat(3);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(obi);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassCardAndForceUseResponses();
        scn.DSPlayCard(barrier);
        scn.PassForceUseResponses();
        scn.LSPlayCard(impressive, "Cancel Imperial Barrier");
        scn.DSExpectDecision("Playing");
        assertFalse(scn.DSCardPlayAvailable(sense)); //immune to Sense
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, barrier); //canceled
        assertInZone(Zone.LOST_PILE, impressive);
        assertAtLocation(scn.GetLSStartingLocation(), obi);
    }

    @Test
    public void ImpressiveMostImpressiveCannotCancelImperialBarrierTargetingANonJedi() {
        var scn = GetScenario();
        var barrier = scn.GetDSCard("barrier");
        var impressive = scn.GetLSCard("impressive");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToDSHand(barrier);
        scn.MoveCardsToLSHand(impressive, han);
        scn.DSActivateForceCheat(3);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(han);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassCardAndForceUseResponses();
        scn.DSPlayCard(barrier);
        scn.PassForceUseResponses();
        assertFalse(scn.LSCardPlayAvailable(impressive));
    }

    @Test
    public void ImpressiveMostImpressiveCancelsStunningLeaderWhileYourJediParticipating() {
        var scn = GetScenario();
        var stunning = scn.GetDSCard("stunning");
        var trooper = scn.GetDSCard("trooper");
        var chamber = scn.GetDSCard("chamber");
        var impressive = scn.GetLSCard("impressive");
        var obi = scn.GetLSCard("obi");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, trooper, obi);
        scn.MoveCardsToDSHand(stunning);
        scn.MoveCardsToLSHand(impressive);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chamber);
        scn.LSPass();
        scn.DSPlayCard(stunning);
        scn.PassForceUseResponses();
        scn.LSPlayCard(impressive, "Cancel Stunning Leader");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, stunning);
        assertTrue(scn.IsParticipatingInBattle(obi));
    }

    @Test
    public void ImpressiveMostImpressiveCannotCancelStunningLeaderWithoutYourJedi() {
        var scn = GetScenario();
        var stunning = scn.GetDSCard("stunning");
        var trooper = scn.GetDSCard("trooper");
        var chamber = scn.GetDSCard("chamber");
        var impressive = scn.GetLSCard("impressive");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, trooper, leia);
        scn.MoveCardsToDSHand(stunning);
        scn.MoveCardsToLSHand(impressive);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chamber);
        scn.LSPass();
        scn.DSPlayCard(stunning);
        scn.PassForceUseResponses();
        scn.LSExpectDecision("Playing");
        assertFalse(scn.LSCardPlayAvailable(impressive));
    }

    @Test
    public void ImpressiveMostImpressiveCancelsYouAreBeaten() {
        var scn = GetScenario();
        var beaten = scn.GetDSCard("beaten");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var chamber = scn.GetDSCard("chamber");
        var impressive = scn.GetLSCard("impressive");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, vader, leia);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(beaten);
        scn.MoveCardsToLSHand(impressive);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(beaten, "Prevent character from moving or battling");
        scn.DSChooseCard(leia);
        scn.PassForceUseResponses();
        scn.LSPlayCard(impressive, "Cancel You Are Beaten");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, beaten);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(chamber));
    }

    @Test
    public void ImpressiveMostImpressiveCannotCancelYouAreBeatenCancelingUncontrollableFury() {
        var scn = GetScenario();
        var beaten = scn.GetDSCard("beaten");
        var vader = scn.GetDSCard("vader");
        var chamber = scn.GetDSCard("chamber");
        var impressive = scn.GetLSCard("impressive");
        var fury = scn.GetLSCard("fury");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, vader);
        scn.AttachCardsTo(vader, fury);
        scn.MoveCardsToDSHand(beaten);
        scn.MoveCardsToLSHand(impressive);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(beaten, "Cancel Uncontrollable Fury");
        scn.DSChooseCard(fury);
        scn.LSExpectDecision("Playing");
        assertFalse(scn.LSCardPlayAvailable(impressive));
    }

    @Test
    public void ImpressiveMostImpressiveTakesFirstWeaponsSegmentActionOnceWhenOpponentInitiates() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        var chamber = scn.GetDSCard("chamber");
        var impressive = scn.GetLSCard("impressive");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, trooper, han);
        scn.MoveCardsToLSHand(impressive);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chamber);
        scn.LSPlayCard(impressive, "Take first weapons segment action");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, impressive);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void ImpressiveMostImpressiveMayBeHeldAndOpponentTakesFirstWeaponsSegmentAction() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        var chamber = scn.GetDSCard("chamber");
        var impressive = scn.GetLSCard("impressive");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, trooper, han);
        scn.MoveCardsToLSHand(impressive);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chamber);
        scn.PassAllResponses();
        assertInHand(impressive);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void ImpressiveMostImpressiveIsNotPlayableWhenYouInitiateTheBattle() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        var chamber = scn.GetDSCard("chamber");
        var impressive = scn.GetLSCard("impressive");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, trooper, han);
        scn.MoveCardsToLSHand(impressive);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(chamber);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertInHand(impressive);
        assertFalse(scn.LSCardPlayAvailable(impressive));
    }

    @Test
    public void ImpressiveMostImpressiveTakesFirstWeaponsSegmentActionOnlyOncePerGame() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        var chamber = scn.GetDSCard("chamber");
        var impressive = scn.GetLSCard("impressive");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, trooper, rebel);
        scn.MoveCardsToLSHand(impressive);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chamber);
        scn.LSPlayCard(impressive, "Take first weapons segment action");
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSBattlePhaseActions());

        scn.MoveCardsToLSHand(impressive);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(chamber);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertInHand(impressive);
    }
}
