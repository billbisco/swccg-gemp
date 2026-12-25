package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("grogu", "216_29");
                    put("infantry", "216_30"); // Heavy Infantry Mandalorian
                    put("luke", "1_19");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("charge", "1_274"); // Trooper Charge
                    put("sacrifice", "209_48"); // Lana Dobreed & Sacrifice (only "Cancel Disarmed" is immune to Sense)
                    put("immune", "7_259"); // its Used function is immune to Sense
                    put("corridor", "1_286"); // Death Star: Level 4 Military Corridor
                    put("st1", "1_194");
                    put("vader", "1_168");
                    put("mandalorianDS", "217_10"); // Gar Saxon (Mandalorian)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GroguStatsAreCorrect() {
        /**
         * Title: Grogu
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 2
         * Ability: 4
         * Forfeit: 4
         * Icons: Alien, Virtual Set 16
         * Persona: Grogu
         * Set: Virtual Set 16
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("grogu").getBlueprint();

        assertEquals("Grogu", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.GROGU));
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario StartBattle(boolean groguInBattle, String interrupt) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        if ("immune".equals(interrupt)) {
            site = scn.GetDSCard("corridor");
            scn.MoveLocationToTable(site);
        }
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("infantry"), scn.GetDSCard("vader"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.MoveCardsToLocation(groguInBattle ? site : scn.GetLSStartingLocation(), scn.GetLSCard("grogu"));
        if (interrupt != null) scn.MoveCardsToDSHand(scn.GetDSCard(interrupt));
        scn.SkipToLSTurn();
        scn.DSActivateForceCheat(4);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        return scn;
    }

    private void PlayCharge(VirtualTableScenario scn) {
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("charge"), "");
        scn.DSPlayCard(scn.GetDSCard("charge"));
        if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("st1"))) scn.DSChooseCard(scn.GetDSCard("st1"));
    }

    @Test
    public void GroguMayCancelInterruptOncePerGameWhilePresentDuringBattle() {
        var scn = StartBattle(true, "charge");
        PlayCharge(scn);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("grogu"), "Cancel");
        int power = scn.GetPower(scn.GetDSCard("st1"));
        scn.LSUseCardAction(scn.GetLSCard("grogu"), "Cancel");
        for (int i = 0; i < 10 && !scn.GetDSLostPile().contains(scn.GetDSCard("charge")); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("charge"));
        assertEquals(power, scn.GetPower(scn.GetDSCard("st1")));
        scn.MoveCardsToDSHand(scn.GetDSCard("charge"));
        PlayCharge(scn);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("grogu"), "Cancel", () -> scn.GetDSLostPile().contains(scn.GetDSCard("charge"))));
    }

    @Test
    public void GroguMayNotCancelInterruptWhileNotInBattle() {
        var scn = StartBattle(false, "charge");
        PlayCharge(scn);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("grogu"), "Cancel", () -> scn.GetDSLostPile().contains(scn.GetDSCard("charge"))));
    }

    @Test
    public void GroguMayNotCancelInterruptImmuneToSense() {
        var scn = StartBattle(true, "immune");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("immune"), "Target a Rebel");
        scn.DSPlayCard(scn.GetDSCard("immune"), "Target a Rebel");
        if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("grogu"), "Cancel", () -> scn.GetDSUsedPile().contains(scn.GetDSCard("immune"))));
    }

    @Test
    public void GroguMayCancelFunctionOfInterruptThatIsNotTheOneImmuneToSense() {
        var scn = StartBattle(true, "sacrifice");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("blaster"), "Fire");
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("st1"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("sacrifice"), "Prevent forfeit");
        scn.DSPlayCard(scn.GetDSCard("sacrifice"), "Prevent forfeit");
        assertTrue(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("grogu"), "Cancel", () -> scn.GetDSUsedPile().contains(scn.GetDSCard("sacrifice"))));
    }

    /** Light Side's named character is lost during the battle; returns the scenario at that point. */
    private boolean SaveOffered(VirtualTableScenario scn, PhysicalCardImpl lost) {
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        MakeLost(scn, lost);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("grogu"), "in Used Pile",
                () -> scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void GroguMayPlaceYourJustLostMandalorianInUsedPile() {
        var scn = StartBattle(true, null);
        assertTrue(SaveOffered(scn, scn.GetLSCard("infantry")));
        scn.LSUseCardAction(scn.GetLSCard("grogu"), "in Used Pile");
        for (int i = 0; i < 10 && !scn.GetLSUsedPile().contains(scn.GetLSCard("infantry")); i++) Step(scn);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("infantry"));
    }

    @Test
    public void GroguMayPlaceForfeitedMandalorianInUsedPile() {
        var scn = StartBattle(true, null);
        for (int i = 0; i < 60 && !(scn.IsReachedDamageSegment() && mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("infantry"))); i++) Step(scn);
        scn.LSChooseCard(scn.GetLSCard("infantry"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("grogu"), "in Used Pile");
        scn.LSUseCardAction(scn.GetLSCard("grogu"), "in Used Pile");
        for (int i = 0; i < 10 && !scn.GetLSUsedPile().contains(scn.GetLSCard("infantry")); i++) Step(scn);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("infantry"));
    }

    @Test
    public void GroguSavesOnlyYourMandalorianWhilePresentDuringBattle() {
        //test1: not a Mandalorian; test2: Grogu not in the battle; test3: opponent's Mandalorian
        var scn = StartBattle(true, null);
        assertFalse(SaveOffered(scn, scn.GetLSCard("luke"))); //test1
        scn = StartBattle(false, null);
        assertFalse(SaveOffered(scn, scn.GetLSCard("infantry"))); //test2
        scn = StartBattle(true, null);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("mandalorianDS"));
        assertFalse(SaveOffered(scn, scn.GetDSCard("mandalorianDS"))); //test3
    }

    @Test
    public void GroguUsesOnlyOneOfHisTwoResponsesPerGame() {
        var scn = StartBattle(true, "charge");
        assertTrue(SaveOffered(scn, scn.GetLSCard("infantry")));
        scn.LSUseCardAction(scn.GetLSCard("grogu"), "in Used Pile");
        PlayCharge(scn);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("grogu"), "Cancel", () -> scn.GetDSLostPile().contains(scn.GetDSCard("charge"))));
    }

    @Test
    public void GroguImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("grogu"));
        assertEquals(3, ImmunityOf(scn, scn.GetLSCard("grogu")), scn.epsilon);
    }

    private float ImmunityOf(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void MakeLost(VirtualTableScenario scn, PhysicalCardImpl card) {
        String decider = scn.GetDecidingPlayer();
        scn.ExecuteAdHocEffect(decider, card, new LoseCardFromTableEffect(new TopLevelGameTextAction(card, decider, card.getCardId()), card));
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
