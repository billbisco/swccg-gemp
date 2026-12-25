package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("neb", "7_34");
                    put("kitonak1", "6_23");
                    put("kitonak2", "6_23");
                }},
                new HashMap<>() {{
                    put("evazan", "1_172");
                    put("trooper", "1_194");
                    put("cantina", "1_290");
                }}
        );
    }

    @Test
    public void NebDuloStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("neb").getBlueprint();

        assertEquals("Neb Dulo", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void NebDuloIsPowerPlusThreeWhenPresentWithYourMusician() {
        var scn = GetScenario();
        var neb = scn.GetLSCard("neb");
        var kitonak1 = scn.GetLSCard("kitonak1");
        var kitonak2 = scn.GetLSCard("kitonak2");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, neb);
        assertEquals(2, scn.GetPower(neb));
        scn.MoveCardsToLocation(dsSite, kitonak1);
        assertEquals(2 + 3, scn.GetPower(neb));
        scn.MoveCardsToLocation(dsSite, kitonak2);
        assertEquals(2 + 3, scn.GetPower(neb));
    }

    @Test
    public void NebDuloMakesWeakCharacterMoveAwayForFreeWhenBattleInitiated() {
        var scn = GetScenario();
        var neb = scn.GetLSCard("neb");
        var kitonak1 = scn.GetLSCard("kitonak1");
        var kitonak2 = scn.GetLSCard("kitonak2");
        var evazan = scn.GetDSCard("evazan");
        var trooper = scn.GetDSCard("trooper");
        var cantina = scn.GetDSCard("cantina");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: only ability less than the 2 musicians present
        //test2: moves away for free

        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, neb, kitonak1, kitonak2, evazan, trooper);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.LSInitiateBattle(cantina);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(neb);
        assertFalse(scn.LSHasCardChoiceAvailable(evazan)); //test1
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        scn.DSExpectDecision("move away");
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(dsSite, trooper); //test2
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void NebDuloCharacterIsLostWhenOpponentDoesNotMoveItAway() {
        var scn = GetScenario();
        var neb = scn.GetLSCard("neb");
        var kitonak1 = scn.GetLSCard("kitonak1");
        var kitonak2 = scn.GetLSCard("kitonak2");
        var evazan = scn.GetDSCard("evazan");
        var trooper = scn.GetDSCard("trooper");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, neb, kitonak1, kitonak2, evazan, trooper);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(cantina);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(neb);
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, trooper);
    }

    @Test
    public void NebDuloAlsoWorksWhenOpponentInitiatesAndIsOptional() {
        var scn = GetScenario();
        var neb = scn.GetLSCard("neb");
        var kitonak1 = scn.GetLSCard("kitonak1");
        var kitonak2 = scn.GetLSCard("kitonak2");
        var evazan = scn.GetDSCard("evazan");
        var trooper = scn.GetDSCard("trooper");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, neb, kitonak1, kitonak2, evazan, trooper);

        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(cantina);
        scn.PassForceUseResponses();
        assertTrue(scn.LSCardActionAvailable(neb));
        scn.PassAllResponses();
        assertAtLocation(cantina, trooper, evazan);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void NebDuloNeedsMoreMusiciansThanTheCharactersAbility() {
        var scn = GetScenario();
        var neb = scn.GetLSCard("neb");
        var kitonak1 = scn.GetLSCard("kitonak1");
        var evazan = scn.GetDSCard("evazan");
        var trooper = scn.GetDSCard("trooper");
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, neb, kitonak1, evazan, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(cantina);
        scn.PassForceUseResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }
}
