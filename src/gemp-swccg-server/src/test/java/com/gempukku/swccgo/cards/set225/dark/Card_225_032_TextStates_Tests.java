package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.modifiers.querying.Cards;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The First Order Reigns / The Resistance Is Doomed (225_32): older texts. 225_32o1 is the Players Committee errata E1 of 9 March 2026. */
public class Card_225_032_TextStates_Tests extends ModernTextStateTestBase {
    private static StartingSetup objective(String id, String site) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return cards("objective", id, "crait", "225_15", "dqar", "211_19", "fleet", "225_34", "startSite", site);
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 12 && !scn.AwaitingDSActivatePhaseActions(); ++i) {
                    if (mayChoose(scn, DS, scn.GetDSCard("startSite"))) scn.DSChooseCard(scn.GetDSCard("startSite"));
                    else scn.PassResponses();
                }
            }
        };
    }

    private static final String BRIDGE = "225_28";
    private static final String PLATEAU = "225_17";
    private static final String CAVERN = "225_16";

    /** 225_32o deploys Supremacy: Bridge; the errata any Crait (or Supremacy) battleground site. */
    private VirtualTableScenario start(String id, String site) {
        HashMap<String, String> dark = cards("kylo", "222_10", "trooper1", "204_40", "trooper2", "204_40", "phasma", "204_38", "supremacy", "225_27", "bow", "204_47", "fett", "15_157", "tie", "1_304", "shuttle", "204_55", "cantina", "1_290", "kessel", "1_288");
        if (!site.equals(CAVERN)) dark.put("cavern", CAVERN);
        if (!site.equals(PLATEAU)) dark.put("plateau", PLATEAU);
        if (!site.equals(BRIDGE)) dark.put("bridge", BRIDGE);
        var scn = new VirtualTableScenario(cards("luke", "15_18", "ben", "15_9", "solo", "15_14", "wedge", "15_16", "xwing", "1_146", "jakku", "204_26", "preparation", "2_43", "clear", "2_59"),
                dark, 20, 20, StartingSetup.DefaultLSGroundLocation, objective(id, site),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario start(String id) {
        return start(id, id.equals("225_32o") ? BRIDGE : PLATEAU);
    }

    private PhysicalCardImpl plateau(VirtualTableScenario scn) {
        var plateau = scn.GetDSCard("startSite");
        return plateau.getBlueprintId(true).equals(PLATEAU) ? plateau : scn.GetDSCard("plateau");
    }

    private void flip(VirtualTableScenario scn, Phase phase) {
        scn.MoveCardsToLocation(scn.GetDSCard("dqar"), scn.GetDSCard("shuttle"));
        scn.SkipToDSTurn(phase);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("fleet"));
        assertTrue(scn.GetDSCard("objective").isFlipped());
    }

    @Test
    public void TheFirstOrderReignsOlderTexts() {
        var library = new SwccgCardBlueprintLibrary();
        var o = library.getSwccgoCardBlueprint("225_32o");
        var oBack = library.getSwccgoCardBlueprint("225_32o_BACK");
        var e1 = library.getSwccgoCardBlueprint("225_32o1");
        var e1Back = library.getSwccgoCardBlueprint("225_32o1_BACK");
        assertEquals("Deploy Crait and D'Qar systems, Supremacy: Bridge, and Tracked Fleet. For remainder of game, you may not deploy cards with ability except [Episode VII] cards. Your [Episode VII] characters and starships are power +1. Supremacy is deploy -9 to [Episode VII] systems. Once per turn, may [download] an [Episode VII] battleground. While this side up, neither player loses more than 1 Force to Force drains at systems (unless Tracked Fleet there). Flip this card if Tracked Fleet is 'annihilated.'", o.getGameText());
        assertEquals("While this side up, once per turn, may deploy a non-unique trooper (or non-unique [First Order] vehicle) from Lost Pile. While you occupy a Crait location, your Force drains at battlegrounds where you have two First Order characters are +1. While Kylo occupies Salt Plateau, opponent may not Force drain where their character or permanent pilot is alone. While you control Salt Plateau, opponent's Force retrieval is canceled. Place out of play if Kylo was just forfeited from a battle you lost at Salt Plateau where Han, Leia, or Luke present.", oBack.getGameText());
        assertEquals("Deploy Crait and D'Qar systems, a Crait (or Supremacy) battleground site, and Tracked Fleet. For remainder of game, you may not deploy cards with ability except [Episode VII] cards. Supremacy is deploy = 7 to [Episode VII] systems. Once per turn, may [download] a card with 'Supremacy' in title or an [Episode VII] battleground. While this side up, neither player loses more than 1 Force to Force drains at systems (unless Tracked Fleet there). Flip this card if Tracked Fleet is 'annihilated.'", e1.getGameText());
        assertEquals(library.getSwccgoCardBlueprint("225_32_BACK").getGameText(), e1Back.getGameText());
        assertEquals("Printed", o.getTextState().label());
        assertEquals("Printed", oBack.getTextState().label());
        assertEquals("PC-E1", e1.getTextState().label());
        assertEquals("PC-E1", e1Back.getTextState().label());
        assertEquals("225_32", o.getTextState().currentId());
        assertEquals("225_32_BACK", e1Back.getTextState().currentId());
        assertEquals(LocalDate.of(2025, 8, 7), o.getTextState().printedOn());
        assertEquals(LocalDate.of(2026, 3, 9), e1.getTextState().printedOn());
    }

    @Test
    public void TheFirstOrderReignsOlderTextsDeployTheirStartingSite() {
        for (var scn : List.of(start("225_32o", BRIDGE), start("225_32o1", BRIDGE), start("225_32o1", CAVERN), start("225_32o1", PLATEAU))) {
            assertInZone(Zone.LOCATIONS, scn.GetDSCard("crait"), scn.GetDSCard("dqar"), scn.GetDSCard("startSite"));
            assertTrue(scn.IsAttachedTo(scn.GetDSCard("dqar"), scn.GetDSCard("fleet")));
        }
    }

    @Test
    public void TheFirstOrderReignsOlderTextsAllowBowToTheFirstOrder() {
        for (String id : List.of("225_32o", "225_32o1", "225_32")) {
            var scn = start(id);
            scn.MoveCardsToDSHand(scn.GetDSCard("bow"), scn.GetDSCard("fett"), scn.GetDSCard("phasma"));
            ready(scn, DS, Phase.DEPLOY, 8);
            assertEquals(id, !id.equals("225_32"), scn.DSDeployAvailable(scn.GetDSCard("bow")));
            assertFalse(scn.DSDeployAvailable(scn.GetDSCard("fett")));
            assertTrue(scn.DSDeployAvailable(scn.GetDSCard("phasma")));
        }
    }

    @Test
    public void TheFirstOrderReignsPrintedAddsOneToPowerOfYourEpisodeSevenCharactersAndStarshipsOnBothSides() {
        for (String id : List.of("225_32o", "225_32o1")) {
            int bonus = id.equals("225_32o") ? 1 : 0;
            var scn = start(id);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper1"));
            assertEquals(2 + bonus, scn.GetPower(scn.GetDSCard("trooper1")));
            flip(scn, Phase.CONTROL);
            assertEquals(2 + bonus, scn.GetPower(scn.GetDSCard("trooper1")));
            assertEquals(3 + bonus, scn.GetPower(scn.GetDSCard("shuttle")));
        }
    }

    @Test
    public void TheFirstOrderReignsSupremacyDeployCostAtEpisodeSevenSystem() {
        for (String id : List.of("225_32o", "225_32o1")) {
            var scn = start(id);
            var supremacy = scn.GetDSCard("supremacy");
            int printed = supremacy.getBlueprint().getDeployCost().intValue();
            scn.MoveCardsToDSHand(supremacy);
            ready(scn, DS, Phase.DEPLOY, 12);
            assertEquals(id.equals("225_32o") ? printed - 9 : 7, pays(scn, DS, supremacy, scn.GetDSCard("crait")));
        }
    }

    @Test
    public void TheFirstOrderReignsPrintedDeploysOnlyEpisodeSevenBattlegroundsNotSupremacyCards() {
        for (String id : List.of("225_32o", "225_32o1")) {
            var scn = start(id);
            ready(scn, DS, Phase.DEPLOY, 8);
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("cavern"), scn.GetDSCard("supremacy"), scn.GetDSCard("cantina"));
            scn.DSUseCardAction(scn.GetDSCard("objective"), "Deploy");
            scn.PassAllResponses();
            assertTrue(mayChoose(scn, DS, scn.GetDSCard("cavern")));
            assertEquals(id.equals("225_32o1"), mayChoose(scn, DS, scn.GetDSCard("supremacy")));
            assertFalse(mayChoose(scn, DS, scn.GetDSCard("cantina")));
        }
    }

    private int lostToLightDrainAtSystem(String id, boolean fleetThere) {
        // D'Qar (Tracked Fleet there) or Kessel, 2 Dark Side icons
        var scn = start(id);
        var system = scn.GetDSCard(fleetThere ? "dqar" : "kessel");
        if (!fleetThere) scn.MoveLocationToTable(system);
        assertTrue(scn.GetIconCount(system, Icon.DARK_FORCE) >= 2);
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(system);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void TheFirstOrderReignsOlderTextsLimitOpponentsForceDrainsAtSystemsUnlessTrackedFleetThere() {
        for (String id : List.of("225_32o", "225_32o1")) {
            assertEquals(1, lostToLightDrainAtSystem(id, false));
            assertEquals(2, lostToLightDrainAtSystem(id, true));
        }
        assertEquals(2, lostToLightDrainAtSystem("225_32", false));
    }

    @Test
    public void TheResistanceIsDoomedPrintedAddsToForceDrainsWhileYouOccupyCraitEvenWithoutKylo() {
        for (String id : List.of("225_32o", "225_32o1")) {
            var scn = start(id);
            var walkway = scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(scn.GetDSCard("crait"), scn.GetDSCard("tie"));
            scn.MoveCardsToLocation(walkway, scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"));
            flip(scn, Phase.CONTROL);
            int icons = scn.GetIconCount(walkway, Icon.LIGHT_FORCE);
            assertEquals(id.equals("225_32o") ? icons + 1 : icons, drain(scn, DS, walkway));
        }
    }

    @Test
    public void TheResistanceIsDoomedPrintedStopsForceDrainsWhileKyloOnlyOccupiesSaltPlateau() {
        for (String id : List.of("225_32o", "225_32o1")) {
            var scn = start(id);
            var plateau = plateau(scn);
            if (plateau.getZone() != Zone.LOCATIONS) scn.MoveLocationToTable(plateau);
            flip(scn, Phase.CONTROL);
            scn.MoveCardsToLocation(plateau, scn.GetDSCard("kylo"), scn.GetLSCard("solo"));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wedge"));
            scn.SkipToLSTurn(Phase.CONTROL);
            assertEquals(id.equals("225_32o1"), scn.LSForceDrainAvailable(scn.GetLSStartingLocation()));
        }
    }

    @Test
    public void TheResistanceIsDoomedPrintedCancelsRetrievalWhileYouControlSaltPlateauWithoutKylo() {
        for (String id : List.of("225_32o", "225_32o1")) {
            var scn = start(id);
            var plateau = plateau(scn);
            if (plateau.getZone() != Zone.LOCATIONS) scn.MoveLocationToTable(plateau);
            flip(scn, Phase.CONTROL);
            scn.MoveCardsToLocation(plateau, scn.GetDSCard("trooper1"));
            scn.MoveCardsToLSHand(scn.GetLSCard("preparation"), scn.GetLSCard("clear"));
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2));
            scn.SkipToLSTurn(Phase.CONTROL);
            int lost = scn.GetLSLostPileCount();
            scn.LSPlayCard(scn.GetLSCard("preparation"));
            scn.LSChooseCard(scn.GetLSCard("clear"));
            scn.PassAllResponses();
            assertEquals(id.equals("225_32o") ? 0 : 1, lost - scn.GetLSLostPileCount());
        }
    }
}
