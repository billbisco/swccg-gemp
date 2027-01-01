package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("beWithMe", "217_29");
                    put("saddle", "210_1"); // Ahch-To: Saddle
                    put("niima", "204_27"); // Jakku: Niima Outpost Shipyard
                    put("rey", "204_9"); // Rey
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("finn", "204_6");
                    put("obiwan", "1_21"); // Obi-Wan Kenobi (a Jedi)
                    put("yoda", "13_48"); // Yoda, Master Of The Force (a Jedi)
                    put("kiAdi", "12_10"); // Ki-Adi-Mundi (a Jedi)
                    put("chewie", "204_4"); // Chewie With Bowcaster
                    put("solo", "204_11"); // Solo (adds one battle destiny if with Chewie or Rey)
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BeWithMeStatsAreCorrect() {
        /**
         * Title: Be With Me
         * Side: Light
         * Type: Epic Event
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Epic Event, Episode Vii, Virtual Set 17
         * Set: Virtual Set 17
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("beWithMe").getBlueprint();

        assertEquals("Be With Me", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario StartWithEvent() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("beWithMe"));
        scn.MoveLocationToTable(scn.GetLSCard("niima"));
        return scn;
    }

    @Test
    public void BeWithMeRequiresAhchToLocation() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("beWithMe"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("beWithMe")));
        scn.MoveLocationToTable(scn.GetLSCard("saddle"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("beWithMe"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("beWithMe"));
    }

    @Test
    public void BeWithMeAddsPowerAndForfeitToReyForEachJediOnTableOrOutOfPlay() {
        var scn = StartWithEvent();
        var rey = scn.GetLSCard("rey");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rey, scn.GetLSCard("finn"));
        assertEquals(4, scn.GetPower(rey));
        assertEquals(7, scn.GetForfeit(rey));
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetLSCard("obiwan"));
        scn.MoveOutOfPlay(scn.GetLSCard("yoda"));
        assertEquals(6, scn.GetPower(rey));
        assertEquals(9, scn.GetForfeit(rey));
        assertEquals(4, scn.GetPower(scn.GetLSCard("finn")));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("kiAdi"));
        assertEquals(6, scn.GetPower(rey));
    }

    private int LSBattleDestiny(boolean reyInBattle, boolean withEvent) {
        var scn = StartWithEvent();
        if (!withEvent) scn.MoveOutOfPlay(scn.GetLSCard("beWithMe"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetDSCard("st1"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(reyInBattle ? scn.GetDSStartingLocation() : scn.GetLSCard("niima"), scn.GetLSCard("finn"));
        scn.MoveCardsToLocation(reyInBattle ? scn.GetDSStartingLocation() : scn.GetLSCard("niima"), scn.GetLSCard("rey"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(3);
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        String draw = " as a " + (reyInBattle && withEvent ? "4" : "3") + " for battle destiny";
        assertTrue(scn.gameState().getLastMessages().stream().anyMatch(x -> x.startsWith("Light Side Player draws") && x.contains(draw)));
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void BeWithMeAddsOneToYourBattleDestinyDrawsWhileReyInBattle() {
        LSBattleDestiny(true, true);
        LSBattleDestiny(false, true);
        LSBattleDestiny(true, false);
    }

    @Test
    public void BeWithMeAddsOneToReysWeaponDestinyDrawsInBattle() {
        //test1: Rey fires; test2: Finn fires
        for (String shooter : new String[]{"rey", "finn"}) {
            var scn = StartWithEvent();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rey"), scn.GetLSCard("finn"), scn.GetDSCard("st1"));
            scn.AttachCardsTo(scn.GetLSCard(shooter), scn.GetLSCard("saber"));
            scn.SkipToLSTurn();
            scn.LSActivateForceCheat(6);
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            scn.PrepareLSDestiny(2);
            scn.PrepareLSDestiny(2);
            scn.LSUseCardAction(scn.GetLSCard("saber"));
            scn.LSChooseCard(scn.GetDSCard("st1"));
            scn.PassAllResponses();
            String draw = " as a " + (shooter.equals("rey") ? "3" : "2") + " for weapon destiny";
            assertTrue(scn.gameState().getLastMessages().stream().anyMatch(x -> x.contains(draw)));
        }
    }

    private int LSDraws(boolean withEvent, boolean reyThere) {
        var scn = StartWithEvent();
        if (!withEvent) scn.MoveOutOfPlay(scn.GetLSCard("beWithMe"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("solo"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(reyThere ? "rey" : "chewie"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void BeWithMeStopsReyAndCharactersWithHerFromAddingBattleDestiny() {
        //Solo adds one battle destiny if with Chewie or Rey
        assertEquals(2, LSDraws(false, true));
        assertEquals(1, LSDraws(true, true));
        assertEquals(2, LSDraws(true, false));
    }

    @Test
    public void BeWithMeReyAddsOneToYourForceGenerationUnlessOnJakku() {
        var scn = StartWithEvent();
        var modifiers = scn.game().getModifiersQuerying();
        float without = modifiers.getTotalForceGeneration(scn.gameState(), VirtualTableScenario.LS);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rey"));
        assertEquals(without + 1, modifiers.getTotalForceGeneration(scn.gameState(), VirtualTableScenario.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetLSCard("rey"));
        assertEquals(without, modifiers.getTotalForceGeneration(scn.gameState(), VirtualTableScenario.LS), scn.epsilon);
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else scn.PlayerPass(decider);
    }
}
