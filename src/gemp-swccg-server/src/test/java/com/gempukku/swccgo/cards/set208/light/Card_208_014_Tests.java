package com.gempukku.swccgo.cards.set208.light;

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

public class Card_208_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("prophecy", "208_14");
                    put("hut", "1_138"); // Yavin 4: Massassi Throne Room (not a battleground)
                    put("yavin", "6_87"); // Tibrin
                    put("ben", "15_9"); // Old Ben Kenobi (ability 6)
                    put("jedi", "9_24"); // Luke Skywalker, Jedi Knight (ability 6)
                    put("saber", "210_3"); // Anakin's Lightsaber
                    put("other", "1_155"); // Jedi Lightsaber
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader (ability 6)
                    put("thrawn", "10_40"); // Grand Admiral Thrawn (ability 4)
                    put("trooper", "1_194"); // Stormtrooper (ability 1)
                    put("alter", "1_234"); // Alter
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ProphecyOfTheForceStatsAreCorrect() {
        /**
         * Title: Prophecy Of The Force
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Icons: Effect, Virtual Set 8
         * Keywords: Deploys On Site
         * Set: Virtual Set 8
         * Lore: The turning of Vader and the loss of Palpatine was the beginning of a new era for the entire galaxy.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("prophecy").getBlueprint();

        assertEquals("Prophecy Of The Force", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals("The turning of Vader and the loss of Palpatine was the beginning of a new era for the entire galaxy.", card.getLore());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ProphecyOfTheForceDeploysOnlyOnSite() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveCardsToLSHand(scn.GetLSCard("prophecy"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("prophecy"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation(), scn.GetLSCard("hut")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("yavin")));
        scn.LSChooseCard(scn.GetLSCard("hut"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("hut"), scn.GetLSCard("prophecy")));
    }

    @Test
    public void ProphecyOfTheForceAddsOneIconOfEachSideAtBattlegroundOnly() {
        for (boolean battleground : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetLSCard("hut"));
            var site = battleground ? scn.GetDSStartingLocation() : scn.GetLSCard("hut");
            int dark = scn.GetIconCount(site, Icon.DARK_FORCE), light = scn.GetIconCount(site, Icon.LIGHT_FORCE);
            scn.AttachCardsTo(site, scn.GetLSCard("prophecy"));
            assertEquals(dark + (battleground ? 1 : 0), scn.GetIconCount(site, Icon.DARK_FORCE));
            assertEquals(light + (battleground ? 1 : 0), scn.GetIconCount(site, Icon.LIGHT_FORCE));
        }
    }

    private VirtualTableScenario AfterDarkDrain(String... drainers) {
        var scn = Start();
        scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetLSCard("prophecy"));
        for (String card : drainers) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(card));
        scn.SkipToPhase(Phase.CONTROL);
        DSDrain(scn, scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void ProphecyOfTheForceRelocatesToSiteDrainedWithTotalAbilityMoreThanFive() {
        //test1: ability 6; test2: ability 5
        var scn = AfterDarkDrain("vader");
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetLSCard("prophecy"))); //test1
        scn = AfterDarkDrain("thrawn", "trooper");
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), scn.GetLSCard("prophecy"))); //test2
    }

    @Test
    public void ProphecyOfTheForceRelocatesAfterYourOwnDrainAndOnlyOncePerTurn() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.AttachCardsTo(scn.GetLSCard("hut"), scn.GetLSCard("prophecy"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ben"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jedi"));
        scn.SkipToLSTurn(Phase.CONTROL);
        LSDrain(scn, scn.GetLSStartingLocation());
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), scn.GetLSCard("prophecy")));
        scn.DSPass();
        LSDrain(scn, scn.GetDSStartingLocation());
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), scn.GetLSCard("prophecy")));
    }

    @Test
    public void ProphecyOfTheForceRetrievesCardWithAnakinInTitleIntoHandOncePerGame() {
        var scn = Start();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("prophecy"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("saber"), scn.GetLSCard("other"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("prophecy"), "Retrieve");
        for (int i = 0; i < 12 && scn.GetLSCard("saber").getZone() != Zone.HAND; i++) {
            if (LSMayChoose(scn, "saber")) {
                assertTrue(LSOnlySees(scn, "other"));
                scn.LSChooseCard(scn.GetLSCard("saber"));
            }
            else Step(scn);
        }
        assertInHand(scn.GetLSCard("saber"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("prophecy"), "Retrieve"));
    }

    @Test
    public void ProphecyOfTheForceIsImmuneToAlter() {
        var scn = Start();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("prophecy"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private int LSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
    }

    private int DSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.DSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
