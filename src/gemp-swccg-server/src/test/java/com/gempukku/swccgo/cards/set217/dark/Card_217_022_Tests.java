package com.gempukku.swccgo.cards.set217.dark;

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

public class Card_217_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("obiwan", "1_21"); // (ability 6, defense value 6)
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("saber", "217_22");
                    put("user", "14_78"); // Darth Sidious ([Episode I])
                    put("other", "10_51"); // The Emperor (Sidious without [Episode I])
                    put("vader", "1_168");
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SidiousLightsaberStatsAreCorrect() {
        /**
         * Title: Sidious' Lightsaber
         * Side: Dark
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Weapon, Episode I, Virtual Set 17
         * Keywords: Lightsaber
         * Persona: Sidious Lightsaber
         * Set: Virtual Set 17
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("saber").getBlueprint();

        assertEquals("Sidious' Lightsaber", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.SIDIOUS_LIGHTSABER));
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_17);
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
    public void SidiousLightsaberDeploysOnlyOnEpisodeISidious() {
        for (String name : List.of("user", "other", "vader")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name));
            scn.MoveCardsToDSHand(scn.GetDSCard("saber"));
            DSReady(scn, 4);
            assertEquals(name.equals("user"), scn.DSDeployAvailable(scn.GetDSCard("saber")));
        }
    }

    private boolean ReactOffered(String name) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name), scn.GetLSCard("obiwan"));
        scn.MoveCardsToDSHand(scn.GetDSCard("saber"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        boolean offered = OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("saber"), "react", scn::AwaitingLSWeaponsSegmentActions);
        if (offered) {
            scn.DSUseCardAction(scn.GetDSCard("saber"), "react");
            for (int i = 0; i < 20 && scn.GetDSCard("saber").getZone() != Zone.ATTACHED; i++) {
                if (DSMayChoose(scn, "user")) scn.DSChooseCard(scn.GetDSCard("user"));
                else Step(scn);
            }
            assertTrue(scn.IsAttachedTo(scn.GetDSCard("user"), scn.GetDSCard("saber")));
        }
        return offered;
    }

    @Test
    public void SidiousLightsaberMayDeployOnSidiousAsReact() {
        assertTrue(ReactOffered("user"));
        assertFalse(ReactOffered("vader"));
    }

    private boolean MayFire(String user) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(user), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard(user), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("saber"), "Fire", scn::IsReachedPowerSegment);
    }

    @Test
    public void SidiousLightsaberMayBeUsedOnlyByCharacterItMayDeployOn() {
        assertTrue(MayFire("user"));
        assertFalse(MayFire("other"));
    }

    private int Drain(boolean present, boolean add) {
        var scn = Start();
        scn.MoveCardsToLocation(present ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("user"));
        scn.AttachCardsTo(scn.GetDSCard("user"), scn.GetDSCard("saber"));
        if (!present) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        assertEquals(present, OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("saber"), "Force drain", scn::AwaitingLSForceLossPayment));
        if (add) scn.DSUseCardAction(scn.GetDSCard("saber"), "Force drain");
        for (int i = 0; i < 20 && !scn.AwaitingLSForceLossPayment(); i++) Step(scn);
        return scn.GetForceDrainTotal();
    }

    @Test
    public void SidiousLightsaberMayAddOneToForceDrainWherePresent() {
        assertEquals(1, Drain(true, false));
        assertEquals(2, Drain(true, true));
        assertEquals(1, Drain(false, false));
    }

    private VirtualTableScenario Fire(int destiny) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("user"), scn.GetLSCard("obiwan"));
        scn.AttachCardsTo(scn.GetDSCard("user"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        scn.PrepareDSDestiny(3);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("obiwan"));
        Settle(scn);
        assertEquals(force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void SidiousLightsaberHitsForFreeIfTotalOfTwoDestinyIsMoreThanDefenseValue() {
        //test1: 4 + 3 against defense value 6, forfeit 0; test2: 3 + 3 does not hit
        var scn = Fire(4);
        assertTrue(scn.GetLSCard("obiwan").isHit()); //test1
        assertEquals(0, scn.GetForfeit(scn.GetLSCard("obiwan")));
        scn = Fire(3);
        assertFalse(scn.GetLSCard("obiwan").isHit()); //test2
        assertEquals(9, scn.GetForfeit(scn.GetLSCard("obiwan")));
    }

    private int DestinyWhenDrawn(boolean jedi) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("user"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), jedi ? scn.GetLSCard("obiwan") : scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("saber"));
        return BattleDestinyTotal(scn, VirtualTableScenario.DS);
    }

    @Test
    public void SidiousLightsaberIsDestinyPlusOneWhenDrawnForEachDarkJediOrJediOnTable() {
        assertEquals(1, DestinyWhenDrawn(false));
        assertEquals(2, DestinyWhenDrawn(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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

    private int BattleDestinyTotal(VirtualTableScenario scn, String player) {
        int best = 0;
        for (int i = 0; i < 60 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            Step(scn);
            if (scn.IsActiveBattle()) best = Math.max(best, player.equals(VirtualTableScenario.LS) ? scn.GetLSTotalDestiny() : scn.GetDSTotalDestiny());
        }
        return best;
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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
