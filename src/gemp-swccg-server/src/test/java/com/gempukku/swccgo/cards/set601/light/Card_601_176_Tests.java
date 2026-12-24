package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_176_Tests {
    private static final StartingSetup LS_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("plan", "14_52"); // We Have A Plan
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {

        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("longway", "601_176");
                    put("throne", "12_83"); // Naboo: Theed Palace Throne Room (interior Naboo site)
                    put("swamp", "12_80"); // Naboo: Swamp (exterior)
                    put("chamberlyn", "14_16"); // Lieutenant Chamberlyn (Republic)
                    put("jannick", "14_14"); // Jerus Jannick (Republic)
                    put("trooper", "1_28"); // Rebel Trooper (not Republic)
                    put("xwing", "1_146");
                    put("luke", "1_19");
                    put("tibrin", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("alter", "1_234"); // Alter
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                LS_OUTSIDE_DECK, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WellTakeTheLongWayStatsAreCorrect() {
        /**
         * Title: We'll Take The Long Way
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Coruscant, Episode I, Legacy Block 5
         * Keywords: Deploys On Site
         * Set: Virtual Block 5
         * Lore: Actions borne of the love for one's planet can heavily outweigh those generated from simple battle orders.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("longway").getBlueprint();

        assertEquals("We'll Take The Long Way", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Actions borne of the love for one's planet can heavily outweigh those generated from simple battle orders.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_5);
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

    private VirtualTableScenario OnNaboo() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        return scn;
    }

    @Test
    public void WellTakeTheLongWayDeploysOnSite() {
        var scn = OnNaboo();
        scn.MoveCardsToLSHand(scn.GetLSCard("longway"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("longway"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("throne"), scn.GetLSCard("swamp"), scn.GetDSStartingLocation()));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("tibrin")));
        scn.LSChooseCard(scn.GetLSCard("throne"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("throne"), scn.GetLSCard("longway")));
    }

    private boolean MayDeployToThroneRoom(boolean effectThere, String character) {
        var scn = OnNaboo();
        scn.GetLSCard("plan").setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("plan"));
        scn.AttachCardsTo(effectThere ? scn.GetLSCard("throne") : scn.GetLSCard("swamp"), scn.GetLSCard("longway"));
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard(character));
        return scn.LSHasCardChoiceAvailable(scn.GetLSCard("throne"));
    }

    @Test
    public void WellTakeTheLongWayLetsRepublicCharactersDeployHereRegardlessOfObjective() {
        assertTrue(MayDeployToThroneRoom(true, "chamberlyn"));
        assertFalse(MayDeployToThroneRoom(false, "chamberlyn"));
        assertFalse(MayDeployToThroneRoom(true, "trooper"));
    }

    private VirtualTableScenario DeployTo(String character, String site) {
        var scn = OnNaboo();
        scn.AttachCardsTo(scn.GetLSCard("swamp"), scn.GetLSCard("longway"));
        scn.MoveCardsToLSHand(scn.GetLSCard("jannick"), scn.GetLSCard("chamberlyn"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(scn.GetLSCard(site));
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions() && !LSMayChoose(scn, "xwing"); i++) Step(scn);
        return scn;
    }

    @Test
    public void WellTakeTheLongWayRetrievesNonCharacterCardIntoHandWhenRepublicCharacterDeploysToInteriorNabooSite() {
        //test1: not a character card; test2: into hand; test3: once per turn
        var scn = DeployTo("jannick", "throne");
        assertTrue(LSMayChoose(scn, "xwing"));
        assertTrue(LSOnlySees(scn, "luke")); //test1
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
        assertInHand(scn.GetLSCard("xwing")); //test2
        scn.DSPass();
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("xwing"));
        scn.LSDeployCard(scn.GetLSCard("chamberlyn"));
        scn.LSChooseCard(scn.GetLSCard("throne"));
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions() && !LSMayChoose(scn, "xwing"); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("xwing")); //test3
        assertTrue(scn.AwaitingDSDeployPhaseActions());
    }

    @Test
    public void WellTakeTheLongWayRetrievesNothingForOtherCharacterOrSite() {
        assertTrue(DeployTo("jannick", "swamp").AwaitingDSDeployPhaseActions());
        assertTrue(DeployTo("trooper", "throne").AwaitingDSDeployPhaseActions());
    }

    @Test
    public void WellTakeTheLongWayIsImmuneToAlter() {
        var scn = OnNaboo();
        scn.AttachCardsTo(scn.GetLSCard("throne"), scn.GetLSCard("longway"));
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
}
