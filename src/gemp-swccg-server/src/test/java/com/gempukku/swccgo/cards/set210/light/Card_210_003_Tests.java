package com.gempukku.swccgo.cards.set210.light;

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

public class Card_210_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saber", "210_3");
                    put("luke", "1_19");
                    put("rey", "204_9"); // Rey
                    put("anakin", "216_21"); // Anakin Skywalker, Jedi Knight
                    put("han", "1_11");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // (defense value 6)
                    put("storm", "1_194");
                    put("bantha", "1_307");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AnakinsLightsaberStatsAreCorrect() {
        /**
         * Title: Anakin's Lightsaber
         * Side: Light
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Icons: Weapon, Episode I, Episode Vii, Hoth, Virtual Set 10
         * Keywords: Lightsaber
         * Persona: Anakins Lightsaber
         * Set: Virtual Set 10
         * Lore: Constructed by Anakin Skywalker. Kept by Obi-Wan Kenobi until given to Luke.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("saber").getBlueprint();

        assertEquals("Anakin's Lightsaber", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals("Constructed by Anakin Skywalker. Kept by Obi-Wan Kenobi until given to Luke.", card.getLore());
        assertTrue(card.hasPersona(Persona.ANAKINS_LIGHTSABER));
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
            add(Icon.EPISODE_VII);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void AnakinsLightsaberDeploysOnlyOnAnakinLukeOrRey() {
        for (String name : List.of("luke", "rey", "anakin", "han", "obiwan")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(name));
            scn.MoveCardsToHand(scn.GetLSCard("saber"));
            LSReady(scn, 4);
            assertEquals(!name.equals("han") && !name.equals("obiwan"), scn.LSDeployAvailable(scn.GetLSCard("saber")));
        }
    }

    private VirtualTableScenario Drain(String at) {
        var scn = Start();
        scn.MoveCardsToLocation(at.equals("here") ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void AnakinsLightsaberMayAddOneToForceDrainWherePresent() {
        assertEquals(LostToDrain(false) + 1, LostToDrain(true));
    }

    private int LostToDrain(boolean add) {
        var scn = Drain("here");
        int lost = scn.GetDSLostPileCount();
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "Add 1");
        if (add) scn.LSUseCardAction(scn.GetLSCard("saber"), "Add 1");
        else scn.LSPass();
        Settle(scn);
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void AnakinsLightsaberDoesNotAddToForceDrainElsewhere() {
        var scn = Drain("elsewhere");
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "Add 1", scn::AwaitingDSControlPhaseActions));
    }

    private VirtualTableScenario Swing(int first, int second) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(second);
        scn.PrepareLSDestiny(first);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        Pick(scn, VirtualTableScenario.LS, scn.GetDSCard("vader"));
        Settle(scn);
        return scn;
    }

    @Test
    public void AnakinsLightsaberHitsForFreeIfTotalOfTwoDestinyExceedsDefenseValue() {
        //test1: 3 + 4 exceeds 6; test2: forfeit = 0; test3: 3 + 3 does not exceed 6
        var scn = Swing(3, 4);
        assertTrue(scn.GetDSCard("vader").isHit()); //test1
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader"))); //test2
        scn = Swing(3, 3);
        assertFalse(scn.GetDSCard("vader").isHit()); //test3
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader")));
    }

    @Test
    public void AnakinsLightsaberDoesNotTargetVehicle() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("storm"), scn.GetDSCard("bantha"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        for (int i = 0; i < 6 && !mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("storm")) && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("Fire"); i++) Step(scn);
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("bantha")));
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

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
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
