package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Dantooine Base Operations / More Dangerous Than You Realize */
public class Card_7_135_Tests {
    /** The Objective, and the cards that it deploys at the start of the game. */
    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "7_135"); // Dantooine Base Operations
                put("dantooine", "1_122"); // Dantooine
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("saurin", "2_20"); // Saurin
                    put("alien", "1_30"); // Shistavanen Wolfman
                    put("farm", "7_120"); // Farm
                    put("forest", "7_121"); // Forest
                    put("swamp", "7_128"); // Swamp
                    put("camp", "1_131"); // Tatooine: Jawa Camp
                    put("xwings", "7_150"); // X-wing Assault Squadron
                    put("ywings", "2_74"); // Y-wing Assault Squadron
                    put("alderaan", "1_121"); // Alderaan
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289"); // Tatooine
                    put("ponda", "1_190"); // Ponda Baba
                    put("ties", "2_153"); // TIE Assault Squadron
                    put("tie", "1_304"); // TIE Fighter
                    put("tie2", "1_304"); // TIE Fighter
                    put("ignition", "2_130"); // Commence Primary Ignition
                    put("deathStar", "2_143"); // Death Star
                    put("laser", "2_161"); // Superlaser
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("bay", "1_285"); // Death Star: Docking Bay 327
                }},
                20, 20,
                OBJECTIVE, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DantooineBaseOperationsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("objective").getBlueprint();

        assertEquals("Dantooine Base Operations", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Is the card offered in the pending Light Side choice from a card pile, and may it be chosen? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    private void PlaceDantooineSites(VirtualTableScenario scn, String... names) {
        for (String name : names) {
            var site = scn.GetLSCard(name);
            scn.MoveLocationToTable(site, scn.gameState().getLocationPlacement(scn.game(), site, "Dantooine", null).getFirst());
        }
    }

    /** Three Dantooine sites, each with a Rebel trooper, at the start of Light's first control phase. */
    private VirtualTableScenario GetFlippedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        PlaceDantooineSites(scn, "farm", "forest", "swamp");
        scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSFiller(2));
        scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSFiller(3));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
        return scn;
    }

    @Test
    public void DantooineBaseOperationsDeploysDantooineSystem() {
        var scn = GetScenario();
        scn.StartGame();

        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("objective"));
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("dantooine"));
        assertFalse(scn.GetLSCard("objective").isFlipped());
    }

    @Test
    public void DantooineBaseOperationsDeploysSiteOrNonUniqueRebelFromReserveDeckOncePerDeployPhase() {
        var scn = GetScenario();
        var objective = scn.GetLSCard("objective");
        var farm = scn.GetLSCard("farm");
        scn.StartGame();
        PlaceDantooineSites(scn, "forest");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);

        assertTrue(scn.LSCardActionAvailable(objective, "Deploy card from Reserve Deck"));
        scn.LSUseCardAction(objective, "Deploy card from Reserve Deck");
        assertTrue(LSMayChoose(scn, farm));
        assertTrue(LSMayChoose(scn, scn.GetLSFiller(1))); // Rebel Trooper, non-unique
        assertFalse(LSMayChoose(scn, scn.GetLSCard("luke"))); // unique Rebel
        assertFalse(LSMayChoose(scn, scn.GetLSCard("alien"))); // non-unique, but no Rebel
        assertFalse(LSMayChoose(scn, scn.GetLSCard("camp"))); // a Tatooine site
        scn.LSChooseCard(farm);
        if (TK(55, scn.LSDecisionAvailable("side")))
            scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, farm);
        assertEquals("Dantooine", farm.getPartOfSystem());

        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, "Deploy card from Reserve Deck"));

        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(objective, "Deploy card from Reserve Deck"));

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(objective, "Deploy card from Reserve Deck"));
    }

    @Test
    public void DantooineBaseOperationsDeploysRebelOnlyToDantooine() {
        var scn = GetScenario();
        var trooper = scn.GetLSFiller(1);
        scn.StartGame();
        PlaceDantooineSites(scn, "forest", "farm");
        scn.MoveLocationToTable(scn.GetLSCard("camp"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("objective"), "Deploy card from Reserve Deck");
        scn.LSChooseCard(trooper);

        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("forest"), scn.GetLSCard("farm")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("camp"), scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("forest"));
        scn.PassAllResponses();
        assertEquals(1, scn.GetCardsAtLocation(scn.GetLSCard("forest")).size());
        // the Rebel is paid for
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    private void assertImperialsDeployPlusTwoToDantooine(VirtualTableScenario scn, boolean flipped) {
        var trooper = scn.GetDSFiller(1);
        var trooper2 = scn.GetDSFiller(2);
        var ponda = scn.GetDSCard("ponda");
        scn.MoveCardsToDSHand(trooper, trooper2, ponda);
        scn.EnsureDSForcePile(12);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(flipped, scn.GetLSCard("objective").isFlipped());

        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(trooper, scn.GetLSCard("farm"));
        assertEquals(force - 3, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(trooper2, scn.GetDSStartingLocation());
        assertEquals(force - 3 - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        // an alien: deploys for the printed 2
        scn.DSDeployCardAndPassResponses(ponda, scn.GetLSCard("farm"));
        assertEquals(force - 3 - 1 - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void DantooineBaseOperationsMakesImperialsDeployPlusTwoToDantooineLocations() {
        var scn = GetScenario();
        scn.StartGame();
        PlaceDantooineSites(scn, "farm");
        assertImperialsDeployPlusTwoToDantooine(scn, false);
    }

    @Test
    public void MoreDangerousThanYouRealizeMakesImperialsDeployPlusTwoToDantooineLocations() {
        assertImperialsDeployPlusTwoToDantooine(GetFlippedScenario(), true);
    }

    @Test
    public void DantooineBaseOperationsFlipsOnlyWithRebelsControllingThreeSitesAndNoOpponentControl() {
        //test1: Rebels control three sites
        //test2: Rebels control two sites, an alien of yours controls the third
        //test3: Rebels control two sites
        //test4: Rebels control three sites, opponent controls the Dantooine system
        //test5: Rebels control two sites and occupy the third together with an opponent's character
        for (int test = 1; test <= 5; ++test) {
            var scn = GetScenario();
            scn.StartGame();
            PlaceDantooineSites(scn, "farm", "forest", "swamp");
            scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSFiller(1));
            scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSFiller(2));
            if (test != 2 && test != 3)
                scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSFiller(3));
            if (test == 2)
                scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSCard("saurin"));
            if (test == 4)
                scn.MoveCardsToLocation(scn.GetLSCard("dantooine"), scn.GetDSCard("tie"));
            if (test == 5)
                scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetDSFiller(1));
            scn.SkipToPhase(Phase.CONTROL);

            assertEquals(test == 1, scn.GetLSCard("objective").isFlipped());
        }
    }

    private void assertOutOfPlayWhenDantooineIsBlownAway(boolean flipped) {
        var scn = GetScenario();
        var deathStar = scn.GetDSCard("deathStar");
        scn.StartGame();
        if (flipped) {
            PlaceDantooineSites(scn, "farm", "forest", "swamp");
            scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSFiller(1));
            scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSFiller(2));
            scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSFiller(3));
        }
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.AttachCardsTo(deathStar, scn.GetDSCard("laser"));
        deathStar.setSystemOrbited("Dantooine");
        scn.MoveCardsToDSHand(scn.GetDSCard("ignition"));
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(flipped, scn.GetLSCard("objective").isFlipped());
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(scn.GetDSCard("ignition"));
        scn.PassAllResponses();
        // the order in which the cards at Dantooine are lost
        while (scn.LSDecisionAvailable("Choose card to put on Lost Pile")) {
            scn.LSDecided(scn.LSGetADParamAsList("cardId").getFirst());
            scn.PassAllResponses();
        }
        if (scn.AwaitingLSForceLossPayment())
            scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();



        assertTrue(scn.GetLSCard("dantooine").isBlownAway());
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("objective"));
    }

    @Test
    public void DantooineBaseOperationsIsPlacedOutOfPlayWhenDantooineIsBlownAway() {
        assertOutOfPlayWhenDantooineIsBlownAway(false);
    }

    @Test
    public void MoreDangerousThanYouRealizeIsPlacedOutOfPlayWhenDantooineIsBlownAway() {
        assertOutOfPlayWhenDantooineIsBlownAway(true);
    }

    @Test
    public void MoreDangerousThanYouRealizeSubtractsOneFromOpponentsForceDrains() {
        var scn = GetFlippedScenario();
        scn.MoveCardsToLSHand(scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("farm"));
        scn.PassForceDrainStartResponses();
        assertEquals(2 - 1, scn.GetForceDrainTotal());
    }

    @Test
    public void MoreDangerousThanYouRealizeAddsOneToForceDrainsOnlyAtSystemsWithSquadronPresent() {
        var scn = GetFlippedScenario();
        var squadron = scn.GetLSCard("ywings");
        var dantooine = scn.GetLSCard("dantooine");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(4));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), squadron);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);

        // the site has no squadron
        scn.LSForceDrainAt(scn.GetDSCard("tatooine"));
        scn.PassForceDrainStartResponses();
        assertEquals(2 + 1, scn.GetForceDrainTotal());
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassForceDrainStartResponses();
        assertEquals(scn.GetDSIconsOnLocation(scn.GetDSStartingLocation()), scn.GetForceDrainTotal());
    }

    @Test
    public void MoreDangerousThanYouRealizeLetsSquadronsDeployToDantooineForPowerMinusThree() {
        var scn = GetFlippedScenario();
        scn.MoveLocationToTable(scn.GetLSCard("alderaan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("xwings"), scn.GetLSCard("ywings"));
        scn.EnsureLSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();

        scn.LSDeployCard(scn.GetLSCard("xwings"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("dantooine")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("alderaan"), scn.GetLSCard("farm")));
        scn.LSChooseCard(scn.GetLSCard("dantooine"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("dantooine"), scn.GetLSCard("xwings"));
        assertEquals(force - (9 - 3), scn.GetLSForcePileCount());

        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("ywings"));
        scn.LSChooseCard(scn.GetLSCard("dantooine"));
        scn.PassAllResponses();
        assertEquals(force - (9 - 3) - (6 - 3), scn.GetLSForcePileCount());
    }

    @Test
    public void DantooineBaseOperationsDoesNotLetSquadronsDeployToDantooine() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("ywings"));
        scn.EnsureLSForcePile(12);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("ywings")));
    }

    private float GetImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void MoreDangerousThanYouRealizeMakesOwnSquadronsImmuneToAttritionLessThanFour() {
        var scn = GetFlippedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("dantooine"), scn.GetLSCard("ywings"), scn.GetDSCard("ties"));

        assertEquals(4, GetImmunity(scn, scn.GetLSCard("ywings")), scn.epsilon);
        assertEquals(0, GetImmunity(scn, scn.GetDSCard("ties")), scn.epsilon);
        assertEquals(0, GetImmunity(scn, scn.GetLSFiller(1)), scn.epsilon);
    }

    private void assertSquadronDrawsBattleDestiny(boolean flipped) {
        var scn = GetScenario();
        var dantooine = scn.GetLSCard("dantooine");
        scn.StartGame();
        if (flipped)
            PlaceDantooineSites(scn, "farm", "forest", "swamp");
        if (flipped) {
            scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSFiller(1));
            scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSFiller(2));
            scn.MoveCardsToLocation(scn.GetLSCard("swamp"), scn.GetLSFiller(3));
        }
        // ability 3 is not enough to draw battle destiny
        scn.MoveCardsToLocation(dantooine, scn.GetLSCard("ywings"), scn.GetDSCard("tie"));
        scn.SkipToLSTurn(Phase.BATTLE);
        assertEquals(flipped, scn.GetLSCard("objective").isFlipped());
        scn.LSInitiateBattle(dantooine);
        scn.PrepareLSDestiny(5);
        scn.SkipToPowerSegment();
        assertEquals(flipped ? 1 : 0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void MoreDangerousThanYouRealizeLetsSquadronDrawOneBattleDestinyIfUnableToOtherwise() {
        assertSquadronDrawsBattleDestiny(true);
    }

    @Test
    public void DantooineBaseOperationsDoesNotLetSquadronDrawBattleDestiny() {
        assertSquadronDrawsBattleDestiny(false);
    }

    @Test
    public void MoreDangerousThanYouRealizeFlipsBackOnlyWhenOpponentControlsTwoDantooineLocations() {
        var scn = GetFlippedScenario();
        var objective = scn.GetLSCard("objective");
        scn.MoveCardsToLSHand(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(objective.isFlipped());

        // the system counts as well
        scn.MoveCardsToLocation(scn.GetLSCard("dantooine"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(objective.isFlipped());
    }

    private static boolean TK(int n, boolean b) { System.out.println("\nTK 7_135 " + n + " " + b); return b; }
}
