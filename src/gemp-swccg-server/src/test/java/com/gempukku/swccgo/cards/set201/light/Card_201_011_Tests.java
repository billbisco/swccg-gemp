package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("guns", "201_11");
                    put("bay", "12_82"); // Naboo: Theed Palace Docking Bay (interior)
                    put("courtyard", "12_81"); // Naboo: Theed Palace Courtyard (exterior)
                    put("throne", "12_83"); // Naboo: Theed Palace Throne Room
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("card1", "1_72");
                    put("card2", "1_75");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("sense", "1_267");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AscensionGunsStatsAreCorrect() {
        /**
         * Title: Ascension Guns
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Theed Palace, Episode I, Virtual Set 1
         * Set: Virtual Set 1
         * Lore: Modified S-5 security blasters can be used for a wide array of purposes.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("guns").getBlueprint();

        assertEquals("Ascension Guns", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Modified S-5 security blasters can be used for a wide array of purposes.", card.getLore());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario AtTheed(String site) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetLSCard("courtyard"));
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("guns"));
        return scn;
    }

    @Test
    public void AscensionGunsRelocatesCharactersToThroneRoomForOneForceEach() {
        //test1: two characters for 2 Force, the third stays; test2: Used
        var scn = AtTheed("bay");
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("guns"), "Relocate characters");
        scn.LSChooseCard(scn.GetLSCard("bay"));
        scn.LSChooseCards(scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("throne"), scn.GetLSCard("luke"), scn.GetLSCard("han")); //test1
        assertAtLocation(scn.GetLSCard("bay"), scn.GetLSCard("leia"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("guns").getZone()); //test2
    }

    @Test
    public void AscensionGunsRelocatesNoMoreCharactersThanForceAvailable() {
        var scn = AtTheed("bay");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(2);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("guns"), "Relocate characters");
        scn.LSChooseCard(scn.GetLSCard("bay"));
        assertEquals(2, scn.LSGetChoiceMax());
    }

    @Test
    public void AscensionGunsRelocatesOnlyInYourDeployPhaseFromInteriorTheedPalaceSiteWithForce() {
        //test1: not in the control phase; test2: not in opponent's deploy phase; test3: not from an exterior site; test4: not without Force
        var scn = AtTheed("bay");
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("guns"), "Relocate")); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("guns"), "Relocate")); //test1
        scn.DrainLSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("guns"), "Relocate")); //test4
        scn = AtTheed("courtyard");
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("guns"), "Relocate")); //test3
    }

    private boolean SenseMayBePlayed(String function) {
        var scn = AtTheed("bay");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("guns"), function);
        if (function.equals("Relocate")) {
            scn.LSChooseCard(scn.GetLSCard("bay"));
            scn.LSChooseCard(scn.GetLSCard("luke"));
        }
        for (int i = 0; i < 10 && scn.GetLSCard("guns").getZone() != Zone.TOP_OF_USED_PILE && !LSMayChoose(scn, "card1"); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("sense"), "")) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void AscensionGunsIsImmuneToSenseOnlyWhenRelocating() {
        assertFalse(SenseMayBePlayed("Relocate"));
        assertTrue(SenseMayBePlayed("Peek"));
    }

    @Test
    public void AscensionGunsPeeksAtTopTwoCardsAndTakesOneIfOpponentOccupiesYourLocation() {
        var scn = AtTheed("bay");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("card1"));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("card2"));
        int hand = scn.GetLSHandCount();
        scn.LSPlayCard(scn.GetLSCard("guns"), "Peek");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSCard("card1"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("card1"));
        assertEquals(hand, scn.GetLSHandCount());
        assertEquals(Zone.TOP_OF_RESERVE_DECK, scn.GetLSCard("card2").getZone());
    }

    @Test
    public void AscensionGunsMayNotPeekIfOpponentOccupiesOnlyTheirOwnLocation() {
        var scn = AtTheed("bay");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("guns")));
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
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
