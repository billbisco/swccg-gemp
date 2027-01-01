package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("paploo", "210_22");
                    put("bike", "8_83");
                    put("scout", "3_16");
                    put("scout2", "3_16");
                    put("rebel", "1_28");
                    put("bunker", "8_70");
                    put("forest", "8_72");
                    put("trail", "8_75");
                }},
                new HashMap<>()
                {{
                    put("patrol", "8_128");
                    put("dstrooper", "1_194");
                    put("dstrooper2", "1_194");
                    put("vader", "1_168");
                }},
                10,
                10,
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
    public void PaplooStatsAndKeywordsAreCorrect() {
        /**
         * Title: Paploo
         * Side: Light
         * Type: Character
         * Subtype: Alien
         * Uniqueness: Unique
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Landspeed: 1
         * Forfeit: 2
         * Lore: Ewok '''scout'''. Son of Warok. Brave, adventurous '''thief'''. Stole an Imperial speeder bike to create a diversion. “Not bad for a little furball.”
         * Game Text: While on Endor, Perimeter Patrol is suspended. Once per game, if in battle with a speeder bike
         *              (or two scouts), may relocate Paploo and one opponent’s character of ability < 4 present with
         *              him (unless either are ‘hit’) to an adjacent site.
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("paploo").getBlueprint();

        assertEquals("Paploo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(CardCategory.CHARACTER, card.getCardCategory());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_10);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.THIEF);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.PAPLOO);
        }});
        assertEquals(Species.EWOK, card.getSpecies());
    }

    private void PlaceAtForest(VirtualTableScenario scn, PhysicalCardImpl... cards) {
    scn.MoveLocationToTable(scn.GetLSCard("bunker"));
    scn.MoveLocationToTable(scn.GetLSCard("forest"));
    var forest = scn.GetLSCard("forest");
    scn.MoveCardsToLocation(forest, cards);
    scn.DSActivateForceCheat(5);
    scn.LSActivateForceCheat(5);
    scn.SkipToPhase(Phase.BATTLE);
    }
    private void StartBattleAtForest(VirtualTableScenario scn) {
    scn.DSInitiateBattle(scn.GetLSCard("forest"));
    scn.PassAllResponses();
    scn.DSPass();
    }

    @Test
    public void PaplooSuspendsPerimeterPatrolWhileOnEndor() {
        var scn = GetScenario();

        var paploo = scn.GetLSCard("paploo");
        var scout = scn.GetLSCard("scout");
        var bunker = scn.GetLSCard("bunker");
        var forest = scn.GetLSCard("forest");
        var patrol = scn.GetDSCard("patrol");
        var dstrooper = scn.GetDSCard("dstrooper");

        scn.StartGame();

        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(bunker, dstrooper);
        scn.AttachCardsTo(bunker, patrol);
        scn.MoveCardsToLocation(forest, paploo);
        scn.MoveCardsToLSHand(scout);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int lost = scn.GetLSLostPileCount();
        scn.LSDeployCard(scout);
        scn.LSChooseCard(forest);
        scn.PassAllResponses();
        assertAtLocation(forest, scout);
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(lost, scn.GetLSLostPileCount());
    }

    @Test
    public void PaplooDoesNotSuspendPerimeterPatrolWhileElsewhere() {
        var scn = GetScenario();

        var paploo = scn.GetLSCard("paploo");
        var scout = scn.GetLSCard("scout");
        var bunker = scn.GetLSCard("bunker");
        var forest = scn.GetLSCard("forest");
        var patrol = scn.GetDSCard("patrol");
        var dstrooper = scn.GetDSCard("dstrooper");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(bunker);
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(bunker, dstrooper);
        scn.AttachCardsTo(bunker, patrol);
        scn.MoveCardsToLocation(marketplace, paploo);
        scn.MoveCardsToLSHand(scout);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scout);
        scn.LSChooseCard(forest);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void PaplooRelocatesWithOpponentsCharacterToAdjacentSiteWithTwoScouts() {
        var scn = GetScenario();

        var paploo = scn.GetLSCard("paploo");
        var scout = scn.GetLSCard("scout");
        var scout2 = scn.GetLSCard("scout2");
        var rebel = scn.GetLSCard("rebel");
        var bunker = scn.GetLSCard("bunker");
        var forest = scn.GetLSCard("forest");
        var dstrooper = scn.GetDSCard("dstrooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        PlaceAtForest(scn, paploo, scout, scout2, rebel, dstrooper, vader);
        StartBattleAtForest(scn);
        scn.LSUseCardAction(paploo);
        //neither Vader, of ability 6, nor your own characters
        assertTrue(scn.LSHasCardChoiceAvailable(dstrooper));
        assertFalse(scn.LSHasCardChoiceAvailable(vader));
        assertFalse(scn.LSHasCardChoiceAvailable(rebel));
        scn.LSChooseCard(dstrooper);
        scn.LSChooseCard(bunker);
        scn.PassAllResponses();
        assertAtLocation(bunker, paploo, dstrooper);
    }

    @Test
    public void PaplooRelocatesOnlyOncePerGame() {
        var scn = GetScenario();

        var paploo = scn.GetLSCard("paploo");
        var scout = scn.GetLSCard("scout");
        var scout2 = scn.GetLSCard("scout2");
        var bunker = scn.GetLSCard("bunker");
        var forest = scn.GetLSCard("forest");
        var dstrooper = scn.GetDSCard("dstrooper");

        scn.StartGame();

        PlaceAtForest(scn, paploo, scout, scout2, dstrooper);
        StartBattleAtForest(scn);
        scn.LSUseCardAction(paploo);
        scn.LSChooseCard(dstrooper);
        scn.LSChooseCard(bunker);
        scn.PassAllResponses();
        assertAtLocation(bunker, paploo, dstrooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(forest, paploo, scout, scout2, dstrooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(forest);
        scn.PassAllResponses();
        assertFalse(scn.LSCardActionAvailable(paploo));
    }

    @Test
    public void PaplooRelocatesWithSpeederBikeInBattle() {
        var scn = GetScenario();

        var paploo = scn.GetLSCard("paploo");
        var bike = scn.GetLSCard("bike");
        var scout = scn.GetLSCard("scout");
        var bunker = scn.GetLSCard("bunker");
        var forest = scn.GetLSCard("forest");
        var dstrooper = scn.GetDSCard("dstrooper");

        scn.StartGame();

        scn.AttachCardsTo(scn.GetLSCard("starting-location"), bike);
        scn.BoardAsPilot(bike, scout);
        PlaceAtForest(scn, paploo, bike, dstrooper);
        StartBattleAtForest(scn);
        assertTrue(scn.LSCardActionAvailable(paploo));
    }

    @Test
    public void PaplooDoesNotRelocateWithOnlyOneScout() {
        var scn = GetScenario();

        var paploo = scn.GetLSCard("paploo");
        var scout = scn.GetLSCard("scout");
        var rebel = scn.GetLSCard("rebel");
        var dstrooper = scn.GetDSCard("dstrooper");

        scn.StartGame();

        PlaceAtForest(scn, paploo, scout, rebel, dstrooper);
        StartBattleAtForest(scn);
        assertFalse(scn.LSCardActionAvailable(paploo));
    }

    @Test
    public void PaplooDoesNotRelocateWithoutOpponentsCharacterOfAbilityLessThanFour() {
        var scn = GetScenario();

        var paploo = scn.GetLSCard("paploo");
        var scout = scn.GetLSCard("scout");
        var scout2 = scn.GetLSCard("scout2");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        PlaceAtForest(scn, paploo, scout, scout2, vader);
        StartBattleAtForest(scn);
        assertFalse(scn.LSCardActionAvailable(paploo));
    }

    @Test
    public void PaplooDoesNotRelocateWhenPaplooIsHit() {
        var scn = GetScenario();

        var paploo = scn.GetLSCard("paploo");
        var scout = scn.GetLSCard("scout");
        var scout2 = scn.GetLSCard("scout2");
        var dstrooper = scn.GetDSCard("dstrooper");

        scn.StartGame();

        PlaceAtForest(scn, paploo, scout, scout2, dstrooper);
        paploo.setHit(true);
        StartBattleAtForest(scn);
        assertFalse(scn.LSCardActionAvailable(paploo));
    }

    @Test
    public void PaplooDoesNotRelocateWithHitCharacter() {
        var scn = GetScenario();

        var paploo = scn.GetLSCard("paploo");
        var scout = scn.GetLSCard("scout");
        var scout2 = scn.GetLSCard("scout2");
        var dstrooper = scn.GetDSCard("dstrooper");

        scn.StartGame();

        PlaceAtForest(scn, paploo, scout, scout2, dstrooper);
        dstrooper.setHit(true);
        StartBattleAtForest(scn);
        assertFalse(scn.LSCardActionAvailable(paploo));
    }
}
