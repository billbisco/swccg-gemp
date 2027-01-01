package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("slug", "601_48");
                    put("luke", "1_19");
                    put("obiwan", "1_21"); // Obi-Wan Kenobi (Jedi)
                    put("hanWeapon", "108_1"); // Han With Heavy Blaster Pistol
                }},
                new HashMap<>() {{
                    put("evazan", "1_172"); // Dr. Evazan
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("feeling", "4_116"); // Bad Feeling Have I (Luke, Han and Obi-Wan deploy +2)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KlorslugStatsAreCorrect() {
        /**
         * Title: K'lor'slug
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Effect, Legacy Block 1
         * Keywords: Dejarik, Hologram
         * Set: Virtual Block 1
         * Lore: Dejarik hologram of venomous swamp creature from Noe'ha'on. Keen senses of smell and vision. Dangerous hunter. Lays eggs - hundreds of ravenously hungry hatchlings.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("slug").getBlueprint();

        assertEquals("K'lor'slug", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Dejarik hologram of venomous swamp creature from Noe'ha'on. Keen senses of smell and vision. Dangerous hunter. Lays eggs - hundreds of ravenously hungry hatchlings.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEJARIK);
            add(Keyword.HOLOGRAM);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario LukeAboutToBeLost(boolean slug) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        if (slug) scn.MoveCardsToSideOfTable(scn.GetLSCard("slug"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("evazan"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("evazan"), "");
        scn.DSUseCardAction(scn.GetDSCard("evazan"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions() && scn.IsActiveBattle(); i++) Step(scn);
        return scn;
    }

    @Test
    public void KlorslugYourCharacterAboutToBeLostBeforeDamageSegmentIsLostAtEndOfBattleInstead() {
        //test1: without the Effect lost at once; test2: with it still in battle; test3: forfeit for 0; test4: lost at the end
        var scn = LukeAboutToBeLost(false);
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("luke").getZone()); //test1
        scn = LukeAboutToBeLost(true);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke")); //test2
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
        for (int i = 0; i < 60 && !scn.AwaitingLSBattleDamagePayment(); i++) Step(scn);
        int damage = scn.GetUnpaidLSBattleDamage();
        assertTrue(damage > 0);
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) Step(scn);
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").getZone() == Zone.LOST_PILE || scn.GetLSCard("luke").getZone() == Zone.TOP_OF_LOST_PILE); //test4
    }

    @Test
    public void KlorslugCharacterForfeitedSatisfiesNoBattleDamage() {
        var scn = LukeAboutToBeLost(true);
        for (int i = 0; i < 60 && !scn.AwaitingLSBattleDamagePayment(); i++) Step(scn);
        int damage = scn.GetUnpaidLSBattleDamage();
        assertTrue(damage > 0);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(damage, scn.GetUnpaidLSBattleDamage());
    }

    private int DeployCost(boolean slug, String character) {
        var scn = Start();
        if (slug) scn.MoveCardsToSideOfTable(scn.GetLSCard("slug"));
        scn.MoveCardsToLSSideOfTable(scn.GetDSCard("feeling"));
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void KlorslugStopsBadFeelingHaveIFromModifyingDeployCostOfNonJedi() {
        //test1: Luke (not a Jedi); test2: a Jedi is still +2
        assertEquals(3 + 2, DeployCost(false, "luke"));
        assertEquals(3, DeployCost(true, "luke")); //test1
        assertEquals(5 + 2, DeployCost(true, "obiwan")); //test2
    }

    @Test
    public void KlorslugDoesNotHelpCharacterWithPermanentWeapon() {
        assertEquals(4 + 2, DeployCost(true, "hanWeapon"));
    }

    @Test
    public void KlorslugIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("slug"));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("slug"), Title.Alter));
        assertFalse(ImmuneTo(scn, scn.GetLSCard("slug"), Title.Sense));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
