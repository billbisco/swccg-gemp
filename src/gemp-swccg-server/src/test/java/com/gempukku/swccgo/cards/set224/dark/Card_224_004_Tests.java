package com.gempukku.swccgo.cards.set224.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_224_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi (a Jedi)
                }},
                new HashMap<>() {{
                    put("plagueis", "224_4");
                    put("vader", "1_168"); // (Dark Jedi)
                    put("sidious", "14_78"); // Darth Sidious
                    put("storm", "1_194");
                    put("gunray", "14_81"); // Nute Gunray, Neimoidian Viceroy ("Trade Federation" in lore)
                    put("haven", "1_290"); // Tatooine: Cantina (not [Episode I])
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DarthPlagueisStatsAreCorrect() {
        /**
         * Title: Darth Plagueis
         * Side: Dark
         * Type: Dark Jedi Master
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 3
         * Ability: 7
         * Forfeit: 9
         * Icons: Dark Jedi Master, Episode I, Warrior, Virtual Set 24
         * Keywords: Leader
         * Species: Muun
         * Set: Virtual Set 24
         * Lore: Muun leader. Trade Federation.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("plagueis").getBlueprint();

        assertEquals("Darth Plagueis", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals("Muun leader. Trade Federation.", card.getLore());
        assertEquals(Species.MUUN, card.getSpecies());
        assertEquals(ExpansionSet.SET_24, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_JEDI_MASTER);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_24);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario DrawPlagueisForBattleDestiny() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("ben"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("plagueis"));
        scn.DSChooseYes();
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("plagueis"), "destiny +6");
        return scn;
    }

    private void FinishDraw(VirtualTableScenario scn) {
        for (int i = 0; i < 12 && scn.GetDSTotalDestiny() == 0; i++) Step(scn);
    }

    @Test
    public void DarthPlagueisDrawnForDestinyMayBePlacedOutOfPlayForPlusSix() {
        var scn = DrawPlagueisForBattleDestiny();
        scn.DSUseCardAction(scn.GetDSCard("plagueis"), "destiny +6");
        FinishDraw(scn);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("plagueis"));
        assertEquals(1 + 6 + 1, scn.GetDSTotalDestiny()); //Vader adds 1
    }

    @Test
    public void DarthPlagueisDrawnForDestinyMayStayInPlay() {
        var scn = DrawPlagueisForBattleDestiny();
        scn.DSPass();
        FinishDraw(scn);
        assertEquals(1 + 1, scn.GetDSTotalDestiny());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("plagueis"));
    }

    @Test
    public void DarthPlagueisMakesOtherDarkJediExceptSidiousLost() {
        //test1: Vader anywhere; test2: not Sidious, not a Jedi, not another character
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("sidious"), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"));
        scn.MoveCardsToDSHand(scn.GetDSCard("plagueis"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("plagueis"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("vader")); //test1
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("sidious"), scn.GetDSCard("storm")); //test2
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"), scn.GetDSCard("plagueis"));
    }

    private int CostOfGunray(boolean alone, boolean episodeOne) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("haven"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("plagueis"));
        if (!alone) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.MoveCardsToDSHand(scn.GetDSCard("gunray"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("gunray"));
        scn.DSChooseCard(episodeOne ? scn.GetDSStartingLocation() : scn.GetDSCard("haven"));
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void DarthPlagueisWhileAloneMakesTradeFederationCharactersDeployMinusOneToEpisodeILocations() {
        assertEquals(2, CostOfGunray(true, true));
        assertEquals(3, CostOfGunray(true, false));
        assertEquals(3, CostOfGunray(false, true));
    }

    @Test
    public void DarthPlagueisDoesNotReduceCostOfOtherCharacters() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("plagueis"));
        scn.MoveCardsToDSHand(scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("storm"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void DarthPlagueisIsImmuneToAttrition() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("plagueis"));
        assertTrue(AttritionImmunity(scn, scn.GetDSCard("plagueis")) > 50);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
