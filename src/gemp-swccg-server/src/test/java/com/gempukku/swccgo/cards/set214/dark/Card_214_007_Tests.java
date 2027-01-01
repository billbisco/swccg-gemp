package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromOffTableEffect;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_214_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("ochi", "214_7");
                    put("legacy", "214_2"); // Bestoon Legacy
                    put("tie", "1_304");
                    put("palpatine", "214_8"); // Palpatine, Emperor Returned
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("yavin4", "1_296");
                    put("throne", "214_4"); // Exegol: Sith Throne
                    put("bay", "1_285");
                    put("vader", "1_168");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OchiStatsAreCorrect() {
        /**
         * Title: Ochi
         * Side: Dark
         * Type: Sith
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 3
         * Ability: 4
         * Forfeit: 5
         * Icons: Sith, Pilot, Warrior, Episode Vii, Virtual Set 14
         * Keywords: Assassin
         * Persona: Ochi
         * Set: Virtual Set 14
         * Lore: Assassin.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("ochi").getBlueprint();

        assertEquals("Ochi", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Assassin.", card.getLore());
        assertTrue(card.hasPersona(Persona.OCHI));
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.SITH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SITH);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_14);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ASSASSIN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        return scn;
    }

    @Test
    public void OchiAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("tie"));
        int before = scn.GetPower(scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("ochi"));
        assertEquals(before + 2, scn.GetPower(scn.GetDSCard("tie")));
    }

    private float Immunity(VirtualTableScenario scn, String ship) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard(ship));
    }

    @Test
    public void OchiMakesBestoonLegacyImmuneToAttritionWhilePilotingIt() {
        //test1: piloting Bestoon Legacy; test2: another starship; test3: as a passenger
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("legacy"), scn.GetDSCard("tie"));
        float alone = Immunity(scn, "legacy");
        scn.BoardAsPilot(scn.GetDSCard("legacy"), scn.GetDSCard("ochi"));
        assertEquals(0, alone, scn.epsilon);
        assertEquals(5, Immunity(scn, "legacy"), scn.epsilon); //test1
        assertEquals(0, Immunity(scn, "tie"), scn.epsilon); //test2
        scn = Start();
        scn.MoveCardsToLocation(scn.GetDSCard("yavin4"), scn.GetDSCard("legacy"));
        scn.BoardAsPassenger(scn.GetDSCard("legacy"), scn.GetDSCard("ochi"));
        assertEquals(0, Immunity(scn, "legacy"), scn.epsilon); //test3
    }

    private int TotalPower(VirtualTableScenario scn, String emperor, String ochiSite) {
        var bay = scn.GetDSCard("bay");
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        if (emperor != null) scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard(emperor));
        scn.MoveCardsToLocation(ochiSite.equals("bay") ? bay : scn.GetDSStartingLocation(), scn.GetDSCard("ochi"));
        scn.MoveCardsToLocation(bay, scn.GetDSCard("st1"), scn.GetLSCard("trooper"));
        assertEquals(1, scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), bay, VirtualTableScenario.LS, false, false), scn.epsilon);
        return (int) scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), bay, VirtualTableScenario.DS, false, false);
    }

    @Test
    public void OchiAddsThreeToTotalPowerWithEpisodeVIIEmperorOnTable() {
        //test1: [Episode VII] Emperor on table; test2: none; test3: another Emperor; test4: Ochi elsewhere
        assertEquals(7, TotalPower(Start(), "palpatine", "bay")); //test1
        assertEquals(4, TotalPower(Start(), null, "bay")); //test2
        assertEquals(4, TotalPower(Start(), "emperor", "bay")); //test3
        assertEquals(1, TotalPower(Start(), "palpatine", "marketplace")); //test4
    }

    private int LostWhenPlacedOutOfPlay(PhysicalCardImpl card, boolean fromLostPile, boolean ochiOnTable, VirtualTableScenario scn) {
        if (ochiOnTable) scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("ochi"));
        if (fromLostPile) scn.MoveCardsToTopOfOwnLostPile(card);
        else scn.MoveCardsToLocation(scn.GetDSCard("bay"), card);
        scn.SkipToPhase(Phase.CONTROL);
        int light = scn.GetLSLifeForceRemaining();
        int dark = scn.GetDSLifeForceRemaining();
        var action = new TopLevelGameTextAction(scn.GetDSCard("vader"), 1);
        if (fromLostPile) scn.DSExecuteAdHocEffect(scn.GetDSCard("vader"), new PlaceCardOutOfPlayFromOffTableEffect(action, card));
        else scn.DSExecuteAdHocEffect(scn.GetDSCard("vader"), new PlaceCardOutOfPlayFromTableEffect(action, card));
        for (int i = 0; i < 8 && !scn.AwaitingDSControlPhaseActions() && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertInZone(Zone.OUT_OF_PLAY, card);
        assertEquals(dark, scn.GetDSLifeForceRemaining());
        return light - scn.GetLSLifeForceRemaining();
    }

    @Test
    public void OchiMakesOpponentLoseForceWhenTheirCharacterIsPlacedOutOfPlay() {
        //test1: from table; test2: from Lost Pile; test3: not a starship; test4: not your own character; test5: Ochi not on table
        var scn = Start();
        assertEquals(1, LostWhenPlacedOutOfPlay(scn.GetLSCard("luke"), false, true, scn)); //test1
        scn = Start();
        assertEquals(1, LostWhenPlacedOutOfPlay(scn.GetLSCard("luke"), true, true, scn)); //test2
        scn = Start();
        assertEquals(0, LostWhenPlacedOutOfPlay(scn.GetLSCard("xwing"), true, true, scn)); //test3
        scn = Start();
        assertEquals(0, LostWhenPlacedOutOfPlay(scn.GetDSCard("st1"), true, true, scn)); //test4
        scn = Start();
        assertEquals(0, LostWhenPlacedOutOfPlay(scn.GetLSCard("luke"), true, false, scn)); //test5
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }
}
