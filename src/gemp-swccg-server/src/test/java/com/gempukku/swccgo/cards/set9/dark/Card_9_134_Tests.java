package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_134_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("warRoom", "1_139");
                    put("throneRoom", "1_138");
                    put("site", "1_128");
                }},
                new HashMap<>() {{
                    put("dsas", "7_303"); // Death Star Assault Squadron
                    put("vader", "1_168"); // Darth Vader
                    put("db", "1_291"); // Tatooine: Docking Bay 94
                    put("rebelRoc", "3_109");
                    put("trooper", "1_194");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.BHBMObjective,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void YourDestinyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("destiny").getBlueprint();
        
        assertEquals("Your Destiny", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void YourDestinyDoesNotLoseForceWhenVaderIsOnlyAPermanentPilot() {
        var scn = GetScenario();

        var dsas = scn.GetDSCard("dsas");
        var db = scn.GetDSCard("db");

        scn.StartGame();
        scn.MoveLocationToTable(db);
        scn.MoveCardsToLocation(db, dsas);

        scn.SkipToDSTurn();
        scn.PassAllResponses();

        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void YourDestinyLosesForceWhenCharacterVaderPresentAtBattleground() {
        var scn = GetScenario();

        var vader = scn.GetDSCard("vader");
        var db = scn.GetDSCard("db");

        scn.StartGame();
        scn.MoveLocationToTable(db);
        scn.MoveCardsToLocation(db, vader);

        scn.SkipToDSTurn();
        scn.PassAllResponses();

        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayRemainingForceLossFromReserveDeck();
    }

    /** Vader is at a battleground site at the start of Dark Side's next turn; returns whether Light Side must lose Force. */
    private boolean LightSideMustLoseForce(VirtualTableScenario scn, String vaderSite, String lukeSite) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("db"));
        scn.MoveLocationToTable(scn.GetLSCard("throneRoom"));
        scn.MoveLocationToTable(scn.GetLSCard("site"));
        scn.MoveCardsToLocation(vaderSite.equals("db") ? scn.GetDSCard("db") : scn.GetLSCard(vaderSite), scn.GetDSCard("vader"));
        if (lukeSite != null)
            scn.MoveCardsToLocation(scn.GetLSCard(lukeSite), scn.GetLSCard("luke"));
        scn.SkipToDSTurn();
        scn.PassAllResponses();
        return scn.AwaitingLSForceLossPayment();
    }

    @Test
    public void YourDestinyMakesOpponentLoseThreeForceUnlessLukeIsPresentAtABattlegroundSite() {
        //test1: Luke not on table: opponent loses exactly 3 Force
        //test2: Luke at a site that is not a battleground does not help
        //test3: Luke at a battleground site prevents the loss
        //test4: Vader at a site that is not a battleground causes no loss
        var scn = GetScenario();
        assertTrue(LightSideMustLoseForce(scn, "db", null)); //test1
        int lost = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 3, scn.GetLSLostPileCount()); //test1

        assertTrue(LightSideMustLoseForce(GetScenario(), "db", "throneRoom")); //test2
        assertFalse(LightSideMustLoseForce(GetScenario(), "db", "site")); //test3
        assertFalse(LightSideMustLoseForce(GetScenario(), "throneRoom", null)); //test4
    }

    @Test
    public void YourDestinyCausesNoLossWhileLukeIsCapturedOrOutOfPlay() {
        //test1: captured
        //test2: out of play
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("db"));
        scn.MoveCardsToLocation(scn.GetDSCard("db"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSCard("db"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.CaptureCardWith(scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        // Bring Him Before Me has flipped: Dark Side loses 1 Force at the end of its own turn
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToDSTurn();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment()); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("db"));
        scn.MoveCardsToLocation(scn.GetDSCard("db"), scn.GetDSCard("vader"));
        scn.MoveOutOfPlay(scn.GetLSCard("luke"));
        scn.SkipToDSTurn();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment()); //test2
    }

    @Test
    public void YourDestinyOnlyWorksAtTheStartOfYourOwnTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("db"));
        scn.MoveCardsToLocation(scn.GetDSCard("db"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn();
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertTrue(scn.AwaitingLSActivatePhaseActions());
    }

    @Test
    public void YourDestinyMakesLukeImmuneToResponsibilityOfCommand() {
        var scn = GetScenario();
        //test1: Leia may be targeted by Responsibility Of Command, Luke may not

        var roc = scn.GetDSCard("rebelRoc");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var warRoom = scn.GetLSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveLocationToTable(scn.GetLSCard("site"));
        scn.MoveCardsToLocation(scn.GetLSCard("site"), luke, leia);
        scn.MoveCardsToDSHand(roc);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(roc);
        scn.DSChooseCard(warRoom);
        assertTrue(scn.DSHasCardChoiceAvailable(leia)); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(luke)); //test1
    }
}
