package com.gempukku.swccgo.cards.set1114.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1114_031_Tests {
    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{ put("luke", "1_19"); put("rifle", "1_153"); put("red1", "1_144"); put("torpedoes", "1_158");
                    put("chewie", "2_3"); put("strangle", "5_75"); }},
                new HashMap<>() {{ put("tactics", "1114_31"); put("sil", "14_88"); put("jango", "1250_8");
                    put("trooper", "1_194"); put("avenger", "1263_19"); put("system", "1_282"); }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TradeFederationTacticsStatsIconsAndLoreAreCorrect() {
        var scn = scenario();
        var card = scn.GetDSCard("tactics").getBlueprint();
        assertEquals("Trade Federation Tactics", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals("Organizations as wealthy as the Trade Federation can afford large amounts of military hardware, all purchased under the guise of protecting their commercial interests.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario lukeFiresAtSil(String otherDarkCharacter) {
        var scn = scenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("sil"), scn.GetDSCard(otherDarkCharacter));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tactics"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("sil"));
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void TradeFederationTacticsLostRetargetsEpisodeICharacterAndGoesToLostPile() {
        var scn = lukeFiresAtSil("jango");
        var tactics = scn.GetDSCard("tactics");
        assertTrue(scn.DSCardPlayAvailable(tactics));
        scn.DSPlayCard(tactics);
        scn.DSChooseCard(scn.GetDSCard("sil"));
        scn.DSChooseCard(scn.GetDSCard("jango"));
        scn.PassAllResponses();
        scn.PassWeaponFireWithDestinyDraw();
        assertTrue(scn.GetDSCard("jango").isHit());
        assertFalse(scn.GetDSCard("sil").isHit());
        assertInZone(Zone.LOST_PILE, tactics);
    }

    @Test
    public void TradeFederationTacticsMayNotRetargetToNonEpisodeICharacter() {
        var scn = lukeFiresAtSil("trooper");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("tactics")));
    }

    private VirtualTableScenario tacticsPlayedThenStarshipAboutToBeHit() {
        var scn = scenario();
        var system = scn.GetDSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        var avenger = scn.GetDSCard("avenger");
        var red1 = scn.GetLSCard("red1");
        var jango = scn.GetDSCard("jango");
        var tactics = scn.GetDSCard("tactics");
        scn.MoveCardsToLocation(system, avenger, red1);
        scn.BoardAsPilot(avenger, jango);
        scn.BoardAsPilot(red1, scn.GetLSCard("luke"));
        scn.AttachCardsTo(red1, scn.GetLSCard("torpedoes"));
        scn.MoveCardsToDSHand(tactics);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertTrue(scn.DSCardPlayAvailable(tactics, "USED"));
        scn.DSPlayCard(tactics, "USED");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, tactics);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("torpedoes"), "Fire");
        scn.LSChooseCard(avenger);
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        passUntilDSMayUse(scn, tactics, "affect a character aboard");
        return scn;
    }

    @Test
    public void TradeFederationTacticsUsedLetsStarshipHitAffectCharacterAboardForRestOfTurn() {
        var scn = tacticsPlayedThenStarshipAboutToBeHit();
        var avenger = scn.GetDSCard("avenger");
        var jango = scn.GetDSCard("jango");
        var tactics = scn.GetDSCard("tactics");
        scn.DSUseCardAction(tactics, "affect a character aboard");
        scn.PassAllResponses();
        assertFalse(avenger.isHit());
        assertTrue(jango.isHit());
    }

    @Test
    public void TradeFederationTacticsUsedStarshipHitMayBeLeftOnTheStarship() {
        var scn = tacticsPlayedThenStarshipAboutToBeHit();
        var avenger = scn.GetDSCard("avenger");
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(avenger.isHit());
        assertFalse(scn.GetDSCard("jango").isHit());
    }

    @Test
    public void TradeFederationTacticsUsedMayNotBePlayedWithNoCharacterAboardYourStarship() {
        var scn = scenario();
        var system = scn.GetDSCard("system");
        var tactics = scn.GetDSCard("tactics");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("avenger"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jango"));
        scn.MoveCardsToDSHand(tactics);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(tactics));
    }

    /** Chewbacca strangles Sil Unch (Light Side draws 6, Dark Side draws 1), who is about to be lost. */
    private VirtualTableScenario wookieeStranglesSil(String otherDarkCharacter) {
        var scn = scenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetDSCard("sil"), scn.GetDSCard(otherDarkCharacter));
        scn.MoveCardsToDSHand(scn.GetDSCard("tactics"));
        scn.MoveCardsToLSHand(scn.GetLSCard("strangle"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.PrepareLSDestiny(6);
        scn.PrepareDSDestiny(1);
        scn.LSPlayCard(scn.GetLSCard("strangle"));
        scn.LSChooseCard(scn.GetDSCard("sil"));
        scn.LSChooseCard(scn.GetLSCard("chewie"));
        return scn;
    }

    @Test
    public void TradeFederationTacticsLostMakesLossByOpponentsInterruptAffectOtherEpisodeICharacter() {
        var scn = wookieeStranglesSil("jango");
        var tactics = scn.GetDSCard("tactics");
        passUntilDSMayUse(scn, tactics, "Re-target loss");
        scn.DSPlayCard(tactics, "Re-target loss");
        scn.DSChooseCard(scn.GetDSCard("jango"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("sil"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("jango"), tactics);
    }

    @Test
    public void TradeFederationTacticsLostMayBeDeclined() {
        var scn = wookieeStranglesSil("jango");
        passUntilDSMayUse(scn, scn.GetDSCard("tactics"), "Re-target loss");
        scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("sil"));
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("jango"));
        assertInHand(scn.GetDSCard("tactics"));
    }

    @Test
    public void TradeFederationTacticsLostIsNotOfferedForLossWithOnlyNonEpisodeICharacterPresent() {
        var scn = wookieeStranglesSil("trooper");
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            assertFalse(dsMayUse(scn, scn.GetDSCard("tactics"), "Re-target"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("sil"));
    }

    @Test
    public void TradeFederationTacticsLostAlsoAffectsLossCausedByYourOwnCard() {
        var scn = scenario();
        var sil = scn.GetDSCard("sil");
        var jango = scn.GetDSCard("jango");
        var tactics = scn.GetDSCard("tactics");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), sil, jango);
        scn.MoveCardsToDSHand(tactics);
        scn.SkipToDSTurn(Phase.DEPLOY);
        var action = new TopLevelGameTextAction(jango, scn.DS, jango.getCardId());
        action.appendEffect(new LoseCardFromTableEffect(action, sil));
        scn.carryOutEffectInPhaseActionByPlayer(scn.DS, action);
        passUntilDSMayUse(scn, tactics, "Re-target loss");
        scn.DSPlayCard(tactics, "Re-target loss");
        scn.DSChooseCard(jango);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), sil);
        assertInZone(Zone.LOST_PILE, jango);
    }

    private boolean dsMayUse(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        return scn.DSDecisionAvailable("optional response") && scn.DSCardActionAvailable(card, text);
    }

    private void passUntilDSMayUse(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 30 && !dsMayUse(scn, card, text); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(dsMayUse(scn, card, text));
    }
}
