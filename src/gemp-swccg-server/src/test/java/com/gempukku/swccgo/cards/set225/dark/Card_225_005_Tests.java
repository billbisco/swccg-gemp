package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "5_1"); // Captain Han Solo (may cancel an opponent's destiny)
                }},
                new HashMap<>() {{
                    put("sil", "225_5");
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("battleship", "12_184"); // Trade Federation Battleship
                    put("generators", "3_94"); // Deflector Shield Generators ([Hoth] device)
                    put("tanks", "1_203"); // Fusion Generator Supply Tanks
                    put("tie", "1_304");
                    put("dantooine", "1_282");
                    put("dofine", "12_103"); // Daultay Dofine ('Trade Federation' in lore)
                    put("storm", "1_194");
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SilUnchStatsAreCorrect() {
        /**
         * Title: Sil Unch
         * Side: Dark
         * Type: Republic
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Icons: Republic, Theed Palace, Episode I, Pilot, Virtual Set 25
         * Species: Neimoidian
         * Set: Virtual Set 25
         * Lore: Neimoidian Trade Federation Droid Control Ship officer. Specialized in battle droid control programming and interfaces. Does not enjoy being commanded by Daultay Dofine.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("sil").getBlueprint();

        assertEquals("Sil Unch", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Neimoidian Trade Federation Droid Control Ship officer. Specialized in battle droid control programming and interfaces. Does not enjoy being commanded by Daultay Dofine.", card.getLore());
        assertEquals(Species.NEIMOIDIAN, card.getSpecies());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Piloting(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(ship));
        scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("sil"));
        return scn;
    }

    @Test
    public void SilUnchAddsTwoToPowerOfAnythingHePilots() {
        var scn = Piloting("destroyer");
        assertEquals(8 + 2, scn.GetPower(scn.GetDSCard("destroyer")));
    }

    @Test
    public void SilUnchDeploysHothOrEpisodeIDeviceOnCapitalStarshipHePilotsOncePerGame() {
        //test1: only in your deploy phase; test2: only a [Hoth] or [Episode I] device; test3: on his starship; test4: once per game
        var scn = Piloting("destroyer");
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(5);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sil"), "device")); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("generators"), scn.GetDSCard("tanks"));
        scn.DSUseCardAction(scn.GetDSCard("sil"), "device");
        for (int i = 0; i < 10 && !DSMayChoose(scn, "generators"); i++) Step(scn);
        assertTrue(DSOnlySees(scn, "tanks")); //test2
        scn.DSChooseCard(scn.GetDSCard("generators"));
        for (int i = 0; i < 20 && scn.GetDSCard("generators").getZone() != Zone.ATTACHED; i++) {
            if (DSMayChoose(scn, "destroyer")) scn.DSChooseCard(scn.GetDSCard("destroyer"));
            else Step(scn);
        }
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("destroyer"), scn.GetDSCard("generators"))); //test3
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sil"), "device")); //test4
    }

    @Test
    public void SilUnchDoesNotDeployDeviceUnlessPilotingCapitalStarship() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("sil"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("sil"), "device"));
    }

    private boolean CancelOffered(String ship, String character) {
        var scn = Piloting(ship);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character), scn.GetDSCard("vader"), scn.GetLSCard("han"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        boolean offered = false;
        int drawn = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            offered |= Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("han"), "");
            Step(scn);
            if (scn.IsActiveBattle()) drawn = Math.max(drawn, scn.GetDSTotalDestiny());
        }
        assertTrue(drawn > 0);
        return offered;
    }

    @Test
    public void SilUnchPilotingTradeFederationCapitalStarshipStopsOpponentCancelingBattleDestinyWithTradeFederationCharacter() {
        //test1: prevented; test2: no such character there; test3: piloting another starship
        assertFalse(CancelOffered("battleship", "dofine")); //test1
        assertTrue(CancelOffered("battleship", "storm")); //test2
        assertTrue(CancelOffered("destroyer", "dofine")); //test3
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
