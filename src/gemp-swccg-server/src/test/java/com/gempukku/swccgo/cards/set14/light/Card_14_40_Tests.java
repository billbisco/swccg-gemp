package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_40_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("guns", "14_40");
                    put("hallway", "14_51");
                    put("core", "13_32");
                    put("plains", "12_79");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void AscensionGunsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("guns").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Light Side targets the given characters at Theed Palace Hallway during its move phase. */
    private void PlayOn(VirtualTableScenario scn, PhysicalCardImpl... targets) {
        var guns = scn.GetLSCard("guns");
        var hallway = scn.GetLSCard("hallway");
        var core = scn.GetLSCard("core");
        var plains = scn.GetLSCard("plains");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        scn.MoveLocationToTable(hallway);
        scn.MoveLocationToTable(core);
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(hallway, luke, han, leia, vader);
        scn.MoveCardsToLSHand(guns);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(guns);
        scn.LSChooseCard(core);
        assertTrue(scn.LSHasCardChoicesAvailable(luke, han, leia));
        assertFalse(scn.LSHasCardChoiceAvailable(vader));
        scn.LSChooseCards(targets);
    }

    @Test
    public void AscensionGunsRelocatesTargetsWhenDestinyPlusTwoExceedsTheirNumber() {
        var scn = GetScenario();
        //test1: 1 + 2 > 2
        var guns = scn.GetLSCard("guns");
        var hallway = scn.GetLSCard("hallway");
        var core = scn.GetLSCard("core");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        PlayOn(scn, luke, han);
        scn.PassAllResponses();
        assertAtLocation(core, luke, han); //test1
        assertAtLocation(hallway, leia);
        assertInZone(Zone.LOST_PILE, guns);
    }

    @Test
    public void AscensionGunsLosesTargetsWhenDestinyPlusTwoEqualsTheirNumber() {
        var scn = GetScenario();
        //test1: 1 + 2 = 3
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        PlayOn(scn, luke, han, leia);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card to be lost");
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, luke, han, leia); //test1
    }

    @Test
    public void AscensionGunsLosesTargetsWhenDestinyDrawFails() {
        var scn = GetScenario();
        //test1: the Reserve Deck is empty when destiny is drawn
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        PlayOn(scn, luke);
        while (scn.GetLSReserveDeckCount() > 0) {
            scn.MoveCardsToTopOfLSUsedPile(scn.GetTopOfLSReserveDeck());
        }
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, luke); //test1
    }

    @Test
    public void AscensionGunsMayRelocateToInteriorNabooSiteOnly() {
        var scn = GetScenario();
        var guns = scn.GetLSCard("guns");
        var hallway = scn.GetLSCard("hallway");
        var core = scn.GetLSCard("core");
        var plains = scn.GetLSCard("plains");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(hallway);
        scn.MoveLocationToTable(core);
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(hallway, luke);
        scn.MoveCardsToLSHand(guns);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPlayCard(guns);
        assertTrue(scn.LSHasCardChoiceAvailable(core));
        assertEquals(1, scn.LSGetCardChoiceCount());
    }

    @Test
    public void AscensionGunsCannotBePlayedOutsideYourMovePhaseOrWithoutCharacterAtHallway() {
        var scn = GetScenario();
        //test1: not in your control phase
        //test2: not while your characters are at another Naboo site
        var guns = scn.GetLSCard("guns");
        var hallway = scn.GetLSCard("hallway");
        var core = scn.GetLSCard("core");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(hallway);
        scn.MoveLocationToTable(core);
        scn.MoveCardsToLocation(hallway, luke);
        scn.MoveCardsToLSHand(guns);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(guns)); //test1
        scn.MoveCardsToLocation(core, luke);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardPlayAvailable(guns)); //test2
    }
}
