package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("han", "1_11"); // Han Solo (smuggler)
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("ig88", "601_8");
                    put("ig2000", "4_169"); // IG-2000 (immune to attrition < 3 if IG-88 piloting)
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tie", "1_304");
                    put("dantooine", "1_282"); // Dantooine
                    put("velken", "205_16"); // Velken Tezeri (smuggler)
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IG88RenegadeDroidStatsAreCorrect() {
        /**
         * Title: IG-88, Renegade Droid
         * Side: Dark
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Armor: 5
         * Forfeit: 5
         * Icons: Droid, Premium, Pilot, Warrior, Presence, Legacy Block 6
         * Keywords: Bounty Hunter
         * Persona: Ig88
         * Set: Virtual Block 6
         * Lore: Bounty hunter droid equipped with proprietary stealth technology. Archived several of its enhancement subroutines in favor of sophisticated tracking and capture programming.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("ig88").getBlueprint();

        assertEquals("IG-88, Renegade Droid", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Bounty hunter droid equipped with proprietary stealth technology. Archived several of its enhancement subroutines in favor of sophisticated tracking and capture programming.", card.getLore());
        assertTrue(card.hasPersona(Persona.IG88));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.PREMIUM);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.PRESENCE);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.ASSASSIN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Space(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(ship));
        return scn;
    }

    @Test
    public void IG88RenegadeDroidAddsPowerToWhatHePilots() {
        for (String ship : List.of("destroyer", "ig2000")) {
            var scn = Space(ship);
            float printed = scn.GetDSCard(ship).getBlueprint().getPower();
            scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("ig88"));
            assertEquals(printed + (ship.equals("ig2000") ? 3 : 2), scn.GetPower(scn.GetDSCard(ship)), scn.epsilon);
        }
    }

    private int Cost(String ship) {
        var scn = Space(ship);
        scn.MoveCardsToDSHand(scn.GetDSCard("ig88"));
        DSReady(scn, 6);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("ig88"));
        scn.DSChooseCard(scn.GetDSCard(ship));
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            if (scn.DSDecisionAvailable("pilot")) scn.DSDecided("0");
            else Step(scn);
        }
        assertTrue(scn.IsAboard(scn.GetDSCard(ship), scn.GetDSCard("ig88")));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void IG88RenegadeDroidDeploysMinusThreeAboardIG2000() {
        assertEquals(1, Cost("ig2000"));
        assertEquals(4, Cost("destroyer"));
    }

    private int BattleDestinies(String dark, String light) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ig88"), scn.GetLSCard(light));
        if (dark != null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(dark));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void IG88RenegadeDroidAddsBattleDestinyIfAloneOrWithSmuggler() {
        //test1: alone; test2: with a smuggler of either player; test3: neither
        assertEquals(1, BattleDestinies(null, "trooper")); //test1
        assertEquals(1, BattleDestinies("velken", "trooper")); //test2
        assertEquals(1, BattleDestinies("storm", "han"));
        assertEquals(0, BattleDestinies("storm", "trooper")); //test3
    }

    private VirtualTableScenario SpaceBattle(String ship) {
        var scn = Space(ship);
        scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("ig88"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("xwing"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("dantooine"));
        return scn;
    }

    private float ImmunityAfterDrawing(String ship, int destiny) {
        var scn = SpaceBattle(ship);
        assertEquals(ship.equals("ig2000") ? 3 : 0, AttritionImmunity(scn, scn.GetDSCard(ship)), 0.001);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("ig88"), "Draw destiny");
        for (int i = 0; i < 12 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        return AttritionImmunity(scn, scn.GetDSCard(ship));
    }

    @Test
    public void IG88RenegadeDroidMakesPilotedStarshipImmuneToAttritionLessThanDestiny() {
        assertEquals(5, ImmunityAfterDrawing("destroyer", 5), 0.001);
    }

    @Test
    public void IG88RenegadeDroidAddsDestinyUpToTwoToImmunityOfPilotedStarship() {
        //IG-2000 is immune to attrition < 3 with IG-88 piloting
        assertEquals(3 + 1, ImmunityAfterDrawing("ig2000", 1), 0.001);
        assertEquals(3 + 2, ImmunityAfterDrawing("ig2000", 4), 0.001);
    }

    @Test
    public void IG88RenegadeDroidDrawsThisDestinyOncePerBattle() {
        var scn = SpaceBattle("destroyer");
        scn.DSUseCardAction(scn.GetDSCard("ig88"), "Draw destiny");
        for (int i = 0; i < 12 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("ig88"), "Draw destiny"));
    }

    @Test
    public void IG88RenegadeDroidDrawsNoDestinyIfNotPilotingStarship() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ig88"), scn.GetLSCard("trooper"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("ig88"), "Draw destiny"));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
        else scn.PlayerPass(decider);
    }
}
