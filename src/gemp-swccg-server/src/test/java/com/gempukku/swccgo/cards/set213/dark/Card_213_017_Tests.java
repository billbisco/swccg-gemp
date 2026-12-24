package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_213_017_Tests {
    private static final StartingSetup DS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("collective", "213_32"); // Shadow Collective
                put("chambers", "213_23"); // Dathomir: Maul's Chambers
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("val", "213_43"); // Val (permanent [Set 13] blaster)
                }},
                new HashMap<>() {{
                    put("lawless", "213_17");
                    put("vos", "213_4"); // Dryden Vos (Crimson Dawn leader)
                    put("enforcer", "213_7"); // Hylobon Enforcer (Crimson Dawn, not a leader)
                    put("maul", "11_54"); // Darth Maul
                    put("st1", "1_194");
                    put("blaster", "213_34"); // Crimson Dawn Blaster ([Set 13])
                    put("oldBlaster", "1_312"); // Blaster Rifle
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, DS_START,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ALawlessTimeStatsAreCorrect() {
        /**
         * Title: A Lawless Time
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Virtual Set 13
         * Set: Virtual Set 13
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("lawless").getBlueprint();

        assertEquals("A Lawless Time", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ALawlessTimeLosesTwoForceToRetrieveCrimsonDawnLeader() {
        //test1: costs 2 Force; test2: a Crimson Dawn leader; test3: no other card
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("lawless"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vos"), scn.GetDSCard("enforcer"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(scn.GetDSCard("lawless"), "Retrieve");
        for (int i = 0; i < 20 && !DSMayChoose(scn, "vos") && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertTrue(DSMayChoose(scn, "vos"));
        assertTrue(DSOnlySees(scn, "enforcer")); //test3
        assertTrue(DSOnlySees(scn, "st1"));
        scn.DSChooseCard(scn.GetDSCard("vos"));
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("lawless").getZone());
        assertFalse(scn.GetDSCard("vos").getZone() == Zone.LOST_PILE || scn.GetDSCard("vos").getZone() == Zone.TOP_OF_LOST_PILE); //test2
        assertEquals(lost + 2 - 1, scn.GetDSLostPileCount()); //test1
    }

    private VirtualTableScenario Battle(String weapon) {
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard("luke"), scn.GetLSCard("val"));
        scn.AttachCardsTo(scn.GetDSCard("maul"), scn.GetDSCard(weapon));
        scn.MoveCardsToDSHand(scn.GetDSCard("lawless"));
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.BATTLE);
        return scn;
    }

    private boolean MayAddBattleDestinyAfterFiring(String weapon) {
        var scn = Battle(weapon);
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        for (int i = 0; i < 10 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        int draws = scn.GetDSBattleDestinyCount();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("lawless"), "Add one battle destiny"));
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard(weapon));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("lawless"), "Add one battle destiny")) {
                scn.DSPlayCard(scn.GetDSCard("lawless"), "Add one battle destiny");
                scn.PassAllResponses();
                assertEquals(draws + 1, scn.GetDSBattleDestinyCount());
                return true;
            }
            Step(scn);
        }
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return false;
    }

    @Test
    public void ALawlessTimeAddsBattleDestinyIfYouJustFiredSet13Blaster() {
        assertTrue(MayAddBattleDestinyAfterFiring("blaster"));
        assertFalse(MayAddBattleDestinyAfterFiring("oldBlaster"));
    }

    @Test
    public void ALawlessTimeAddsNoBattleDestinyIfOpponentFiredSet13Blaster() {
        var scn = Battle("blaster");
        scn.DSInitiateBattle(scn.GetLSStartingLocation());
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        scn.PrepareLSDestiny(0);
        scn.LSUseCardAction(scn.GetLSCard("val"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("maul"));
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("lawless"), "Add one battle destiny"));
            Step(scn);
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    private VirtualTableScenario ReadyToFlip(String character, String location, boolean opponentsTurn, Phase phase) {
        var scn = Start();
        var site = location.equals("chambers") ? scn.GetDSCard("chambers") : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        scn.MoveCardsToDSHand(scn.GetDSCard("lawless"));
        if (opponentsTurn) {
            scn.SkipToLSTurn(phase);
            scn.LSPass();
        } else {
            scn.SkipToPhase(phase);
        }
        assertFalse(scn.GetDSCard("collective").isFlipped());
        return scn;
    }

    private void Flips(String character, String location, boolean opponentsTurn, Phase phase) {
        var scn = ReadyToFlip(character, location, opponentsTurn, phase);
        scn.DSPlayCard(scn.GetDSCard("lawless"), "Flip");
        scn.DSChooseCard(scn.GetDSCard("collective"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("collective").isFlipped());
    }

    private void MayNotFlip(String character, String location, boolean opponentsTurn, Phase phase) {
        var scn = ReadyToFlip(character, location, opponentsTurn, phase);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("lawless"), "Flip"));
    }

    @Test
    public void ALawlessTimeFlipsShadowCollectiveInAnyControlPhaseIfMaulOrVosAtBattlegroundSite() {
        //test1: Vos or Maul in your control phase; test2: in opponent's control phase; test3: not another character
        //test4: not another phase; test5: not at a site that is no battleground
        Flips("vos", "battleground", false, Phase.CONTROL); //test1
        Flips("maul", "battleground", false, Phase.CONTROL);
        Flips("vos", "battleground", true, Phase.CONTROL); //test2
        MayNotFlip("enforcer", "battleground", false, Phase.CONTROL); //test3
        MayNotFlip("vos", "battleground", false, Phase.DEPLOY); //test4
        MayNotFlip("vos", "chambers", false, Phase.CONTROL); //test5
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
