package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Jaina Solo */
public class Card_601_046_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_46"); // Jaina Solo
                    put("falcon", "1_143"); // Millennium Falcon
                    put("xwing", "1_146"); // X-wing
                    put("red5", "2_71"); // Red 5
                    put("commander", "3_3"); // Commander Luke Skywalker
                    put("pilot", "1_27"); // Rebel Pilot
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("yavin", "1_135"); // Yavin 4
                    put("chewie", "2_3"); // Chewbacca
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void JainaSoloStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Jaina Solo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.NEW_REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.NEW_REPUBLIC);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_9);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.ROGUE_SQUADRON);
            add(Keyword.PADAWAN);
        }});
        assertTrue(card.hasPersona(Persona.JAINA));
    }

    @Test
    public void JainaSoloXWingsDeployForOneLessHereAndAreImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var falcon = scn.GetLSCard("falcon");
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(lsSite, falcon);
        scn.BoardAsPilot(falcon, card);
        assertEquals(3 + 3, scn.GetPower(falcon));
        assertEquals(2 - 1, Cost(scn, xwing, lsSite), scn.epsilon);
        assertEquals(2, Cost(scn, xwing, yavin), scn.epsilon);
        scn.MoveCardsToLSHand(xwing);
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(xwing);
        scn.LSChooseCard(lsSite);
        scn.PassAllResponses();
        assertEquals(force - (2 - 1), scn.GetLSForcePileCount());
        assertEquals(5, Immunity(scn, xwing), scn.epsilon);
    }

    @Test
    public void JainaSoloTakesNonUniqueXWingOrRogueSquadronPilotIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var red5 = scn.GetLSCard("red5");
        var commander = scn.GetLSCard("commander");
        var pilot = scn.GetLSCard("pilot");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(xwing, red5, commander, pilot);
        scn.LSUseCardAction(card, "into hand");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(xwing, commander));
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(commander);
        scn.PassAllResponses();
        assertInHand(commander);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void JainaSoloAddsBattleDestinyWithSkywalker() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, luke, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1 + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void JainaSoloAddsNoBattleDestinyWithoutSkywalkerOrOtherSolo() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var chewie = scn.GetLSCard("chewie");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, chewie, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void JainaSoloImmunityRisesWithLeia() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var leia = scn.GetLSCard("leia");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        assertEquals(4, Immunity(scn, card), scn.epsilon);
        scn.MoveCardsToLocation(dsSite, leia);
        assertEquals(6, Immunity(scn, card), scn.epsilon);
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl affected) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), affected);
    }

    private float Cost(VirtualTableScenario scn, PhysicalCardImpl starship, PhysicalCardImpl system) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), starship, starship, system, false, null, false, 0, null, false);
    }
}
