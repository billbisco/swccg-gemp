package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_044_Tests {
    /** The Objective is set up by the tests that need it, so it is not in the deck. */
    private static final StartingSetup ObjectiveOutsideDeck = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>(Map.of("objective", "10_29"));
        }

        @Override
        public void Setup(VirtualTableScenario scn) { }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("control", "4_48");
                    put("projection", "6_56");
                }},
                new HashMap<>() {{
                    put("recon", "1115_44");
                    put("bargain", "1115_56");
                    put("chyler", "7_170");
                    put("kitik", "1_183");
                    put("trooper", "1_194");
                    put("swilla", "2_126");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                ObjectiveOutsideDeck,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DarkReconnaissanceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("recon").getBlueprint();
        assertEquals("Dark Reconnaissance", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertFalse(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.EFFECT)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.EFFECT, Icon.TATOOINE, Icon.EPISODE_I)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.DEPLOYS_ON_LOCATION)));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DarkReconnaissanceDeploysOnlyOnOpponentsLocation() {
        var scn = GetScenario();
        var recon = scn.GetDSCard("recon");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToHand(recon);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(10);

        assertTrue(scn.DSDeployAvailable(recon));
        scn.DSDeployCard(recon);
        assertTrue(scn.DSHasCardChoiceAvailable(lsSite));
        assertFalse(scn.DSHasCardChoiceAvailable(dsSite));
        scn.DSChooseCard(lsSite);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(lsSite, recon));
    }

    /** Dark Reconnaissance on the Light Side's site (both starting sites have one Light icon); No Bargain (V) makes the two alien females Mistryl. */
    private VirtualTableScenario MistrylScenario() {
        var scn = GetScenario();
        scn.StartGame();
        var objective = scn.GetDSCard("objective");
        scn.MoveCardsToDSSideOfTable(objective);
        objective.setObjectiveDeploymentComplete(true);
        scn.AttachCardsTo(objective, scn.GetDSCard("bargain"));
        scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetDSCard("recon"));
        return scn;
    }

    private int DrainAt(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.SkipToPhase(Phase.CONTROL);
        int before = scn.GetLSLifeForceRemaining();
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return before - scn.GetLSLifeForceRemaining();
    }

    @Test
    public void DarkReconnaissanceAddsOneToForceDrainWithTwoMistryl() {
        var scn = MistrylScenario();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("chyler"), scn.GetDSCard("kitik"));
        assertEquals(1 + 1, DrainAt(scn, site));
    }

    @Test
    public void DarkReconnaissanceDoesNotAddToForceDrainWithOneMistryl() {
        var scn = MistrylScenario();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("chyler"), scn.GetDSCard("trooper"));
        assertEquals(1, DrainAt(scn, site));
    }

    @Test
    public void DarkReconnaissanceAddsOneToForceDrainWithTwoMistrylAtAnotherLocation() {
        var scn = MistrylScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("chyler"), scn.GetDSCard("kitik"));
        assertEquals(1 + 1, DrainAt(scn, site));
    }

    @Test
    public void DarkReconnaissanceStopsOpponentReducingYourForceDrainHereOnly() {
        for (boolean here : List.of(true, false)) {
            var scn = GetScenario();
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.AttachCardsTo(here ? site : scn.GetDSStartingLocation(), scn.GetDSCard("recon"));
            scn.AttachCardsTo(site, scn.GetLSCard("projection"));
            scn.GetLSCard("projection").setPlayCardOptionId(PlayCardOptionId.PLAY_CARD_OPTION_2);
            scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
            scn.SkipToPhase(Phase.CONTROL);
            assertEquals(here ? 1 : 1 - 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, scn.DS), scn.epsilon);
        }
    }

    private VirtualTableScenario DrainWithControlInHand(boolean here) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(here ? site : scn.GetDSStartingLocation(), scn.GetDSCard("recon"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("control"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        return scn;
    }

    @Test
    public void DarkReconnaissanceStopsOpponentCancelingYourForceDrainHere() {
        var scn = DrainWithControlInHand(true);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("control")));
    }

    @Test
    public void DarkReconnaissanceDoesNotStopOpponentCancelingYourForceDrainElsewhere() {
        var scn = DrainWithControlInHand(false);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("control")));
    }

    @Test
    public void DarkReconnaissanceLetsSwillaCoreyTargetWeaponAndPlaceItInOwnersUsedPile() {
        var scn = GetScenario();
        var recon = scn.GetDSCard("recon");
        var trooper = scn.GetDSCard("trooper");
        var swilla = scn.GetDSCard("swilla");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.AttachCardsTo(lsSite, recon);
        scn.MoveCardsToLocation(lsSite, trooper, luke);
        scn.AttachCardsTo(luke, blaster);
        scn.AttachCardsTo(trooper, swilla);
        swilla.setPlayCardOptionId(PlayCardOptionId.PLAY_CARD_OPTION_1);

        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(swilla, "Steal device or weapon"));
        scn.PrepareDSDestiny(0);
        int usedBefore = scn.GetLSUsedPileCount();
        scn.DSUseCardAction(swilla, "Steal device or weapon");
        scn.DSChooseCard(blaster);
        scn.PassAllResponses();

        assertTrue(scn.GetLSUsedPile().contains(blaster));
        assertEquals(usedBefore + 1, scn.GetLSUsedPileCount());
        assertFalse(scn.IsAttachedTo(trooper, blaster));
    }

    @Test
    public void DarkReconnaissanceMustBeOnTableForSwillaCoreyToTargetAWeapon() {
        var scn = GetScenario();
        var trooper = scn.GetDSCard("trooper");
        var swilla = scn.GetDSCard("swilla");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, trooper, luke);
        scn.AttachCardsTo(luke, blaster);
        scn.AttachCardsTo(trooper, swilla);
        swilla.setPlayCardOptionId(PlayCardOptionId.PLAY_CARD_OPTION_1);

        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(swilla, "Steal"));
    }
}
