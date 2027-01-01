package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_154_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("anoat", "4_154");
                    put("field", "4_155");
                    put("tie", "1_303");
                    put("ugnaught", "5_105");
                    put("trooper", "5_95");
                    put("destroyer", "2_155");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AnoatStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("anoat").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("anoat")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("anoat")));
        assertEquals(5, card.getParsec(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    /** The asteroid field belongs to Anoat. */
    private void PutAnoatAndAsteroidFieldOnTable(VirtualTableScenario scn) {
        var anoat = scn.GetDSCard("anoat");
        var field = scn.GetDSCard("field");
        scn.MoveLocationToTable(anoat);
        scn.MoveLocationToTable(field, scn.gameState().getLocationPlacement(scn.game(), field, "Anoat", null).getFirst());
    }

    /** Stops at Dark Side's response to the initiation. */
    private void LSInitiatesBattleAtAnoat(VirtualTableScenario scn) {
        var anoat = scn.GetDSCard("anoat");
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.LSUseCardAction(anoat, "Initiate battle");
        scn.PassForceUseResponses();
    }

    @Test
    public void AnoatYourStarshipsMayMoveAsReactFromAsteroidSectorWhenOpponentInitiatesBattleHere() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var anoat = scn.GetDSCard("anoat");
        var field = scn.GetDSCard("field");
        var tie = scn.GetDSCard("tie");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        PutAnoatAndAsteroidFieldOnTable(scn);
        scn.MoveCardsToLocation(anoat, xwing, destroyer);
        scn.MoveCardsToLocation(field, tie);
        LSInitiatesBattleAtAnoat(scn);
        scn.DSUseCardAction(anoat, "Move starship as a 'react'");
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertAtLocation(anoat, tie);
        assertTrue(scn.IsParticipatingInBattle(tie));
    }

    @Test
    public void AnoatYourStarshipsMayMoveAwayAsReactToAsteroidSectorWhenOpponentInitiatesBattleHere() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var anoat = scn.GetDSCard("anoat");
        var field = scn.GetDSCard("field");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        PutAnoatAndAsteroidFieldOnTable(scn);
        scn.MoveCardsToLocation(anoat, xwing, tie);
        LSInitiatesBattleAtAnoat(scn);
        scn.DSUseCardAction(anoat, "Move starship away as a 'react'");
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertAtLocation(field, tie);
    }

    @Test
    public void AnoatStarshipsMayNotReactWhenYouInitiateTheBattle() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var anoat = scn.GetDSCard("anoat");
        var field = scn.GetDSCard("field");
        var tie = scn.GetDSCard("tie");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        PutAnoatAndAsteroidFieldOnTable(scn);
        scn.MoveCardsToLocation(anoat, xwing, destroyer);
        scn.MoveCardsToLocation(field, tie);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(anoat, "Initiate battle");
        scn.PassForceUseResponses();
        PassResponsesUntil(scn, () -> scn.DSAnyDecisionsAvailable());
        assertFalse(scn.DSCardActionAvailable(anoat));
    }

    @Test
    public void AnoatStarshipsMayNotReactToBattleAtTheAsteroidSector() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var anoat = scn.GetDSCard("anoat");
        var field = scn.GetDSCard("field");
        var tie = scn.GetDSCard("tie");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        PutAnoatAndAsteroidFieldOnTable(scn);
        scn.MoveCardsToLocation(field, xwing, destroyer);
        scn.MoveCardsToLocation(anoat, tie);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.LSUseCardAction(field, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.DSCardActionAvailable(anoat));
    }

    @Test
    public void AnoatOpponentsUgnaughtsAreForfeitMinusOneWhileLightSideControls() {
        var scn = GetScenario();
        //test1: the Ugnaught loses 1 forfeit, another alien does not
        //test2: not while Dark Side occupies Anoat too
        var xwing = scn.GetLSCard("xwing");
        var anoat = scn.GetDSCard("anoat");
        var ugnaught = scn.GetDSCard("ugnaught");
        var trooper = scn.GetDSCard("trooper");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        PutAnoatAndAsteroidFieldOnTable(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ugnaught, trooper);
        int forfeit = scn.GetForfeit(ugnaught);
        int trooperForfeit = scn.GetForfeit(trooper);
        assertEquals(2, forfeit);
        scn.MoveCardsToLocation(anoat, xwing);
        assertEquals(forfeit - 1, scn.GetForfeit(ugnaught)); //test1
        assertEquals(trooperForfeit, scn.GetForfeit(trooper));
        scn.MoveCardsToLocation(anoat, tie);
        assertEquals(forfeit, scn.GetForfeit(ugnaught)); //test2
    }
}
