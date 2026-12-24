package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_073_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("control", "221_73");
                    put("objective", "12_88"); // Plead My Case To The Senate ([Episode I] Objective)
                    put("otherObjective", "111_4"); // Massassi Base Operations
                    put("panaka", "12_2"); // Captain Panaka (ability 3)
                    put("pilot", "12_19"); // Naboo Fighter Pilot (not unique)
                    put("padawan", "11_6"); // Obi-Wan Kenobi, Padawan Learner (ability 5)
                    put("luke", "1_19");
                    put("cody", "200_6"); // Commander Cody (clone)
                    put("naboo", "12_94"); // Naboo Blaster Rifle ([Episode I] weapon)
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("dofine", "12_103"); // Daultay Dofine (Republic character of ability 3)
                    put("enforcer", "208_30"); // Darth Vader, Emperor's Enforcer
                    put("vader", "1_168");
                    put("alterDS", "1_234");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SecurityControlStatsAreCorrect() {
        /**
         * Title: Security Control
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Coruscant, Episode I, Virtual Set 21
         * Set: Virtual Set 21
         * Lore: Actions borne of the love for one's planet can heavily outweigh those generated from simple battle orders.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("control").getBlueprint();

        assertEquals("Security Control", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Actions borne of the love for one's planet can heavily outweigh those generated from simple battle orders.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(String objective, boolean effectOnTable) {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetLSCard("objective"));
        scn.MoveOutOfPlay(scn.GetLSCard("otherObjective"));
        scn.StartGame();
        if (objective != null) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard(objective));
            scn.GetLSCard(objective).setObjectiveDeploymentComplete(true);
        }
        if (effectOnTable) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("control"));
        return scn;
    }

    @Test
    public void SecurityControlDeploysOnlyWithYourEpisodeIObjectiveOnTable() {
        for (String objective : new String[]{"objective", "otherObjective", null}) {
            var scn = Start(objective, false);
            scn.MoveCardsToLSHand(scn.GetLSCard("control"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            assertEquals("objective".equals(objective), scn.LSDeployAvailable(scn.GetLSCard("control")));
        }
    }

    @Test
    public void SecurityControlAddsForfeitToYourWeakRepublicCharacters() {
        var scn = Start(null, true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("panaka"), scn.GetLSCard("pilot"), scn.GetLSCard("padawan"), scn.GetLSCard("luke"), scn.GetDSCard("dofine"));
        for (String name : List.of("panaka", "pilot")) assertEquals(scn.GetLSCard(name).getBlueprint().getForfeit() + 1, scn.GetForfeit(scn.GetLSCard(name)), scn.epsilon);
        for (String name : List.of("padawan", "luke")) assertEquals(scn.GetLSCard(name).getBlueprint().getForfeit(), scn.GetForfeit(scn.GetLSCard(name)), scn.epsilon);
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("dofine")));
    }

    /** Dark Side's Vader tries to cancel the character's game text. */
    private boolean TextCanceled(boolean effectOnTable, String target) {
        var scn = Start(null, effectOnTable);
        var vader = scn.GetDSCard("enforcer");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, scn.GetLSCard(target));
        scn.SkipToPhase(Phase.DEPLOY);
        if (!scn.DSCardActionAvailable(vader, "Cancel")) return false;
        scn.DSUseCardAction(vader, "Cancel");
        for (int i = 0; i < 8 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard(target))) scn.DSChooseCard(scn.GetLSCard(target));
            else Step(scn);
        }
        return scn.GetLSCard(target).isGameTextCanceled();
    }

    @Test
    public void SecurityControlStopsGameTextOfYourClonesBeingCanceled() {
        assertFalse(TextCanceled(true, "cody"));
        assertTrue(TextCanceled(true, "panaka"));
        assertTrue(TextCanceled(false, "cody"));
    }

    @Test
    public void SecurityControlDeploysEpisodeIWeaponOnYourCharacterAtSiteOncePerTurn() {
        //test1: an [Episode I] weapon only; test2: once per turn; test3: again next turn
        var scn = Start(null, true);
        var control = scn.GetLSCard("control");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("panaka"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("naboo"), scn.GetLSCard("blaster"));
        scn.LSUseCardAction(control, "Deploy a weapon");
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("blaster"))); //test1
        for (int i = 0; i < 8 && !scn.IsAttachedTo(scn.GetLSCard("panaka"), scn.GetLSCard("naboo")); i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("naboo"))) scn.LSChooseCard(scn.GetLSCard("naboo"));
            else if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("panaka"))) scn.LSChooseCard(scn.GetLSCard("panaka"));
            else Step(scn);
        }
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("panaka"), scn.GetLSCard("naboo")));
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(control, "Deploy a weapon")); //test2
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(control, "Deploy a weapon")); //test3
    }

    @Test
    public void SecurityControlNeedsYourCharacterPresentAtSiteToDeployWeapon() {
        var scn = Start(null, true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("control"), "Deploy a weapon"));
    }

    @Test
    public void SecurityControlIsImmuneToAlter() {
        var scn = Start(null, true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alterDS"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alterDS")));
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
}
