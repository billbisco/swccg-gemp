package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("combo", "217_28");
                    put("panaka", "12_2"); // Captain Panaka (unique, ability 3, leader)
                    put("jarjar", "11_4"); // Jar Jar Binks (unique Gungan)
                    put("gungan", "12_7"); // Gungan Warrior (not unique)
                    put("padawan", "11_6"); // Obi-Wan Kenobi, Padawan Learner (ability 5)
                    put("luke", "1_19");
                    put("ellberger", "14_21"); // Officer Ellberger (no leader)
                    put("nabrun", "1_97"); // Nabrun Leids
                    put("plains", "12_79"); // Naboo: Battle Plains ([Episode I] battleground, exterior)
                    put("eisley", "1_133"); // Tatooine: Mos Eisley (exterior battleground)
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                    put("dunes", "1_130");
                }},
                new HashMap<>() {{
                    put("dofine", "12_103"); // Daultay Dofine (Republic character of ability 3)
                    put("elis", "1_243"); // Elis Helrot
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("alterDS", "1_234");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AnotherPatheticLifeformSecurityControlStatsAreCorrect() {
        /**
         * Title: Another Pathetic Lifeform & Security Control
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Episode I, Virtual Set 17
         * Set: Virtual Set 17
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("combo").getBlueprint();

        assertEquals("Another Pathetic Lifeform & Security Control", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start(boolean effectOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        if (effectOnTable) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("combo"));
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        return scn;
    }

    private float ForfeitBonus(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.GetForfeit(card) - card.getBlueprint().getForfeit();
    }

    @Test
    public void AnotherPatheticLifeformSecurityControlAddsForfeitToYourUniqueWeakRepublicCharactersAndGungans() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("panaka"), scn.GetLSCard("jarjar"), scn.GetLSCard("gungan"),
                scn.GetLSCard("padawan"), scn.GetLSCard("luke"), scn.GetDSCard("dofine"));
        for (String name : List.of("panaka", "jarjar")) assertEquals(1, ForfeitBonus(scn, scn.GetLSCard(name)), scn.epsilon);
        for (String name : List.of("gungan", "padawan", "luke")) assertEquals(0, ForfeitBonus(scn, scn.GetLSCard(name)), scn.epsilon);
        assertEquals(0, ForfeitBonus(scn, scn.GetDSCard("dofine")), scn.epsilon);
    }

    /** Whether the transport Interrupt may be played with its owner's character at the site, in the given phase of the given player's turn. */
    private boolean MayPlay(boolean effectOnTable, boolean nabrun, boolean lightTurn, Phase phase, boolean exterior) {
        var scn = Start(effectOnTable);
        PhysicalCardImpl card = nabrun ? scn.GetLSCard("nabrun") : scn.GetDSCard("elis");
        PhysicalCardImpl rider = nabrun ? scn.GetLSCard("luke") : scn.GetDSCard("st1");
        String player = nabrun ? VirtualTableScenario.LS : VirtualTableScenario.DS;
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(exterior ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), rider);
        scn.MoveCardsToHand(card);
        if (lightTurn) scn.SkipToLSTurn(phase); else scn.SkipToPhase(phase);
        if (!player.equals(scn.GetDecidingPlayer())) scn.PlayerPass(scn.GetDecidingPlayer());
        return Offered(scn, player, card, "");
    }

    @Test
    public void AnotherPatheticLifeformSecurityControlLimitsNabrunLeidsAndElisHelrotToOwnersMovePhase() {
        for (boolean nabrun : new boolean[]{true, false}) {
            assertTrue(MayPlay(true, nabrun, nabrun, Phase.MOVE, true));
            assertFalse(MayPlay(true, nabrun, nabrun, Phase.CONTROL, true));
            assertFalse(MayPlay(true, nabrun, !nabrun, Phase.MOVE, true));
            assertTrue(MayPlay(false, nabrun, nabrun, Phase.CONTROL, true));
        }
    }

    @Test
    public void AnotherPatheticLifeformSecurityControlLimitsNabrunLeidsAndElisHelrotToExteriorSites() {
        for (boolean nabrun : new boolean[]{true, false}) {
            assertFalse(MayPlay(true, nabrun, nabrun, Phase.MOVE, false));
            assertTrue(MayPlay(false, nabrun, nabrun, Phase.MOVE, false));
        }
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("nabrun"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPlayCard(scn.GetLSCard("nabrun"));
        for (int i = 0; i < 6 && !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("eisley")); i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("luke"))) scn.LSChooseCard(scn.GetLSCard("luke"));
            else if (mayChoose(scn, VirtualTableScenario.LS, scn.GetDSStartingLocation())) scn.LSChooseCard(scn.GetDSStartingLocation());
            else Step(scn);
        }
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("eisley")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSStartingLocation()));
    }

    @Test
    public void AnotherPatheticLifeformSecurityControlDeploysDockingBayOncePerTurn() {
        var scn = Start(true);
        var combo = scn.GetLSCard("combo");
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("bay"), scn.GetLSCard("dunes"));
        scn.LSUseCardAction(combo, "Deploy docking bay");
        for (int i = 0; i < 8 && scn.GetLSCard("bay").getZone() != Zone.LOCATIONS; i++) {
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("dunes")));
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("bay"))) scn.LSChooseCard(scn.GetLSCard("bay"));
            else if (scn.LSGetCardChoiceCount() > 0) scn.LSChooseAnyCard();
            else Step(scn);
        }
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("bay"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(combo, "Deploy docking bay"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(combo, "Deploy docking bay"));
    }

    private boolean ActivateOffered(String character, String site, boolean lightTurn) {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard(character));
        if (lightTurn) scn.SkipToLSTurn(Phase.CONTROL);
        else {
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSPass();
        }
        return scn.LSCardActionAvailable(scn.GetLSCard("combo"), "Activate 1 Force");
    }

    @Test
    public void AnotherPatheticLifeformSecurityControlMayActivateForceDuringOpponentsTurn() {
        //test1: Jar Jar or your [Episode I] leader; test2: others; test3: not an [Episode I] battleground; test4: your own turn
        assertTrue(ActivateOffered("jarjar", "plains", false)); //test1
        assertTrue(ActivateOffered("panaka", "plains", false));
        assertFalse(ActivateOffered("ellberger", "plains", false)); //test2
        assertFalse(ActivateOffered("jarjar", "eisley", false)); //test3
        assertFalse(ActivateOffered("jarjar", "plains", true)); //test4
    }

    @Test
    public void AnotherPatheticLifeformSecurityControlActivatesOneForceOncePerTurn() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSCard("plains"), scn.GetLSCard("jarjar"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        int pile = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("combo"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(pile + 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("combo"), "Activate 1 Force"));
    }

    @Test
    public void AnotherPatheticLifeformSecurityControlIsImmuneToAlter() {
        var scn = Start(true);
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
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
