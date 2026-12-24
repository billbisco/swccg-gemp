package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_117_Tests {
    private static final StartingSetup DS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("agents", "10_29"); // Agents Of Black Sun ([Reflections II] Objective)
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_69"); // Alter
                }},
                new HashMap<>() {{
                    put("exchange", "601_117");
                    put("city", "7_277"); // Coruscant: Imperial City
                    put("xizor", "10_45"); // Prince Xizor (Black Sun agent)
                    put("guri", "10_41"); // Guri ("Black Sun" and "Xizor" in lore)
                    put("vader", "1_168");
                    put("scum", "6_149"); // Scum And Villainy
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, DS_OUTSIDE_DECK, VirtualTableScenario.Open);
    }

    @Test
    public void InformationExchangeStatsAreCorrect() {
        /**
         * Title: Information Exchange
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Jabbas Palace, Legacy Block 4
         * Keywords: Deploys On Site
         * Set: Virtual Block 4
         * Lore: 'Chisa nyooda ishaley. Kun Jabba neguda len Malta.' 'Ikkit ui! Yobbit, yobbiy. Nelan tui ke bada.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("exchange").getBlueprint();

        assertEquals("Information Exchange", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'Chisa nyooda ishaley. Kun Jabba neguda len Malta.' 'Ikkit ui! Yobbit, yobbiy. Nelan tui ke bada.'", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_4);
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
    public void InformationExchangeDeploysOnImperialCity() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("exchange"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveLocationToTable(scn.GetDSCard("city"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("exchange"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("city"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("city"), scn.GetDSCard("exchange")));
    }

    private VirtualTableScenario OnImperialCity(boolean objective) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("city"));
        scn.AttachCardsTo(scn.GetDSCard("city"), scn.GetDSCard("exchange"));
        if (objective) {
            scn.GetDSCard("agents").setObjectiveDeploymentComplete(true);
            scn.MoveCardsToSideOfTable(scn.GetDSCard("agents"));
        }
        return scn;
    }

    @Test
    public void InformationExchangeLetsScumAndVillainyDeployHereWithReflectionsIIObjective() {
        for (boolean objective : new boolean[]{true, false}) {
            var scn = OnImperialCity(objective);
            scn.MoveCardsToDSHand(scn.GetDSCard("scum"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(objective, scn.DSDeployAvailable(scn.GetDSCard("scum")));
        }
    }

    private boolean ScumAndVillainyMayBeCanceled(boolean objective, String character, boolean here) {
        var scn = OnImperialCity(objective);
        scn.AttachCardsTo(scn.GetDSCard("city"), scn.GetDSCard("scum"));
        scn.MoveCardsToLocation(here ? scn.GetDSCard("city") : scn.GetDSStartingLocation(), scn.GetDSCard(character));
        return Filters.canBeTargetedBy(scn.GetLSCard("alter"), TargetingReason.TO_BE_CANCELED).accepts(scn.game(), scn.GetDSCard("scum"));
    }

    @Test
    public void InformationExchangeStopsCancelingScumAndVillainyWithBlackSunAgentPresent() {
        //test1: agent present; test2: another character present; test3: agent elsewhere; test4: without the Objective
        assertFalse(ScumAndVillainyMayBeCanceled(true, "xizor", true)); //test1
        assertTrue(ScumAndVillainyMayBeCanceled(true, "st1", true)); //test2
        assertTrue(ScumAndVillainyMayBeCanceled(true, "xizor", false)); //test3
        assertTrue(ScumAndVillainyMayBeCanceled(false, "xizor", true)); //test4
    }

    @Test
    public void InformationExchangeDeploysCardWithBlackSunOrXizorInLoreOncePerTurnForOneForce() {
        //test1: Black Sun or Xizor in lore; test2: 1 Force more than her deploy cost; test3: once per turn
        var scn = OnImperialCity(false);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(9);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("guri"), scn.GetDSCard("vader"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("exchange"), "Deploy card");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "guri")); //test1
        assertTrue(DSOnlySees(scn, "vader"));
        assertTrue(DSOnlySees(scn, "st1"));
        scn.DSChooseCard(scn.GetDSCard("guri"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("city"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("city"), scn.GetDSCard("guri"));
        assertEquals(force - 1 - 6, scn.GetDSForcePileCount()); //test2
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("exchange"), "Deploy card")); //test3
    }

    @Test
    public void InformationExchangeNeedsOneForceToDeployCard() {
        var scn = OnImperialCity(false);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("exchange"), "Deploy card"));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }
}
