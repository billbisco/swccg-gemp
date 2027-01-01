package com.gempukku.swccgo.cards.set1108.light;

import com.gempukku.swccgo.cards.DeckSearchChoices;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17");
                    put("leia2", "7_35");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("chamber", "6_81");
                    put("used", "1_109");
                    put("speak", "1108_8");
                    put("farm", "1_132");
                }},
                new HashMap<>() {{
                    put("shallnot", "6_157");
                    put("boba", "5_91");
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

    @Test
    public void IMustBeAllowedToSpeakStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("speak").getBlueprint();
        assertEquals(Title.I_Must_Be_Allowed_To_Speak, card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void IMustBeAllowedToSpeakDeploysAFarmFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        var speak = scn.GetLSCard("speak");
        var farm = scn.GetLSCard("farm");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(speak);
        scn.MoveCardsToTopOfLSReserveDeck(farm);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(speak, "Deploy a farm from Reserve Deck"));
    }

    /** Your deploy phase with the Effect on table, one known card in Used Pile and enough Force. */
    private VirtualTableScenario ready() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("speak"));
        scn.MoveCardsToLSHand(scn.GetLSCard("leia"), scn.GetLSCard("leia2"), scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(9);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("used"));
        return scn;
    }

    @Test
    public void IMustBeAllowedToSpeakTakesAUsedCardOncePerNamedCharacterDeployedToATatooineSite() {
        var scn = ready();
        var speak = scn.GetLSCard("speak");
        var used = scn.GetLSCard("used");
        var market = scn.GetDSStartingLocation();

        scn.LSDeployCard(scn.GetLSCard("leia"));
        scn.LSChooseCard(market);
        passUntilOffered(scn, speak);
        scn.LSUseCardAction(speak, "Take card into hand from Used Pile");
        scn.LSChooseCard(used);
        scn.PassAllResponses();
        assertInHand(used);

        // Leia has been used up, Luke has not
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        scn.LSDeployCard(scn.GetLSCard("leia2"));
        scn.LSChooseCard(market);
        for (int i = 0; i < 20 && !scn.AwaitingDSDeployPhaseActions(); i++) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(speak));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(market);
        passUntilOffered(scn, speak);
    }

    private static void passUntilOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(card)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.LSCardActionAvailable(card));
    }

    private static void deployAndExpectNoOffer(VirtualTableScenario scn, String key, PhysicalCardImpl site) {
        scn.LSDeployCard(scn.GetLSCard(key));
        scn.LSChooseCard(site);
        for (int i = 0; i < 20 && !scn.AwaitingDSDeployPhaseActions(); i++) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("speak")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertAtLocation(site, scn.GetLSCard(key));
    }

    @Test
    public void IMustBeAllowedToSpeakTakesNoUsedCardForHanOrForASiteOffTatooine() {
        var scn = ready();
        deployAndExpectNoOffer(scn, "han", scn.GetDSStartingLocation());
        scn.DSPass();
        deployAndExpectNoOffer(scn, "leia", scn.GetLSStartingLocation());
    }

    @Test
    public void IMustBeAllowedToSpeakDownloadsAFarmOnlyOnce() {
        var scn = GetScenario();
        var speak = scn.GetLSCard("speak");
        var farm = scn.GetLSCard("farm");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(speak);
        scn.MoveCardsToBottomOfLSReserveDeck(farm);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(speak, "Deploy a farm from Reserve Deck");
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("chamber")));
        scn.LSChooseCard(farm);
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, farm);
        scn.MoveOutOfPlay(farm);
        scn.MoveCardsToTopOfLSReserveDeck(farm);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(speak, "Deploy a farm from Reserve Deck"));
    }

    /** Leia deploys to Audience Chamber while Dark Side holds None Shall Pass; true if it can be played on her. */
    private boolean noneShallPassMayBePlayed(boolean hanFrozen) {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var shallnot = scn.GetDSCard("shallnot");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("speak"));
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("boba"), han);
        scn.CaptureCardWith(scn.GetDSCard("boba"), han);
        if (hanFrozen) {
            scn.FreezeCard(han);
        }
        scn.MoveCardsToLSHand(leia);
        scn.MoveCardsToDSHand(shallnot);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
        scn.LSDeployCard(leia);
        scn.LSChooseCard(chamber);
        boolean offered = false;
        for (int i = 0; i < 20 && !scn.AwaitingDSDeployPhaseActions(); i++) {
            offered |= scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(shallnot);
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return offered;
    }

    @Test
    public void IMustBeAllowedToSpeakRebelsAreImmuneToNoneShallPassWhileHanIsFrozen() {
        assertFalse(noneShallPassMayBePlayed(true));
    }

    @Test
    public void IMustBeAllowedToSpeakRebelsAreNotImmuneToNoneShallPassWhileHanIsOnlyCaptive() {
        assertTrue(noneShallPassMayBePlayed(false));
    }
}
