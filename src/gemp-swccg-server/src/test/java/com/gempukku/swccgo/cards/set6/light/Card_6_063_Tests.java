package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_063_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("retort", "6_63");
                    put("fury", "5_36");
                    put("pursuit", "5_37");
                    put("han", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("fett", "5_91");
                    put("jabba", "6_109");
                    put("trooper", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CorellianRetortStatsAreCorrect() {
        /**
         * Title: Corellian Retort
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Jabbas Palace
         * Set: Jabba's Palace
         * Lore: 'Threepio, you tell that slimy piece of worm-ridden filth he'll get no such pleasure from us!'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("retort").getBlueprint();

        assertEquals("Corellian Retort", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'Threepio, you tell that slimy piece of worm-ridden filth he'll get no such pleasure from us!'", card.getLore());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void CorellianRetortTakesCaptiveFuryOrCaptivePursuitIntoHand() {
        var scn = Start();
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("fury"), scn.GetLSCard("pursuit"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("retort"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayUsedInterrupt(scn.GetLSCard("retort"));
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "pursuit"));
        assertTrue(LSOnlySees(scn, "luke"));
        scn.LSChooseCard(scn.GetLSCard("fury"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("fury"));
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("retort")));
    }

    private VirtualTableScenario Battle(String rebel, String opponent) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(rebel), scn.GetDSCard(opponent));
        scn.MoveCardsToLSHand(scn.GetLSCard("retort"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void CorellianRetortAddsBattleDestinyWhenHanFightsBountyHunterOrGangster() {
        //test1: Boba Fett, one; test2: Jabba, two; test3: Lost Interrupt
        var fett = Battle("han", "fett");
        int count = fett.GetLSBattleDestinyCount();
        fett.LSPlayCard(fett.GetLSCard("retort"), "Add one battle destiny");
        fett.PassAllResponses();
        assertEquals(count + 1, fett.GetLSBattleDestinyCount()); //test1
        assertTrue(fett.GetLSLostPile().contains(fett.GetLSCard("retort"))); //test3
        var jabba = Battle("han", "jabba");
        jabba.LSPlayCard(jabba.GetLSCard("retort"), "Add two battle destiny");
        jabba.PassAllResponses();
        assertEquals(count + 2, jabba.GetLSBattleDestinyCount()); //test2
    }

    @Test
    public void CorellianRetortNeedsHanAndBountyHunterOrGangster() {
        var noHan = Battle("luke", "fett");
        assertFalse(noHan.LSCardPlayAvailable(noHan.GetLSCard("retort"), "battle destiny"));
        var noHunter = Battle("han", "trooper");
        assertFalse(noHunter.LSCardPlayAvailable(noHunter.GetLSCard("retort"), "battle destiny"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
}
