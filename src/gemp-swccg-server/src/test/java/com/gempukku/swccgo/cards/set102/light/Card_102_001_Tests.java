package com.gempukku.swccgo.cards.set102.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/** For Luck */
public class Card_102_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "102_1"); // For Luck
                    put("luke", "1_19"); // Luke Skywalker
                    put("lsinterrupt", "1_105"); // Rebel Barrier
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("counter", "1_238"); // Counter Assault
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                    put("sense", "1_267"); // Sense
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ForLuckStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("For Luck", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side Force drains at Chasm Walkway with a Rebel Trooper and Dark Side plays Counter Assault. */
    private VirtualTableScenario GetCounterAssaultPlayed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("counter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        for (int i = 0; i < 20 && !(scn.DSDecisionAvailable("esponses") && scn.DSCardPlayAvailable(scn.GetDSCard("counter"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("counter"));
        for (int i = 0; i < 20 && !(scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }
    @Test
    public void ForLuckMayUseOneForceToAddOneDestinyToTotalWhenCounterAssaultIsPlayed() {
        var scn = GetCounterAssaultPlayed();
        int force = scn.GetLSForcePileCount();
        scn.PrepareDSDestiny(4);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Add one destiny");
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSExpectDecision("Force to lose");
        assertEquals(1 + 5 - 4, GetForceToLose(scn, scn.DS));
    }
    @Test
    public void ForLuckMayBeDeclinedWhenCounterAssaultIsPlayed() {
        var scn = GetCounterAssaultPlayed();
        scn.PrepareDSDestiny(4);
        scn.PrepareLSDestiny(5);
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSExpectDecision("Force to lose");
        assertEquals(4 - 1, GetForceToLose(scn, scn.LS));
    }

    /** Pays the Force loss from Reserve Deck one Force at a time and counts it. */
    private int GetForceToLose(VirtualTableScenario scn, String player) {
        int count = 0;
        while (scn.DecisionAvailable(player, "Force to lose")) {
            if (player.equals(scn.LS)) scn.LSPayForceLossFromReserveDeck();
            else scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
            count++;
        }
        return count;
    }

    /** Light Side plays Rebel Barrier against a just-deployed Stormtrooper; Dark Side plays Sense. Vader and Motti are on table. */
    private VirtualTableScenario GetSensePlayed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("motti"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"), scn.GetDSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSCard("lsinterrupt"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSFiller(1));
        scn.DSChooseCard(scn.GetLSStartingLocation());
        for (int i = 0; i < 20 && !(scn.LSDecisionAvailable("esponses") && scn.LSCardPlayAvailable(scn.GetLSCard("lsinterrupt"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("lsinterrupt"));
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetDSFiller(1))) scn.LSChooseCard(scn.GetDSFiller(1));
        for (int i = 0; i < 20 && !(scn.DSDecisionAvailable("esponses") && scn.DSCardPlayAvailable(scn.GetDSCard("sense"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.PrepareDSDestiny(5);
        scn.DSPlayCard(scn.GetDSCard("sense"));
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.DSChooseCard(scn.GetDSCard("vader"));
        return scn;
    }
    @Test
    public void ForLuckMayUseForceToExcludeDarkJediFromBeingHighestAbilityCharacterForSense() {
        var scn = GetSensePlayed();
        for (int i = 0; i < 20 && !(scn.LSDecisionAvailable("esponses") && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Exclude Dark Jedi");
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        if (scn.DSAnyDecisionsAvailable() && scn.DSHasCardChoiceAvailable(scn.GetDSCard("motti"))) scn.DSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("lsinterrupt"));
    }
    @Test
    public void ForLuckLetsSenseCancelInterruptWithVadersAbilityWhenDeclined() {
        var scn = GetSensePlayed();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("lsinterrupt"));
    }
}
