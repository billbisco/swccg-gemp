package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_224_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cracken", "601_224");
                    put("scout", "1104_16"); // Rebel Scout
                    put("bothan", "1103_7"); // Commander Vanden Willard (spy)
                    put("luke", "1_19"); // Luke Skywalker (no scout, no spy)
                    put("falcon", "1_143"); // Millennium Falcon
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("storm", "1_194");
                    put("sunsdown", "1_230"); // Sunsdown (adds a destiny to power for both players)
                    put("tatooine", "1_289");
                    put("top", "1_194");
                    put("second", "1_249");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void GeneralAirenCrackenStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("cracken").getBlueprint();
        assertEquals("General Airen Cracken", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.CRACKEN));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
            add(Keyword.SCOUT);
            add(Keyword.INFORMATION_BROKER);
        }});
    }

    @Test
    public void GeneralAirenCrackenAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("cracken"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("falcon")));
    }

    private boolean MayAdd(VirtualTableScenario scn, String player, boolean toPower) {
        var query = scn.game().getModifiersQuerying();
        return toPower ? !query.mayNotAddDestinyDrawsToPower(scn.gameState(), player) : !query.mayNotAddDestinyDrawsToAttrition(scn.gameState(), player);
    }

    private VirtualTableScenario Battle(boolean crackenHere) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.AttachCardsTo(scn.GetDSCard("tatooine"), scn.GetDSCard("sunsdown"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(crackenHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("cracken"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void GeneralAirenCrackenStopsOpponentsDestinyDrawsToPowerAndAttritionHere() {
        //test1: opponent; test2: not you; test3: not in a battle elsewhere
        var scn = Battle(true);
        assertFalse(MayAdd(scn, VirtualTableScenario.DS, true)); //test1
        assertFalse(MayAdd(scn, VirtualTableScenario.DS, false));
        assertTrue(MayAdd(scn, VirtualTableScenario.LS, true)); //test2
        assertTrue(MayAdd(scn, VirtualTableScenario.LS, false));
        scn = Battle(false);
        assertTrue(MayAdd(scn, VirtualTableScenario.DS, true)); //test3
        assertTrue(MayAdd(scn, VirtualTableScenario.DS, false));
    }

    private VirtualTableScenario With(String... light) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("cracken"), scn.GetDSCard("storm"));
        for (String name : light) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(name));
        return scn;
    }

    private int BattleDestinies(String... light) {
        var scn = With(light);
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void GeneralAirenCrackenAddsBattleDestinyWhileAllYourAbilityHereIsFromScoutsAndSpies() {
        assertEquals(1, BattleDestinies());
        assertEquals(1, BattleDestinies("scout"));
        assertEquals(1 + 1, BattleDestinies("scout", "bothan")); // ability 5 allows one anyway
        assertEquals(1, BattleDestinies("luke"));
    }

    private boolean MayPeek(String... light) {
        var scn = With(light);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        return scn.LSCardActionAvailable(scn.GetLSCard("cracken"), "Peek");
    }

    @Test
    public void GeneralAirenCrackenPeeksAtTopOfOpponentsForcePileOnceDuringYourTurn() {
        //test1: with scouts and spies only; test2: not with another character with ability; test3: the top card; test4: once; test5: not in opponent's turn
        assertTrue(MayPeek("scout", "bothan")); //test1
        assertFalse(MayPeek("luke")); //test2
        var scn = With();
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("cracken"), "Peek")); //test5
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("second"), scn.GetDSCard("top"));
        scn.LSUseCardAction(scn.GetLSCard("cracken"), "Peek");
        scn.PassAllResponses();
        assertTrue(scn.LSGetBPChoices().contains(scn.GetTopOfDSForcePile().getBlueprintId(true))); //test3
        assertEquals(1, scn.LSGetBPChoices().size());
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("cracken"), "Peek")); //test4
    }
}
