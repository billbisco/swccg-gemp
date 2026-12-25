package com.gempukku.swccgo.cards.set601.light;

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

public class Card_601_173_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("worse", "1_90");
                    put("maris", "601_173");
                    put("saitorr", "601_58"); // Sai'torr Kal Fas
                    put("saber", "601_164"); // Elegant Lightsaber
                    put("blaster", "1_152");
                    put("obiwan", "1_21");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("galen", "601_81"); // Galen Marek, Starkiller
                    put("effect", "1250_22"); // a [Sidious] Effect
                    put("ortugg", "203_28"); // Ortugg (permanent weapon)
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MarisBroodFallenJediStatsAreCorrect() {
        /**
         * Title: Maris Brood, Fallen Jedi
         * Side: Light
         * Type: Republic
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 6
         * Power: 6
         * Ability: 6
         * Forfeit: 7
         * Icons: Republic, Warrior, Cloud City, Legacy Block 4
         * Keywords: Female
         * Set: Virtual Block 4
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("maris").getBlueprint();

        assertEquals("Maris Brood, Fallen Jedi", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void MarisBroodFallenJediHasTwoWarriorIcons() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("maris"));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("maris"), Icon.WARRIOR));
    }

    @Test
    public void MarisBroodFallenJediHasElegantLightsaberAsMatchingWeapon() {
        var scn = Start();
        var filter = scn.GetLSCard("maris").getBlueprint().getMatchingWeaponFilter();
        assertTrue(filter.accepts(scn.game(), scn.GetLSCard("saber")));
        assertFalse(filter.accepts(scn.game(), scn.GetLSCard("blaster")));
    }

    private VirtualTableScenario Searching(boolean saitorr) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("maris"), scn.GetLSCard("obiwan"));
        if (saitorr) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("saitorr"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("saber"));
        return scn;
    }

    @Test
    public void MarisBroodFallenJediLosesTwoForceToDeployElegantLightsaberOnHerIfSaitorrKalFasOnTable() {
        //test1: 2 Force lost; test2: only on her
        var scn = Searching(true);
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("maris"), "Elegant Lightsaber");
        for (int i = 0; i < 20 && scn.GetLSCard("saber").getZone() != Zone.ATTACHED; i++) {
            assertTrue(!LSMayChoose(scn, "obiwan"));
            if (LSMayChoose(scn, "saber")) scn.LSChooseCard(scn.GetLSCard("saber"));
            else if (LSMayChoose(scn, "maris")) scn.LSChooseCard(scn.GetLSCard("maris"));
            else Step(scn);
        }
        assertEquals(2, scn.GetLSLostPileCount() - lost); //test1
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("maris"), scn.GetLSCard("saber"))); //test2
    }

    @Test
    public void MarisBroodFallenJediDoesNotDeployElegantLightsaberWithoutSaitorrKalFas() {
        var scn = Searching(false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("maris"), "Elegant Lightsaber"));
    }

    private int BattleDestinies(String with, boolean effectOnHer) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("maris"), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(with.equals("galen") ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("galen"));
        if (effectOnHer) scn.AttachCardsTo(scn.GetLSCard("maris"), scn.GetDSCard("effect"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        return scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), VirtualTableScenario.LS, false, false);
    }

    @Test
    public void MarisBroodFallenJediAddsOneBattleDestinyWhileWithGalenOrSidiousEffect() {
        //test1: neither; test2: Galen; test3: a [Sidious] Effect
        assertEquals(1, BattleDestinies("nobody", false)); //test1
        assertEquals(2, BattleDestinies("galen", false)); //test2
        assertEquals(2, BattleDestinies("nobody", true)); //test3
    }

    @Test
    public void MarisBroodFallenJediMayNotBeTargetedByPermanentWeapons() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("maris"), scn.GetLSCard("trooper"), scn.GetDSCard("ortugg"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("ortugg"), "Ax");
        scn.DSUseCardAction(scn.GetDSCard("ortugg"), "Ax");
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("trooper")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("maris")));
    }

    @Test
    public void MarisBroodFallenJediImmuneToAttritionLessThanFive() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("maris"));
        assertEquals(5, AttritionImmunity(scn, scn.GetLSCard("maris")), scn.epsilon);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }

    @Test
    public void MarisBroodFallenJediForceLossToDeployElegantLightsaberIsACostThatMayNotBeReduced() {
        //test1: It Could Be Worse is never playable; test2: 2 Force lost
        var scn = Searching(true);
        scn.LSActivateForceCheat(3);
        scn.MoveCardsToLSHand(scn.GetLSCard("worse"));
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("maris"), "Elegant Lightsaber");
        for (int i = 0; i < 20 && scn.GetLSLostPileCount() < lost + 2; i++) {
            assertFalse(LSMayPlay(scn, "worse")); //test1
            Step(scn);
        }
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //test2
    }

    private boolean LSMayPlay(VirtualTableScenario scn, String card) {
        var decision = scn.GetAwaitingDecision(VirtualTableScenario.LS);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.LSCardPlayAvailable(scn.GetLSCard(card));
    }
}
