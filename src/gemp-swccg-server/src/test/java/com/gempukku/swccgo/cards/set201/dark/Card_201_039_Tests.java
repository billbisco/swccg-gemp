package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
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

public class Card_201_039_Tests {
    private static final StartingSetup DSStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("entanglements", "201_39");
                put("tatooine", "1_289");
                put("devastator", "1_301");
                put("cantina", "1_290");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSChooseCard(scn.GetDSCard("cantina"));
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                    put("rebel3", "1_28");
                    put("cruiser", "1_140");
                }},
                new HashMap<>()
                {{
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("ponda", "1_190");
                    put("tarkin", "1_179");
                    put("dreadnaught", "106_13");
                    put("battleship", "12_184");
                    put("sandwhirl", "6_148");
                    put("order", "9_96");
                    put("entrance", "6_162");
                    put("naboo", "1_282");
                    put("occupation", "7_244");
                    put("wastes", "1_293");
                    put("docks", "1_291");
                    put("bluffs", "2_150");
                    put("desert", "7_293");
                    put("farm", "1_294");
                    put("cadet", "106_16");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                DSStart,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ImperialEntanglementsStatsAndKeywordsAreCorrect() {
        /**
         * Title: Imperial Entanglements
         * Side: Dark
         * Type: Objective
         * Uniqueness: Unrestricted
         * Destiny: 0
         * Game Text: 0 side — Imperial Entanglements
         * *
         * * Deploy Tatooine (with Devastator there) and a Tatooine battleground site. For remainder of game, you may
         *              not deploy Sandwhirl, Admiral's Orders, Jabba's Palace sites, non-Imperial characters,
         *              non-Imperial starships, or systems. While this side up, opponent loses no Force to Tatooine
         *              Occupation or your Force drains at Tatooine system. Once per turn, may ▼ a Tatooine
         *              battleground site. Flip this card if you control three Tatooine sites and opponent controls
         *              fewer than three Tatooine sites.
         * *
         * * 7 side — No One To Stop Us This Time
         * *
         * * While this side up, once during your control phase, may peek at up to X cards from the top of your
         *              Reserve Deck, where X = number of Tatooine locations you occupy; take one into hand and
         *              shuffle your Reserve Deck. Once per turn, may ▼ a Tatooine battleground site. Opponent's
         *              characters require +1 Force to move from Tatooine sites using their landspeed. During your
         *              draw phase, you may retrieve one trooper. Flip this card if opponent controls more Tatooine
         *              sites than you.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("entanglements").getBlueprint();

        assertEquals("Imperial Entanglements", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_1);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ImperialEntanglementsBackStatsAndKeywordsAreCorrect() {
        /**
         * Title: No One To Stop Us This Time
         * Side: Dark
         * Type: Objective
         * Uniqueness: Unrestricted
         * Destiny: 0
         * Game Text: 0 side — Imperial Entanglements
         * *
         * * Deploy Tatooine (with Devastator there) and a Tatooine battleground site. For remainder of game, you may
         *              not deploy Sandwhirl, Admiral's Orders, Jabba's Palace sites, non-Imperial characters,
         *              non-Imperial starships, or systems. While this side up, opponent loses no Force to Tatooine
         *              Occupation or your Force drains at Tatooine system. Once per turn, may ▼ a Tatooine
         *              battleground site. Flip this card if you control three Tatooine sites and opponent controls
         *              fewer than three Tatooine sites.
         * *
         * * 7 side — No One To Stop Us This Time
         * *
         * * While this side up, once during your control phase, may peek at up to X cards from the top of your
         *              Reserve Deck, where X = number of Tatooine locations you occupy; take one into hand and
         *              shuffle your Reserve Deck. Once per turn, may ▼ a Tatooine battleground site. Opponent's
         *              characters require +1 Force to move from Tatooine sites using their landspeed. During your
         *              draw phase, you may retrieve one trooper. Flip this card if opponent controls more Tatooine
         *              sites than you.
         */
        var scn = GetScenario();

        var card = scn.GetDSCard("entanglements").getOtherSideBlueprint();

        assertEquals("No One To Stop Us This Time", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(CardCategory.OBJECTIVE, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_1);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ImperialEntanglementsDeploysItsStartingCards() {
        var scn = GetScenario();

        var tatooine = scn.GetDSCard("tatooine");
        var devastator = scn.GetDSCard("devastator");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();

        assertInZone(Zone.LOCATIONS, tatooine, cantina);
        assertAtLocation(tatooine, devastator);
    }

    @Test
    public void ImperialEntanglementsLimitsYourDeployments() {
        var scn = GetScenario();

        var trooper = scn.GetDSCard("trooper");
        var dreadnaught = scn.GetDSCard("dreadnaught");
        var ponda = scn.GetDSCard("ponda");
        var battleship = scn.GetDSCard("battleship");
        var sandwhirl = scn.GetDSCard("sandwhirl");
        var order = scn.GetDSCard("order");
        var entrance = scn.GetDSCard("entrance");
        var naboo = scn.GetDSCard("naboo");
        var desert = scn.GetDSCard("desert");

        scn.StartGame();

        scn.MoveCardsToDSHand(trooper, dreadnaught, ponda, battleship, sandwhirl, order, entrance, naboo, desert);
        scn.DSActivateForceCheat(17);
        scn.SkipToPhase(Phase.DEPLOY);
        //test1: Imperials and other locations deploy
        assertTrue(scn.DSDeployAvailable(trooper));
        assertTrue(scn.DSDeployAvailable(dreadnaught));
        assertTrue(scn.DSDeployAvailable(desert));
        //test2: the listed cards do not
        assertFalse(scn.DSDeployAvailable(ponda));
        assertFalse(scn.DSDeployAvailable(battleship));
        assertFalse(scn.DSDeployAvailable(sandwhirl));
        assertFalse(scn.DSDeployAvailable(order));
        assertFalse(scn.DSDeployAvailable(entrance));
        assertFalse(scn.DSDeployAvailable(naboo));
    }

    @Test
    public void ImperialEntanglementsCancelsForceLossFromTatooineOccupation() {
        var scn = GetScenario();

        var tatooine = scn.GetDSCard("tatooine");
        var cantina = scn.GetDSCard("cantina");
        var wastes = scn.GetDSCard("wastes");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var occupation = scn.GetDSCard("occupation");
        var entanglements = scn.GetDSCard("entanglements");

        scn.StartGame();

        scn.MoveLocationToTable(wastes);
        scn.MoveCardsToLocation(cantina, trooper);
        scn.MoveCardsToLocation(wastes, trooper2);
        scn.AttachCardsTo(tatooine, occupation);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(entanglements.isFlipped());
        scn.DSUseCardAction(occupation);
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(0, scn.GetLSLostPileCount());
    }

    @Test
    public void ImperialEntanglementsCancelsForceLossFromForceDrainsAtTatooineSystemOnly() {
        var scn = GetScenario();

        var tatooine = scn.GetDSCard("tatooine");
        var cantina = scn.GetDSCard("cantina");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();

        scn.MoveCardsToLocation(cantina, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        //test1: at the system
        scn.DSForceDrainAt(tatooine);
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(0, scn.GetLSLostPileCount());
        scn.LSPass();
        //test2: at a site
        scn.DSForceDrainAt(cantina);
        scn.PassForceDrainStartResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void ImperialEntanglementsDeploysTatooineBattlegroundSiteOncePerTurn() {
        var scn = GetScenario();

        var entanglements = scn.GetDSCard("entanglements");
        var wastes = scn.GetDSCard("wastes");
        var bluffs = scn.GetDSCard("bluffs");
        var naboo = scn.GetDSCard("naboo");
        var docks = scn.GetDSCard("docks");
        var desert = scn.GetDSCard("desert");
        var farm = scn.GetDSCard("farm");

        scn.StartGame();

        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(wastes, docks, desert, farm, bluffs, naboo);
        scn.DSUseCardAction(entanglements);
        //only the four Tatooine battleground sites
        assertEquals(4, scn.DSGetSelectableCount());
        scn.DSChooseCard(wastes);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, wastes);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(entanglements));
    }

    @Test
    public void ImperialEntanglementsFlipsWhenControllingThreeTatooineSites() {
        var scn = GetScenario();

        var entanglements = scn.GetDSCard("entanglements");
        var cantina = scn.GetDSCard("cantina");
        var wastes = scn.GetDSCard("wastes");
        var docks = scn.GetDSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");

        scn.StartGame();

        scn.MoveLocationToTable(wastes);
        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(cantina, trooper);
        scn.MoveCardsToLocation(wastes, trooper2);
        //test1: two sites and the system are not enough
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(entanglements.isFlipped());
        //test2: three sites
        scn.MoveCardsToLocation(docks, trooper3);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(entanglements.isFlipped());
    }

    @Test
    public void ImperialEntanglementsDoesNotFlipWhenOpponentControlsThreeTatooineSites() {
        var scn = GetScenario();

        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        var rebel3 = scn.GetLSCard("rebel3");
        var entanglements = scn.GetDSCard("entanglements");
        var cantina = scn.GetDSCard("cantina");
        var wastes = scn.GetDSCard("wastes");
        var docks = scn.GetDSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var desert = scn.GetDSCard("desert");
        var bluffs = scn.GetDSCard("bluffs");
        var farm = scn.GetDSCard("farm");

        scn.StartGame();

        scn.MoveLocationToTable(wastes);
        scn.MoveLocationToTable(docks);
        scn.MoveLocationToTable(desert);
        scn.MoveLocationToTable(bluffs);
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(cantina, trooper);
        scn.MoveCardsToLocation(wastes, trooper2);
        scn.MoveCardsToLocation(docks, trooper3);
        scn.MoveCardsToLocation(desert, rebel);
        scn.MoveCardsToLocation(bluffs, rebel2);
        scn.MoveCardsToLocation(farm, rebel3);
        //test1: three each
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(entanglements.isFlipped());
        //test2: opponent controls two
        scn.MoveCardsToLSHand(rebel3);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(entanglements.isFlipped());
    }

    @Test
    public void ImperialEntanglementsBackFlipsWhenOpponentControlsMoreTatooineSites() {
        var scn = GetScenario();

        var rebel = scn.GetLSCard("rebel");
        var rebel2 = scn.GetLSCard("rebel2");
        var entanglements = scn.GetDSCard("entanglements");
        var cantina = scn.GetDSCard("cantina");
        var wastes = scn.GetDSCard("wastes");
        var docks = scn.GetDSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var desert = scn.GetDSCard("desert");

        scn.StartGame();

        scn.MoveLocationToTable(wastes);
        scn.MoveLocationToTable(docks);
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(cantina, trooper);
        scn.MoveCardsToLocation(wastes, trooper2);
        scn.MoveCardsToLocation(docks, trooper3);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(entanglements.isFlipped());
        //test1: one each
        scn.MoveCardsToDSHand(trooper2, trooper3);
        scn.MoveCardsToLocation(desert, rebel);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(entanglements.isFlipped());
        //test2: opponent controls two to one
        scn.MoveCardsToLocation(wastes, rebel2);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(entanglements.isFlipped());
    }

    @Test
    public void ImperialEntanglementsBackPeeksAtUpToOneCardForEachTatooineLocationYouOccupy() {
        var scn = GetScenario();

        var entanglements = scn.GetDSCard("entanglements");
        var cantina = scn.GetDSCard("cantina");
        var wastes = scn.GetDSCard("wastes");
        var docks = scn.GetDSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var ponda = scn.GetDSCard("ponda");
        var tarkin = scn.GetDSCard("tarkin");
        var battleship = scn.GetDSCard("battleship");
        var order = scn.GetDSCard("order");
        var naboo = scn.GetDSCard("naboo");

        scn.StartGame();

        scn.MoveLocationToTable(wastes);
        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(cantina, trooper);
        scn.MoveCardsToLocation(wastes, trooper2);
        scn.MoveCardsToLocation(docks, trooper3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(naboo, order, battleship, tarkin, ponda);
        scn.DSUseCardAction(entanglements, "Peek");
        //test1: three sites and the system
        assertEquals(4, scn.DSGetChoiceMax());
        scn.DSDecided(4);
        assertEquals(4, scn.DSGetCardChoiceCount());
        assertTrue(scn.DSHasCardChoicesAvailable(ponda, tarkin, battleship, order));
        scn.DSChooseCard(tarkin);
        scn.PassAllResponses();
        assertInHand(tarkin);
        assertInZone(Zone.RESERVE_DECK, ponda, battleship, order);
        scn.LSPass();
        //test2: once
        assertFalse(scn.DSCardActionAvailable(entanglements, "Peek"));
    }

    @Test
    public void ImperialEntanglementsBackPeeksOnlyAtTheChosenNumberOfCards() {
        var scn = GetScenario();

        var entanglements = scn.GetDSCard("entanglements");
        var cantina = scn.GetDSCard("cantina");
        var wastes = scn.GetDSCard("wastes");
        var docks = scn.GetDSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var ponda = scn.GetDSCard("ponda");
        var tarkin = scn.GetDSCard("tarkin");
        var battleship = scn.GetDSCard("battleship");
        var order = scn.GetDSCard("order");
        var naboo = scn.GetDSCard("naboo");

        scn.StartGame();

        scn.MoveLocationToTable(wastes);
        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(cantina, trooper);
        scn.MoveCardsToLocation(wastes, trooper2);
        scn.MoveCardsToLocation(docks, trooper3);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(battleship, tarkin, ponda);
        scn.DSUseCardAction(entanglements, "Peek");
        scn.DSDecided(2);
        assertEquals(2, scn.DSGetCardChoiceCount());
        assertTrue(scn.DSHasCardChoicesAvailable(ponda, tarkin));
    }

    @Test
    public void ImperialEntanglementsBackDeploysTatooineBattlegroundSiteOncePerTurn() {
        var scn = GetScenario();

        var entanglements = scn.GetDSCard("entanglements");
        var cantina = scn.GetDSCard("cantina");
        var wastes = scn.GetDSCard("wastes");
        var docks = scn.GetDSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var desert = scn.GetDSCard("desert");
        var order = scn.GetDSCard("order");
        var ponda = scn.GetDSCard("ponda");

        scn.StartGame();

        scn.MoveLocationToTable(wastes);
        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(cantina, trooper);
        scn.MoveCardsToLocation(wastes, trooper2);
        scn.MoveCardsToLocation(docks, trooper3);
        scn.MoveCardsToDSHand(order, ponda);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(entanglements.isFlipped());
        //test1: the deployment limits stay
        assertFalse(scn.DSDeployAvailable(order));
        assertFalse(scn.DSDeployAvailable(ponda));
        scn.MoveCardsToTopOfOwnReserveDeck(desert);
        scn.DSUseCardAction(entanglements, "Deploy");
        scn.DSChooseCard(desert);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, desert);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(entanglements));
    }

    @Test
    public void ImperialEntanglementsBackMakesOpponentsCharactersUseOneMoreForceToMove() {
        var scn = GetScenario();

        var rebel = scn.GetLSCard("rebel");
        var entanglements = scn.GetDSCard("entanglements");
        var cantina = scn.GetDSCard("cantina");
        var wastes = scn.GetDSCard("wastes");
        var docks = scn.GetDSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");

        scn.StartGame();

        scn.MoveLocationToTable(wastes);
        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(cantina, trooper);
        scn.MoveCardsToLocation(wastes, trooper2);
        scn.MoveCardsToLocation(docks, trooper3);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(entanglements.isFlipped());
        scn.MoveCardsToLocation(docks, rebel);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(rebel, wastes);
        scn.PassAllResponses();
        assertAtLocation(wastes, rebel);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void ImperialEntanglementsBackStopsOpponentsCharacterFromMovingWithOneForce() {
        var scn = GetScenario();

        var rebel = scn.GetLSCard("rebel");
        var entanglements = scn.GetDSCard("entanglements");
        var cantina = scn.GetDSCard("cantina");
        var wastes = scn.GetDSCard("wastes");
        var docks = scn.GetDSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");

        scn.StartGame();

        scn.MoveLocationToTable(wastes);
        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(cantina, trooper);
        scn.MoveCardsToLocation(wastes, trooper2);
        scn.MoveCardsToLocation(docks, trooper3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToLocation(docks, rebel);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.DrainLSForcePileTo(1);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(rebel));
    }

    @Test
    public void ImperialEntanglementsBackRetrievesTrooperOnceDuringDrawPhase() {
        var scn = GetScenario();

        var entanglements = scn.GetDSCard("entanglements");
        var cantina = scn.GetDSCard("cantina");
        var wastes = scn.GetDSCard("wastes");
        var docks = scn.GetDSCard("docks");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var tarkin = scn.GetDSCard("tarkin");
        var cadet = scn.GetDSCard("cadet");

        scn.StartGame();

        scn.MoveLocationToTable(wastes);
        scn.MoveLocationToTable(docks);
        scn.MoveCardsToLocation(cantina, trooper);
        scn.MoveCardsToLocation(wastes, trooper2);
        scn.MoveCardsToLocation(docks, trooper3);
        scn.MoveCardsToTopOfOwnLostPile(cadet, tarkin);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(entanglements, "Retrieve"));
        scn.SkipToPhase(Phase.DRAW);
        scn.DSUseCardAction(entanglements, "Retrieve");
        scn.PassAllResponses();
        //only the trooper
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(cadet);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, cadet);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(entanglements, "Retrieve"));
    }
}
