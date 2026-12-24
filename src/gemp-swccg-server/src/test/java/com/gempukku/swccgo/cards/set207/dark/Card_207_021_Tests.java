package com.gempukku.swccgo.cards.set207.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_207_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("wolfman", "1_30"); // Shistavanen Wolfman (alien)
                }},
                new HashMap<>() {{
                    put("thrawn", "207_21");
                    put("st1", "1_194");
                    put("motti", "1_164"); // Admiral Motti
                    put("trevagg", "1_176"); // Feltipern Trevagg (alien)
                    put("eisley", "1_295");
                    put("order", "9_92"); // Battle Deployment (Admiral's Order)
                    put("plains", "3_148"); // Hoth: Ice Plains (not a battleground)
                    put("destroyer", "1_302");
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GrandAdmiralThrawnStatsAreCorrect() {
        /**
         * Title: Grand Admiral Thrawn
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Ability: 4
         * Forfeit: 7
         * Icons: Imperial, Pilot, Warrior, Reflections Ii, Virtual Set 7
         * Keywords: Admiral, Leader
         * Persona: Thrawn
         * Set: Virtual Set 7
         * Lore: The last remaining Grand Admiral. Found legendary Katana fleet of missing Dreadnaughts. Military genius. Master of unorthodox tactics. Passionate collector of art. Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("thrawn").getBlueprint();

        assertEquals("Grand Admiral Thrawn", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("The last remaining Grand Admiral. Found legendary Katana fleet of missing Dreadnaughts. Military genius. Master of unorthodox tactics. Passionate collector of art. Leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.THRAWN));
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REFLECTIONS_II);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        return scn;
    }

    /** Light Side's character moves from Thrawn's site (or another) to Mos Eisley in its move phase. */
    private VirtualTableScenario Move(String mover, boolean fromThrawn) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(mover), scn.GetDSCard("st1"), scn.GetDSCard("trevagg"), scn.GetDSCard("motti"));
        scn.MoveCardsToLocation(fromThrawn ? site : scn.GetLSStartingLocation(), scn.GetDSCard("thrawn"));
        scn.SkipToLSTurn();
        scn.DSActivateForceCheat(5);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSMoveCard(scn.GetLSCard(mover), scn.GetDSCard("eisley"));
        return scn;
    }

    private boolean FollowOffered(VirtualTableScenario scn) {
        return OfferedUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("thrawn"), "follow", () -> scn.AwaitingDSMovePhaseActions() || scn.AwaitingLSMovePhaseActions());
    }

    private void Follow(VirtualTableScenario scn, String name) {
        scn.DSUseCardAction(scn.GetDSCard("thrawn"), "follow");
        scn.DSChooseCard(scn.GetDSCard(name));
        for (int i = 0; i < 10 && !scn.CardsAtLocation(scn.GetDSCard("eisley"), scn.GetDSCard(name)); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("eisley"))) scn.DSChooseCard(scn.GetDSCard("eisley"));
            else Step(scn);
        }
        assertAtLocation(scn.GetDSCard("eisley"), scn.GetDSCard(name));
    }

    @Test
    public void GrandAdmiralThrawnLetsYourImperialsPresentFollowRebel() {
        //test1: Imperials only; test2: more than one may follow
        var scn = Move("luke", true);
        assertTrue(FollowOffered(scn));
        scn.DSUseCardAction(scn.GetDSCard("thrawn"), "follow");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("st1"), scn.GetDSCard("motti"), scn.GetDSCard("thrawn")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trevagg"))); //test1
        scn = Move("luke", true);
        assertTrue(FollowOffered(scn));
        Follow(scn, "st1");
        assertTrue(FollowOffered(scn));
        Follow(scn, "motti"); //test2
    }

    @Test
    public void GrandAdmiralThrawnFollowsOnlyRebelThatMovedFromHere() {
        assertFalse(FollowOffered(Move("wolfman", true)));
        assertFalse(FollowOffered(Move("luke", false)));
    }

    private VirtualTableScenario StartAt(String place) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetDSCard(place), scn.GetDSCard("thrawn"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void GrandAdmiralThrawnAtBattlegroundSiteIsGeneralAndCancelsAdmiralsOrders() {
        for (String place : List.of("eisley", "plains")) {
            var scn = StartAt(place);
            assertEquals(place.equals("eisley"), scn.HasKeyword(scn.GetDSCard("thrawn"), Keyword.GENERAL));
            assertEquals(place.equals("eisley"), scn.GetDSCard("order").isGameTextCanceled());
        }
    }

    @Test
    public void GrandAdmiralThrawnAddsThreeToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("destroyer"));
        int power = scn.GetPower(scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("thrawn"));
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("destroyer")));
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
}
