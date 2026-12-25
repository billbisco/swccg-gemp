package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ForceDrainModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Diplomatic Mission To Alderaan */
public class Card_203_019_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("strike", "9_41");
                    put("order", "9_2");
                    put("sandwhirl", "6_57");
                    put("quigon", "11_10");
                    put("luke", "1_19");
                    put("alderaan", "1_121");
                    put("cantina", "1_128");
                    put("hut", "1_134");
                    put("trooper", "1_28");
                    put("xwing", "1_146");
                    put("pilot", "1_27");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_301");
                    put("vader", "1_168");
                }},
                20, 20,
                DiplomaticMission,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DiplomaticMissionToAlderaanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Diplomatic Mission To Alderaan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private static final StartingSetup DiplomaticMission = new StartingSetup() {
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("card", "203_19");
                put("tatooine", "1_127"); // Tatooine
                put("tantive", "2_73"); // Tantive IV
                put("r2", "2_14"); // R2-D2
                put("tapes", "203_14"); // Stolen Data Tapes
                put("dune", "1_130"); // Tatooine: Dune Sea
            }};
        }

        public void Setup(VirtualTableScenario scn) { DeployObjectiveCards(scn); }
    };

    /** Takes the first choice offered until every card that the Objective deploys is on the table. */
    private static void DeployObjectiveCards(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && scn.LSAnyDecisionsAvailable(); i++) {
            var parameters = scn.GetAwaitingDecisionParams(VirtualTableScenario.LS);
            if (scn.LSDecisionAvailable("Activate action"))
                return;
            if (scn.LSDecisionAvailable("On which side"))
                scn.LSChoose("Left");
            else if (parameters.containsKey("cardId") && !parameters.containsKey("selectable"))
                scn.LSDecided(parameters.get("cardId")[0]);
            else if (parameters.containsKey("selectable") && scn.LSGetSelectableCount() > 0)
                scn.LSDecided(parameters.get("cardId")[java.util.Arrays.asList(parameters.get("selectable")).indexOf("true")]);
            else
                return;
        }
    }

    @Test
    public void DiplomaticMissionToAlderaanDeploysTatooineWithTantiveIVR2D2AndTapesAndDuneSea() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("tatooine"), scn.GetLSCard("dune"));
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("tantive"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("r2"), scn.GetLSCard("tapes")));
    }

    @Test
    public void DiplomaticMissionToAlderaanForbidsSandwhirlStrikePlanningAdmiralsOrdersAndEpisodeIJedi() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("strike"), scn.GetLSCard("order"), scn.GetLSCard("sandwhirl"), scn.GetLSCard("quigon"), scn.GetLSCard("luke"));
        scn.EnsureLSForcePile(12);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("strike")));
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("order")));
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("sandwhirl")));
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("quigon")));
    }

    @Test
    public void DiplomaticMissionToAlderaanYourForceDrainsAtTatooineSystemAreMinusTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.ApplyAdHocModifier(new ForceDrainModifier(scn.GetLSCard("tatooine"), Filters.or(scn.GetLSCard("tatooine"), scn.GetLSCard("dune")), 5, scn.LS));
        assertEquals(1 + 5 - 2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.game().getGameState(), scn.GetLSCard("tatooine"), scn.LS), scn.epsilon);
        assertEquals(1 + 5, scn.game().getModifiersQuerying().getForceDrainAmount(scn.game().getGameState(), scn.GetLSCard("dune"), scn.LS), scn.epsilon);
    }

    @Test
    public void DiplomaticMissionToAlderaanDeploysAlderaanOrTatooineBattlegroundSiteFromReserveDeckOncePerTurn() {
        //Obi-Wan's Hut has no Dark Side icon, so it is no battleground
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("alderaan"), scn.GetLSCard("cantina"), scn.GetLSCard("hut"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("alderaan"), scn.GetLSCard("cantina"), scn.GetLSCard("hut"), scn.GetLSCard("luke"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("cantina"));
        if (scn.LSDecisionAvailable("next to"))
            scn.LSChooseCard(scn.GetLSCard("dune"));
        if (scn.LSDecisionAvailable("On which side"))
            scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("cantina"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    /** Dark Side battles Tantive IV at Tatooine with Vader aboard a Star Destroyer, before or after Light Side's first turn began. Is the forfeit of Tantive IV offered? */
    private boolean MayForfeitTantiveIV(VirtualTableScenario scn, boolean beforeFirstTurn) {
        scn.StartGame();
        if (!beforeFirstTurn) {
            scn.SkipToLSTurn();
            scn.SkipToDSTurn();
        }
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("tatooine"));
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
            if (scn.LSDecisionAvailable("from battle") || scn.DSDecisionAvailable("from battle"))
                return false;
            if (scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.GetCurrentDecision().getText().contains("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("card")))
                return true;
            if (scn.GetCurrentDecision().getText().contains("battle destiny?"))
                scn.PlayerDecided(scn.GetDecidingPlayer(), "0");
            else
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void DiplomaticMissionToAlderaanTantiveIVMayBeForfeitedToCancelBattleDamageOnlyUntilYourFirstTurn() {
        var scn = GetScenario();
        assertTrue(MayForfeitTantiveIV(scn, true));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        for (int i = 0; i < 10 && scn.IsActiveBattle(); i++) {
            if (scn.LSDecisionAvailable("Choose card to put on Lost Pile"))
                scn.LSDecided(scn.GetAwaitingDecisionParams(VirtualTableScenario.LS).get("cardId")[0]);
            scn.PassAllResponses();
        }
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("tantive")));
        assertFalse(scn.IsActiveBattle());
        assertFalse(MayForfeitTantiveIV(GetScenario(), false));
    }

    /** The tapes are 'delivered' or not; Rebels control Dune Sea and perhaps the Tatooine system. Does the Objective flip? */
    private boolean Flips(boolean delivered, boolean system) {
        var scn = GetScenario();
        scn.StartGame();
        if (delivered)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("tapes"));
        scn.MoveCardsToLocation(scn.GetLSCard("dune"), scn.GetLSCard("trooper"));
        if (system) {
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
            scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("pilot"));
        }
        scn.SkipToPhase(Phase.CONTROL);
        return scn.GetLSCard("card").isFlipped();
    }

    @Test
    public void DiplomaticMissionToAlderaanFlipsWhenTapesDeliveredAndRebelsControlBattlegroundSiteAndSystem() {
        assertTrue(Flips(true, true));
        assertFalse(Flips(false, true));
        assertFalse(Flips(true, false));
    }
}
