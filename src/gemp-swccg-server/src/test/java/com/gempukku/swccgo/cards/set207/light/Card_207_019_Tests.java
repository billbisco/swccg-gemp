package com.gempukku.swccgo.cards.set207.light;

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

public class Card_207_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rifle", "207_19");
                    put("luke", "1_19");
                    put("owen", "1_22");
                    put("han", "1_11");
                    put("momaw", "1_20");
                    put("rey", "204_9");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("storm", "1_194");
                    put("ponda", "1_190");
                    put("jawa", "1_182");
                    put("garindan", "1_177");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LukesHuntingRifleStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rifle").getBlueprint();

        assertEquals("Luke's Hunting Rifle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Czerka 6-2Aug2. Extended barrel provides long-range targeting without expensive laser sight. Sturdy construction, but no match for a Tusken Raider's gaderffii stick.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RIFLE);
        }});
    }

    private VirtualTableScenario Table(String holder, String... dark) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(holder));
        for (String card : dark) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(card));
        return scn;
    }

    @Test
    public void LukesHuntingRifleDeploysOnYourAlienOrRebel() {
        //test1: a Rebel and an alien; test2: not a Resistance character; test3: not the opponent's alien
        var scn = Table("luke", "ponda");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("momaw"), scn.GetLSCard("rey"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rifle"));
        scn.SkipToLSTurn();
        LSReady(scn, 2);
        scn.LSDeployCard(scn.GetLSCard("rifle"));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("luke"))); //test1
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("momaw")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("rey"))); //test2
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("ponda"))); //test3
    }

    private VirtualTableScenario Fired(String holder, int destiny) {
        var scn = Table(holder, "vader", "storm");
        scn.AttachCardsTo(scn.GetLSCard(holder), scn.GetLSCard("rifle"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("rey"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureLSForcePile(0);
        scn.DrainLSForcePileTo(0);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("rifle"), "Fire");
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("vader"));
        Settle(scn);
        return scn;
    }

    @Test
    public void LukesHuntingRifleHitsForFreeIfDestinyPlusTwoExceedsDefenseValue() {
        //test1: 5 + 2 against 6, with no Force; test2: 4 + 2
        assertTrue(Fired("han", 5).GetDSCard("vader").isHit()); //test1
        assertFalse(Fired("han", 4).GetDSCard("vader").isHit()); //test2
    }

    @Test
    public void LukesHuntingRifleResetsForfeitAndRetrievesOneForceOnlyIfHitByLukeOrOwen() {
        //test1: Luke and Owen; test2: Han; test3: a miss
        for (String holder : List.of("luke", "owen")) {
            var scn = Fired(holder, 5);
            assertTrue(scn.GetDSCard("vader").isHit());
            assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader"))); //test1
            assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("rey")));
        }
        var scn = Fired("han", 5);
        assertTrue(scn.GetForfeit(scn.GetDSCard("vader")) > 0); //test2
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("rey").getZone());
        scn = Fired("luke", 4);
        assertTrue(scn.GetForfeit(scn.GetDSCard("vader")) > 0); //test3
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("rey").getZone());
    }

    private VirtualTableScenario MovePhase(boolean lightTurn, String... dark) {
        var scn = Table("han", dark);
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("rifle"));
        for (String card : dark) if (card.equals("garindan")) scn.MakeCardGoUndercover(scn.GetDSCard(card));
        if (lightTurn) scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.MOVE);
        if (!lightTurn) scn.DSPass();
        return scn;
    }

    @Test
    public void LukesHuntingRifleMayFireOnceDuringYourMovePhaseAtAJawaOrUndercoverSpy() {
        //test1: only the Jawa and the Undercover spy may be chosen; test2: once per move phase; test3: only during your own
        var scn = MovePhase(true, "jawa", "garindan", "storm");
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(scn.GetLSCard("rifle"), "Fire");
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("jawa"))); //test1
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("garindan")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetDSCard("storm")));
        scn.LSChooseCard(scn.GetDSCard("jawa"));
        Settle(scn);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("rifle"), "Fire")); //test2
        scn = MovePhase(false, "jawa", "garindan");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("rifle"), "Fire")); //test3
    }

    @Test
    public void LukesHuntingRifleMayNotFireDuringYourMovePhaseAtOtherCharacters() {
        var scn = MovePhase(true, "storm", "vader");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("rifle"), "Fire"));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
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

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
