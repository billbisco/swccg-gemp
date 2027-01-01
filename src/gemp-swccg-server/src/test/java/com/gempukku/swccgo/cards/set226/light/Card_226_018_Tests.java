package com.gempukku.swccgo.cards.set226.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("beq", "226_18");
                    put("grogu", "216_29");
                    put("padawan", "11_6"); // Obi-Wan Kenobi, Padawan Learner
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("quigonSaber", "13_40"); // Qui-Gon's Lightsaber
                    put("jediSaber", "1_155"); // Jedi Lightsaber
                    put("blaster", "1_152");
                    put("xwing", "1_146");
                    put("tibrin", "6_87");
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
    public void KelleranBeqStatsAreCorrect() {
        /**
         * Title: Kelleran Beq
         * Side: Light
         * Type: Jedi Master, Republic
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 8
         * Power: 6
         * Ability: 7
         * Forfeit: 8
         * Icons: Jedi Master, Republic, Episode I, Pilot, Warrior, Virtual Set 26
         * Keywords: Jedi Survivor
         * Persona: Beq
         * Set: Virtual Set 26
         * Lore: Jedi survivor.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("beq").getBlueprint();

        assertEquals("Kelleran Beq", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Jedi survivor.", card.getLore());
        assertTrue(card.hasPersona(Persona.BEQ));
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_SURVIVOR);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void KelleranBeqAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("beq"));
        assertEquals(scn.GetLSCard("xwing").getBlueprint().getPower() + 2, scn.GetPower(scn.GetLSCard("xwing")), scn.epsilon);
    }

    private int BattleDestinyDrawsWith(String companion) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("beq"), scn.GetLSCard(companion), scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void KelleranBeqAddsOneBattleDestinyWithGroguOrPadawan() {
        assertEquals(2, BattleDestinyDrawsWith("grogu"));
        assertEquals(2, BattleDestinyDrawsWith("padawan"));
        assertEquals(1, BattleDestinyDrawsWith("han"));
    }

    @Test
    public void KelleranBeqMayCarryAnyLightsaber() {
        //test1: a lightsaber printed for someone else may deploy on Beq, but not on Luke; test2: he may use it
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("beq"), scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("quigonSaber"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("quigonSaber"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("beq"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("beq"), scn.GetLSCard("quigonSaber"))); //test1
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("quigonSaber"), "Fire")); //test2
    }

    @Test
    public void KelleranBeqDeploysLightsaberFromLostPileOncePerGame() {
        //test1: only during your deploy phase; test2: a lightsaber, not a blaster; test3: once per game
        var scn = Start();
        var beq = scn.GetLSCard("beq");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), beq);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("quigonSaber"), scn.GetLSCard("jediSaber"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(beq, "Deploy lightsaber")); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(beq, "Deploy lightsaber from Lost Pile");
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("jediSaber"))); //test2
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("blaster")));
        scn.LSChooseCard(scn.GetLSCard("quigonSaber"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(beq, scn.GetLSCard("quigonSaber")));
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(beq, "Deploy lightsaber")); //test3
    }

    @Test
    public void KelleranBeqAddsDefenseValueToYourOtherCharactersForEachLightsaberOnHim() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("beq"), scn.GetLSCard("han"), scn.GetDSCard("vader"));
        int beq = scn.GetDefense(scn.GetLSCard("beq"));
        int han = scn.GetDefense(scn.GetLSCard("han"));
        int vader = scn.GetDefense(scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("beq"), scn.GetLSCard("jediSaber"));
        assertEquals(han + 1, scn.GetDefense(scn.GetLSCard("han")));
        scn.AttachCardsTo(scn.GetLSCard("beq"), scn.GetLSCard("quigonSaber"), scn.GetLSCard("blaster"));
        assertEquals(han + 2, scn.GetDefense(scn.GetLSCard("han")));
        assertEquals(beq, scn.GetDefense(scn.GetLSCard("beq")));
        assertEquals(vader, scn.GetDefense(scn.GetDSCard("vader")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        assertEquals(han, scn.GetDefense(scn.GetLSCard("han")));
    }

    @Test
    public void KelleranBeqIsImmuneToAttritionLessThanSix() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("beq"));
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("beq")), scn.epsilon);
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
