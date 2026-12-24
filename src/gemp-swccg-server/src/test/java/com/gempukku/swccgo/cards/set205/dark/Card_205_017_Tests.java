package com.gempukku.swccgo.cards.set205.dark;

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

public class Card_205_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nooo", "5_58"); // NOOOOOOOOOOOO!
                    put("alter", "1_71"); // Alter
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("father", "205_17");
                    put("lord", "9_113"); // Lord Vader ([Death Star II], deploy 8)
                    put("enforcer", "208_30"); // Darth Vader, Emperor's Enforcer
                    put("vader", "1_168"); // Darth Vader (not [Death Star II])
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("mara", "200_86"); // Mara Jade With Lightsaber
                    put("other", "1_314");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IAmYourFatherStatsAreCorrect() {
        /**
         * Title: I Am Your Father
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Icons: Effect, Cloud City, Virtual Set 5
         * Set: Virtual Set 5
         * Lore: 'Search your feelings, you know it to be true.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("father").getBlueprint();

        assertEquals("I Am Your Father", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals("'Search your feelings, you know it to be true.'", card.getLore());
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(String vader) {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("father"));
        if (vader != null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(vader));
        return scn;
    }

    @Test
    public void IAmYourFatherMakesDeathStarIIVaderDeploySix() {
        for (boolean effect : new boolean[]{true, false}) {
            var scn = effect ? Table(null) : Start();
            scn.MoveCardsToDSHand(scn.GetDSCard("lord"), scn.GetDSCard("vader"));
            assertEquals(effect ? 6 : 8, scn.GetDeployCost(scn.GetDSCard("lord")));
            assertEquals(6, scn.GetDeployCost(scn.GetDSCard("vader")));
        }
    }

    private VirtualTableScenario DeployPhase(boolean lost) {
        var scn = Table("vader");
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        if (lost) scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.DEPLOY);
        if (!lost) scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("saber"), scn.GetDSCard("other"));
        return scn;
    }

    @Test
    public void IAmYourFatherDeploysVadersLightsaberFromReserveDeckOncePerTurn() {
        var scn = DeployPhase(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("father"), "from Lost Pile"));
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("father"), "from Reserve Deck");
        assertTrue(DSMayChoose(scn, "saber"));
        assertTrue(DSOnlySees(scn, "other"));
        scn.DSChooseCard(scn.GetDSCard("saber"));
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetDSCard("saber")));
        assertEquals(lost, scn.GetDSLostPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("father"), "from"));
    }

    @Test
    public void IAmYourFatherLosesOneForceToDeployVadersLightsaberFromLostPile() {
        var scn = DeployPhase(true);
        int life = scn.GetDSLifeForceRemaining(), lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("father"), "from Lost Pile");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("saber"));
        if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetDSCard("saber")));
        assertEquals(lost, scn.GetDSLostPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("father"), "from"));
    }

    private int LossAfterSwing(String swinger, int destiny) {
        var scn = Table(swinger);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"), scn.GetLSCard("trooper"));
        if (swinger.equals("vader")) scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int life = scn.GetLSLifeForceRemaining();
        scn.DSUseCardAction(swinger.equals("vader") ? scn.GetDSCard("saber") : scn.GetDSCard("mara"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PrepareDSDestiny(destiny);
        scn.PrepareDSDestiny(destiny);
        for (int i = 0; i < 40 && !scn.LSDecisionAvailable("weapons segment action"); i++) Step(scn);
        assertEquals(destiny > 0, scn.GetLSCard("trooper").isHit());
        return life - scn.GetLSLifeForceRemaining();
    }

    @Test
    public void IAmYourFatherMakesOpponentLoseOneForceWhenLightsaberSwungByVaderHits() {
        assertEquals(1, LossAfterSwing("vader", 5));
        assertEquals(0, LossAfterSwing("vader", 0));
        assertEquals(0, LossAfterSwing("mara", 5));
    }

    @Test
    public void IAmYourFatherIsImmuneToAlterAndNoooo() {
        var scn = Table("vader");
        assertTrue(ImmuneTo(scn, scn.GetDSCard("father"), Title.NOOOOOOOOOOOO));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
