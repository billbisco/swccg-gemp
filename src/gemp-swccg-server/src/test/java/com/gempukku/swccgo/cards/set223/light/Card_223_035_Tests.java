package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corran", "223_35");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("handblaster", "1_152");
                    put("saber", "1_155");
                    put("xwing", "1_146");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("vader", "1_168");
                    put("gun", "1_317");
                    put("vsaber", "1_324");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CorranHornJediStatsAreCorrect() {
        /**
         * Title: Corran Horn, Jedi
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 5
         * Power: 4
         * Ability: 6
         * Forfeit: 6
         * Icons: Rebel, Pilot, Warrior, Virtual Set 23
         * Keywords: Rogue Squadron
         * Species: Corellian
         * Persona: Corran Horn
         * Set: Virtual Set 23
         * Lore: Corellian. Former counter-intelligence agent for CorSec (Corellian Security). Gifted tactician. One of Wedge Antilles' best pilots. Member of Rogue Squadron.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("corran").getBlueprint();

        assertEquals("Corran Horn, Jedi", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Corellian. Former counter-intelligence agent for CorSec (Corellian Security). Gifted tactician. One of Wedge Antilles' best pilots. Member of Rogue Squadron.", card.getLore());
        assertEquals(Species.CORELLIAN, card.getSpecies());
        assertTrue(card.hasPersona(Persona.CORRAN_HORN));
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void CorranHornJediAddsOneToManeuverOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("xwing"));
        assertEquals(4, scn.GetManeuver(scn.GetLSCard("xwing")));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("corran"));
        assertEquals(5, scn.GetManeuver(scn.GetLSCard("xwing")));
    }

    private VirtualTableScenario Battle(boolean corranHere, boolean blasterInHand) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(corranHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("corran"));
        if (blasterInHand) scn.MoveCardsToLSHand(scn.GetLSCard("handblaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("corran"), "Deploy blaster"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("blaster"), scn.GetLSCard("saber"));
        return scn;
    }

    private void DeployOnCorran(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 20 && card.getZone() != Zone.ATTACHED; i++) {
            assertTrue(!LSMayChoose(scn, "luke"));
            if (LSMayChoose(scn, "corran")) scn.LSChooseCard(scn.GetLSCard("corran"));
            else if (mayChoose(scn, VirtualTableScenario.LS, card)) scn.LSChooseCard(card);
            else Step(scn);
        }
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("corran"), card));
    }

    @Test
    public void CorranHornJediDeploysBlasterFromReserveDeckOnlyOnHimselfOncePerGameDuringBattle() {
        //test1: a blaster, on Corran, not free; test2: once per game
        var scn = Battle(true, false);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("corran"), "Deploy blaster from Reserve Deck");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "blaster"); i++) Step(scn);
        assertTrue(LSOnlySees(scn, "saber"));
        scn.LSChooseCard(scn.GetLSCard("blaster"));
        DeployOnCorran(scn, scn.GetLSCard("blaster")); //test1
        assertEquals(force - 1, scn.GetLSForcePileCount());
        Settle(scn);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("corran"), "Deploy blaster")); //test2
    }

    @Test
    public void CorranHornJediDeploysBlasterFromHandOnlyOnHimself() {
        var scn = Battle(true, true);
        scn.LSUseCardAction(scn.GetLSCard("corran"), "Deploy blaster from hand");
        DeployOnCorran(scn, scn.GetLSCard("handblaster"));
    }

    @Test
    public void CorranHornJediIsNotOfferedBlasterFromHandYouCannotAfford() {
        for (int force : new int[]{0, 1}) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("corran"), scn.GetDSCard("storm"));
            scn.MoveCardsToLSHand(scn.GetLSCard("handblaster"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DrainLSForcePileTo(0);
            scn.LSActivateForceCheat(force);
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
            for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
            scn.DSPass();
            assertEquals(force, scn.GetLSForcePileCount());
            assertEquals(force == 1, scn.LSCardActionAvailable(scn.GetLSCard("corran"), "Deploy blaster from hand"));
        }
    }

    @Test
    public void CorranHornJediDoesNotDeployBlasterDuringBattleWithoutHim() {
        var scn = Battle(false, true);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("corran"), "Deploy blaster"));
    }

    private VirtualTableScenario Shoot(boolean corranHere, boolean blaster) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(corranHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("corran"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), blaster ? scn.GetDSCard("gun") : scn.GetDSCard("vsaber"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(blaster ? scn.GetDSCard("gun") : scn.GetDSCard("vsaber"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void CorranHornJediMaySubtractOneFromBlasterWeaponDestinyAndBecomePowerPlusTwo() {
        //test1: destiny 5 - 1 misses defense value 4; test2: power +2
        var scn = Shoot(true, true);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("corran"), "Subtract 1");
        assertEquals(4, scn.GetPower(scn.GetLSCard("corran")));
        scn.LSUseCardAction(scn.GetLSCard("corran"), "Subtract 1");
        Settle(scn);
        assertFalse(scn.GetLSCard("luke").isHit()); //test1
        assertEquals(6, scn.GetPower(scn.GetLSCard("corran"))); //test2
    }

    @Test
    public void CorranHornJediDoesNotSubtractFromOtherWeaponDestinyOrInBattleWithoutHim() {
        assertFalse(SubtractOffered(Shoot(true, false)));
        assertFalse(SubtractOffered(Shoot(false, true)));
    }

    private boolean SubtractOffered(VirtualTableScenario scn) {
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("corran"), "Subtract 1", scn::AwaitingLSWeaponsSegmentActions);
    }

    @Test
    public void CorranHornJediImmuneToAttritionLessThanFive() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("corran"));
        assertEquals(5, AttritionImmunity(scn, scn.GetLSCard("corran")), scn.epsilon);
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
