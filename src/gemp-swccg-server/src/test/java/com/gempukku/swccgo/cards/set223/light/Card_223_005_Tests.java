package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jyn", "223_5");
                    put("stardust", "209_18"); // Stardust
                    put("vault", "209_25"); // Scarif: Data Vault
                    put("leia", "1_17"); // Leia Organa (spy)
                    put("luke", "1_19"); // Luke Skywalker (no spy)
                    put("han", "1_11");
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("choke", "1_264"); // Physical Choke
                    put("plains", "3_148"); // Hoth: Ice Plains (no Light Side Force icon)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JynErsoHeroicRebelStatsAreCorrect() {
        /**
         * Title: Jyn Erso, Heroic Rebel
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Ability: 3
         * Forfeit: 5
         * Icons: Rebel, Warrior, Virtual Set 23
         * Keywords: Female, Leader, Spy
         * Persona: Jyn
         * Set: Virtual Set 23
         * Lore: Female leader and spy.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("jyn").getBlueprint();

        assertEquals("Jyn Erso, Heroic Rebel", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Female leader and spy.", card.getLore());
        assertTrue(card.hasPersona(Persona.JYN));
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
            add(Keyword.SPY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("vault"));
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        return scn;
    }

    private int DestiniesWithStardustOn(String bearer) {
        var scn = Start();
        var dunes = scn.GetLSCard("dunes");
        scn.MoveCardsToLocation(dunes, scn.GetLSCard("jyn"), scn.GetLSCard("han"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard(bearer), scn.GetLSCard("stardust"));
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        scn.LSInitiateBattle(dunes);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void JynErsoHeroicRebelAddsBattleDestinyWhileStardustOnYourSpy() {
        //test1: on Data Vault; test2: on Jyn; test3: on your spy elsewhere
        int normal = DestiniesWithStardustOn("vault"); //test1
        assertEquals(normal + 1, DestiniesWithStardustOn("jyn")); //test2
        assertEquals(normal + 1, DestiniesWithStardustOn("leia")); //test3
    }

    private int Drain(String bearer, boolean battleground) {
        var scn = Start();
        var site = battleground ? scn.GetLSCard("dunes") : scn.GetDSCard("plains");
        scn.MoveCardsToLocation(site, scn.GetLSCard("jyn"), scn.GetLSCard("leia"));
        scn.AttachCardsTo(scn.GetLSCard(bearer), scn.GetLSCard("stardust"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return (int) scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, VirtualTableScenario.LS);
    }

    @Test
    public void JynErsoHeroicRebelForceDrainIsPlusOneWhileStardustOnHerAtBattleground() {
        //test1: on Jyn at a battleground; test2: on another spy; test3: at a non-battleground
        assertEquals(Drain("vault", true) + 1, Drain("jyn", true)); //test1
        assertEquals(Drain("vault", true), Drain("leia", true)); //test2
        assertEquals(Drain("vault", false), Drain("jyn", false)); //test3
    }

    private boolean MayBeChoked(String bearer, String target, String targetSite) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("jyn"));
        scn.MoveCardsToLocation(targetSite.equals("dunes") ? scn.GetLSCard("dunes") : scn.GetLSStartingLocation(), scn.GetLSCard(target), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard(bearer), scn.GetLSCard("stardust"));
        return Filters.canBeTargetedBy(scn.GetDSCard("choke"), TargetingReason.TO_BE_CHOKED).accepts(scn.game(), scn.GetLSCard(target));
    }

    @Test
    public void JynErsoHeroicRebelKeepsRebelSpiesHereFromBeingChoked() {
        //test1: a Rebel spy here, and Jyn; test2: no spy; test3: elsewhere; test4: Stardust not on Jyn
        assertFalse(MayBeChoked("jyn", "leia", "dunes")); //test1
        assertFalse(MayBeChoked("jyn", "jyn", "dunes"));
        assertTrue(MayBeChoked("jyn", "luke", "dunes")); //test2
        assertTrue(MayBeChoked("jyn", "leia", "walkway")); //test3
        assertTrue(MayBeChoked("leia", "leia", "dunes")); //test4
    }

    private int DarkForceLostWhenLost(String lost) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetLSCard("jyn"), scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.CONTROL);
        int before = scn.GetDSLifeForceRemaining();
        scn.DSExecuteAdHocEffect(scn.GetDSCard("vader"), new LoseCardFromTableEffect(new TopLevelGameTextAction(scn.GetDSCard("vader"), 1), scn.GetLSCard(lost)));
        for (int i = 0; i < 8 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard(lost));
        return before - scn.GetDSLifeForceRemaining();
    }

    @Test
    public void JynErsoHeroicRebelMakesOpponentLoseForceWhenLost() {
        assertEquals(1, DarkForceLostWhenLost("jyn"));
        assertEquals(0, DarkForceLostWhenLost("leia"));
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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
