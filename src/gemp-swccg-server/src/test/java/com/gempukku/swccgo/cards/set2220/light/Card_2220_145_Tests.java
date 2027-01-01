package com.gempukku.swccgo.cards.set2220.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1220_145 (Anything Goes only). */
public class Card_2220_145_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("impressive", "2220_145");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                }},
                10, 10,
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
    public void ImpressiveMostImpressiveStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("impressive").getBlueprint();

        assertEquals("Impressive, Most Impressive", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_2);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario GetCancelScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("impressive", "2220_145");
                    put("impressive2", "2220_145");
                    put("luke", "9_24");
                    put("obiwan", "1_21");
                    put("biggs", "1_3");
                    put("fury", "5_29");
                }},
                new HashMap<>() {{
                    put("barrier", "1_249");
                    put("stunning", "2_140");
                    put("beaten", "5_163");
                    put("sense", "1_267");
                    put("vader", "1_168");
                    put("lightsaber", "1_324");
                    put("rifle", "1_312");
                    put("trooper", "1_194");
                    put("corridor", "1_284");
                    put("easy", "5_112");
                    put("chamber", "5_166");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private VirtualTableScenario playImperialBarrierOnObiWan() {
        var scn = GetCancelScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("biggs"));
        scn.MoveCardsToLSHand(scn.GetLSCard("impressive"), scn.GetLSCard("obiwan"));
        scn.MoveCardsToDSHand(scn.GetDSCard("barrier"), scn.GetDSCard("sense"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.LSDeployCard(scn.GetLSCard("obiwan"));
        scn.LSChooseCard(site);
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("barrier"));
        scn.PassForceUseResponses();
        scn.LSExpectDecision("Playing");
        return scn;
    }

    @Test
    public void ImpressiveMostImpressiveCancelsImperialBarrierTargetingYourJediAndIsImmuneToSense() {
        var scn = playImperialBarrierOnObiWan();
        var impressive = scn.GetLSCard("impressive");

        assertTrue(scn.LSCardPlayAvailable(impressive));
        scn.LSPlayCard(impressive);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("sense")));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, impressive);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("barrier"));
        assertFalse(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), scn.GetLSCard("obiwan")));
    }

    @Test
    public void ImpressiveMostImpressiveDoesNotCancelImperialBarrierTargetingANonJedi() {
        var scn = GetCancelScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("impressive"), scn.GetLSCard("biggs"));
        scn.MoveCardsToDSHand(scn.GetDSCard("barrier"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.LSDeployCard(scn.GetLSCard("biggs"));
        scn.LSChooseCard(site);
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("barrier"));
        scn.PassForceUseResponses();
        scn.LSExpectDecision("Playing");

        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("impressive")));
    }

    private VirtualTableScenario playStunningLeaderAgainst(String character) {
        var scn = GetCancelScenario();
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, scn.GetDSCard("vader"), scn.GetLSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("impressive"));
        scn.MoveCardsToDSHand(scn.GetDSCard("stunning"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSUseCardAction(corridor, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("stunning"));
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void ImpressiveMostImpressiveCancelsStunningLeaderWhereYourJediIsParticipating() {
        var scn = playStunningLeaderAgainst("luke");
        var impressive = scn.GetLSCard("impressive");

        assertTrue(scn.LSCardPlayAvailable(impressive));
        scn.LSPlayCard(impressive);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("stunning"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
    }

    @Test
    public void ImpressiveMostImpressiveDoesNotCancelStunningLeaderWithoutYourJedi() {
        var scn = playStunningLeaderAgainst("biggs");

        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("impressive")));
    }

    @Test
    public void ImpressiveMostImpressiveCancelsYouAreBeatenTargetingAnyCharacter() {
        var scn = GetCancelScenario();
        var site = scn.GetDSStartingLocation();
        var impressive = scn.GetLSCard("impressive");
        var biggs = scn.GetLSCard("biggs");

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), biggs);
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("lightsaber"));
        scn.MoveCardsToLSHand(impressive);
        scn.MoveCardsToDSHand(scn.GetDSCard("beaten"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.DSPlayCard(scn.GetDSCard("beaten"), "Prevent character from moving or battling");
        scn.DSChooseCard(biggs);
        scn.PassForceUseResponses();

        assertTrue(scn.LSCardPlayAvailable(impressive));
        scn.LSPlayCard(impressive);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("beaten"));
        assertFalse(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), biggs));
    }

    @Test
    public void ImpressiveMostImpressiveDoesNotCancelYouAreBeatenThatIsCancelingUncontrollableFury() {
        var scn = GetCancelScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetLSCard("fury"));
        scn.MoveCardsToLSHand(scn.GetLSCard("impressive"));
        scn.MoveCardsToDSHand(scn.GetDSCard("beaten"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.DSPlayCard(scn.GetDSCard("beaten"), "Cancel Uncontrollable Fury");
        scn.DSChooseCard(scn.GetLSCard("fury"));
        scn.LSExpectDecision("Playing");

        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("impressive")));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("fury"));
    }

    @Test
    public void ImpressiveMostImpressiveTakesFirstWeaponsSegmentActionOncePerGameWhenOpponentInitiates() {
        var scn = GetCancelScenario();
        var site = scn.GetDSStartingLocation();
        var impressive = scn.GetLSCard("impressive");
        var impressive2 = scn.GetLSCard("impressive2");

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("biggs"));
        scn.MoveCardsToLSHand(impressive, impressive2);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.LSCardPlayAvailable(impressive, "Take first weapons segment action"));
        scn.LSPlayCard(impressive, "Take first weapons segment action");
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());

        scn.SkipToDamageSegment(false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("BATTLE_INITIATED");
        assertFalse(scn.LSCardPlayAvailable(impressive2));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void ImpressiveMostImpressiveDoesNotTakeFirstWeaponsSegmentActionWhenYouInitiate() {
        var scn = GetCancelScenario();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("impressive"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(4);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSExpectDecision("BATTLE_INITIATED");

        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("impressive")));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("version", "2220_145");
                    put("current", "1220_145");
                }},
                new HashMap<>() {{
                }},
                10, 10,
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
    public void ImpressiveMostImpressiveVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetLSCard("version").getBlueprint();
        var current = scn.GetLSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Cancel All Too Easy, Imperial Barrier (targeting your Jedi), Stunning Leader (where your Jedi participating), or You Are Beaten (except when canceling Uncontrollable Fury). [Immune to Sense] OR Once per game, if opponent just initiated a battle, you may take the first weapons segment action.",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1220_145", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }

    @Test
    public void ImpressiveMostImpressiveCancelsAllTooEasyAsItIsPlayed() {
        var scn = GetCancelScenario();
        var easy = scn.GetDSCard("easy");
        var impressive = scn.GetLSCard("impressive");
        var biggs = scn.GetLSCard("biggs");
        var vader = scn.GetDSCard("vader");
        var chamber = scn.GetDSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, vader, biggs);
        scn.AttachCardsTo(vader, scn.GetDSCard("lightsaber"));
        scn.MoveCardsToDSHand(easy);
        scn.MoveCardsToLSHand(impressive);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(chamber);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("lightsaber"), "Fire");
        scn.DSChooseCard(biggs);
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();
        scn.LSPass();
        scn.DSPlayCard(easy);
        scn.DSChooseCard(biggs);
        scn.LSPlayCard(impressive);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, easy);
        assertInZone(Zone.LOST_PILE, impressive);
        assertFalse(biggs.isCaptive());
    }
}
