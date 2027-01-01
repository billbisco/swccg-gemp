package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_172_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("guns", "601_172");
                    put("bay", "12_82"); // Naboo: Theed Palace Docking Bay (interior)
                    put("courtyard", "12_81"); // Naboo: Theed Palace Courtyard (exterior)
                    put("throne", "12_83"); // Naboo: Theed Palace Throne Room
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("trooper", "1_28");
                    put("card1", "1_72");
                    put("card2", "1_75");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("destroyer", "1_302");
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
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Theed Palace, Episode I, Legacy Block 6
         * Set: Virtual Block 6
         * Lore: Modified S-5 security blasters can be used for a wide array of purposes.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("guns").getBlueprint();

        assertEquals("Ascension Guns", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Modified S-5 security blasters can be used for a wide array of purposes.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_6);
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
        scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("leia"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("guns"));
        return scn;
    }

    private void Relocate(String from, String to, boolean yourTurn) {
        var scn = AtTheed(from);
        if (yourTurn) {
            scn.SkipToLSTurn(Phase.MOVE);
        } else {
            scn.SkipToPhase(Phase.MOVE);
            scn.DSPass();
        }
        assertTrue(scn.AwaitingLSMovePhaseActions());
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("guns"), "Relocate characters");
        scn.LSChooseCard(scn.GetLSCard(from));
        scn.LSChooseCard(scn.GetLSCard(to));
        assertEquals(3, scn.LSGetChoiceMax());
        scn.LSChooseCards(scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("leia"));
        for (int i = 0; i < 20 && scn.GetLSCard("guns").getZone() != Zone.TOP_OF_LOST_PILE; i++) Step(scn);
        assertAtLocation(scn.GetLSCard(to), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("leia"));
        assertAtLocation(scn.GetLSCard(from), scn.GetLSCard("trooper"));
        assertEquals(lost + 2 + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void AscensionGunsRelocatesUpToThreeCharactersToThroneRoomForTwoLostForce() {
        Relocate("bay", "throne", true);
    }

    @Test
    public void AscensionGunsRelocatesCharactersFromThroneRoomToInteriorTheedPalaceSite() {
        Relocate("throne", "bay", true);
    }

    @Test
    public void AscensionGunsRelocatesInOpponentsMovePhaseToo() {
        Relocate("bay", "throne", false);
    }

    @Test
    public void AscensionGunsMayNotRelocateFromExteriorSiteOrInAnotherPhase() {
        //test1: exterior site; test2: control phase
        var scn = AtTheed("courtyard");
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("guns"), "Relocate")); //test1
        scn = AtTheed("bay");
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("guns"), "Relocate")); //test2
    }

    @Test
    public void AscensionGunsPeeksAtTopTwoCardsAndTakesOneIfOpponentOccupiesYourSite() {
        //test1: one of two cards into hand; test2: Used
        var scn = AtTheed("bay");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("card1"));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("card2"));
        scn.LSPlayCard(scn.GetLSCard("guns"), "Peek");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetLSCard("card1"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("card1")); //test1
        assertEquals(Zone.TOP_OF_RESERVE_DECK, scn.GetLSCard("card2").getZone());
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetLSCard("guns").getZone()); //test2
    }

    @Test
    public void AscensionGunsMayNotPeekIfOpponentOccupiesOnlyTheirOwnSiteOrYourSystem() {
        var scn = AtTheed("bay");
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("guns")));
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
}
