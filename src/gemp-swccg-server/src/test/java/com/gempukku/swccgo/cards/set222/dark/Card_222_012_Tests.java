package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("rough", "10_26"); // This Place Can Be A Little Rough (back limits Dark Side at non-battlegrounds)
                }},
                new HashMap<>() {{
                    put("palpatine", "222_12");
                    put("warRoom", "1_287"); // Death Star: War Room (mobile, no Light Side Force icon)
                    put("ground", "3_148"); // Hoth: Ice Plains (not mobile, no Light Side Force icon)
                    put("back", "1_272"); // The Empire's Back
                    put("other", "1_264");
                    put("eisley", "1_295");
                    put("bike", "8_169"); // Speeder Bike
                    put("scout", "8_92");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PalpatineGalacticEmperorStatsAreCorrect() {
        /**
         * Title: Palpatine, Galactic Emperor
         * Side: Dark
         * Type: Dark Jedi Master, Imperial
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Deploy: 5
         * Power: 4
         * Ability: 7
         * Forfeit: 9
         * Icons: Dark Jedi Master, Imperial, Death Star Ii, Virtual Set 22
         * Keywords: Leader
         * Persona: Sidious
         * Set: Virtual Set 22
         * Lore: Since the debacle at Yavin, the Emperor places a premium on the security of his costly war machine. Leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("palpatine").getBlueprint();

        assertEquals("Palpatine, Galactic Emperor", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals("Since the debacle at Yavin, the Emperor places a premium on the security of his costly war machine. Leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.SIDIOUS));
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_JEDI_MASTER);
            add(Icon.IMPERIAL);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetLSCard("rough"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        return scn;
    }

    @Test
    public void PalpatineGalacticEmperorNeverDeploysToSiteOpponentOccupies() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("st1"));
        scn.MoveCardsToDSHand(scn.GetDSCard("palpatine"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("palpatine"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("eisley")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
    }

    private boolean MayMove(String mover, boolean opponentThere) {
        var scn = Start();
        var market = scn.GetDSStartingLocation();
        if (opponentThere) scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetLSCard("trooper"));
        if (mover.equals("bike")) {
            scn.MoveCardsToLocation(market, scn.GetDSCard("bike"));
            scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
            scn.BoardAsPassenger(scn.GetDSCard("bike"), scn.GetDSCard("palpatine"));
        } else scn.MoveCardsToLocation(market, scn.GetDSCard("palpatine"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.MOVE);
        if (!scn.DSCardActionAvailable(scn.GetDSCard(mover), "Move using landspeed")) return false;
        scn.DSUseCardAction(scn.GetDSCard(mover), "Move using landspeed");
        return scn.DSHasCardChoiceAvailable(scn.GetDSCard("eisley"));
    }

    @Test
    public void PalpatineGalacticEmperorNeverMovesToSiteOpponentOccupies() {
        assertTrue(MayMove("palpatine", false));
        assertFalse(MayMove("palpatine", true));
    }

    @Test
    public void PalpatineGalacticEmperorIsNeverCarriedToSiteOpponentOccupies() {
        assertTrue(MayMove("bike", false));
        assertFalse(MayMove("bike", true));
    }

    @Test
    public void PalpatineGalacticEmperorTakesTheEmpiresBackOncePerTurn() {
        var scn = Start();
        var palpatine = scn.GetDSCard("palpatine");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), palpatine);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("back"), scn.GetDSCard("other"));
        scn.DSUseCardAction(palpatine, "Take card into hand");
        scn.PassAllResponses();
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("other")));
        scn.DSChooseCard(scn.GetDSCard("back"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("back"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(palpatine, "Take card into hand"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(palpatine, "Take card into hand"));
    }

    private float Generation(VirtualTableScenario scn, String site) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSCard(site), VirtualTableScenario.DS);
    }

    @Test
    public void PalpatineGalacticEmperorStopsOpponentLimitingForceGenerationAtYourMobileSites() {
        //test1: your mobile site; test2: a site that is not mobile
        var scn = GetScenario();
        var rough = scn.GetLSCard("rough");
        scn.MoveOutOfPlay(rough);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("warRoom"));
        scn.MoveLocationToTable(scn.GetDSCard("ground"));
        assertEquals(2, Generation(scn, "warRoom"), scn.epsilon);
        assertEquals(2, Generation(scn, "ground"), scn.epsilon);
        scn.MoveCardsToLSSideOfTable(rough);
        rough.setObjectiveDeploymentComplete(true);
        scn.gameState().flipCard(scn.game(), rough, true);
        assertEquals(1, Generation(scn, "warRoom"), scn.epsilon);
        assertEquals(1, Generation(scn, "ground"), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("palpatine"));
        assertEquals(2, Generation(scn, "warRoom"), scn.epsilon); //test1
        assertEquals(1, Generation(scn, "ground"), scn.epsilon); //test2
    }

    @Test
    public void PalpatineGalacticEmperorIsImmuneToAttrition() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("palpatine"));
        assertTrue(FullyImmune(scn, scn.GetDSCard("palpatine")));
    }

    private boolean FullyImmune(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card) == Float.MAX_VALUE;
    }
}
