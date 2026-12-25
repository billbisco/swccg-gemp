package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("niceOfYouGuysToDropBy", "3_46");
                    put("luke", "1_19");
                    put("snowspeeder", "3_69");
                }},
                new HashMap<>() {{
                    put("retwin", "5_93");
                    put("stormtrooper", "1_194");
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
    public void NiceOfYouGuysToDropByStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("niceOfYouGuysToDropBy").getBlueprint();

        assertEquals("Nice Of You Guys To Drop By", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void RetwinAttemptsToHide(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("niceOfYouGuysToDropBy"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("retwin"), scn.GetDSCard("stormtrooper"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("retwin"), "'Hide' from battle");
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("hide"); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void NiceOfYouGuysToDropBySendsYourMissingCharacterAtSameSiteAsYourPilotedVehicleToUsedPile() {
        var scn = GetScenario();
        var niceOfYouGuysToDropBy = scn.GetLSCard("niceOfYouGuysToDropBy");
        var luke = scn.GetLSCard("luke");
        var snowspeeder = scn.GetLSCard("snowspeeder");

        scn.StartGame();
        scn.MoveCardsToLSHand(niceOfYouGuysToDropBy);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, snowspeeder);
        scn.MakeCardGoMissing(luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayCard(niceOfYouGuysToDropBy, "Send missing character");
        scn.LSChooseCard(luke);
        scn.PassAllResponses();

        assertInZone(Zone.USED_PILE, luke, niceOfYouGuysToDropBy);
    }

    @Test
    public void NiceOfYouGuysToDropByMayNotFindAMissingCharacterWithNoVehicleAtSameSite() {
        var scn = GetScenario();
        var niceOfYouGuysToDropBy = scn.GetLSCard("niceOfYouGuysToDropBy");
        var luke = scn.GetLSCard("luke");
        var snowspeeder = scn.GetLSCard("snowspeeder");

        scn.StartGame();
        scn.MoveCardsToLSHand(niceOfYouGuysToDropBy);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), snowspeeder);
        scn.MakeCardGoMissing(luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();

        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(niceOfYouGuysToDropBy));
    }

    @Test
    public void NiceOfYouGuysToDropByMayNotSendACharacterWhoIsNotMissing() {
        var scn = GetScenario();
        var niceOfYouGuysToDropBy = scn.GetLSCard("niceOfYouGuysToDropBy");
        var luke = scn.GetLSCard("luke");
        var snowspeeder = scn.GetLSCard("snowspeeder");

        scn.StartGame();
        scn.MoveCardsToLSHand(niceOfYouGuysToDropBy);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, snowspeeder);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();

        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(niceOfYouGuysToDropBy));
    }

    @Test
    public void NiceOfYouGuysToDropByCancelsAnAttemptToHideFromBattle() {
        var scn = GetScenario();
        var niceOfYouGuysToDropBy = scn.GetLSCard("niceOfYouGuysToDropBy");
        var retwin = scn.GetDSCard("retwin");

        RetwinAttemptsToHide(scn);
        scn.LSPlayCard(niceOfYouGuysToDropBy, "Cancel attempt to 'hide'");
        scn.PassAllResponses();

        assertTrue(scn.IsParticipatingInBattle(retwin));
        assertInZone(Zone.USED_PILE, niceOfYouGuysToDropBy);
    }

    @Test
    public void NiceOfYouGuysToDropByMayLetACharacterHideFromBattle() {
        var scn = GetScenario();
        var niceOfYouGuysToDropBy = scn.GetLSCard("niceOfYouGuysToDropBy");
        var retwin = scn.GetDSCard("retwin");

        RetwinAttemptsToHide(scn);
        assertTrue(scn.LSCardPlayAvailable(niceOfYouGuysToDropBy, "Cancel attempt to 'hide'"));
        scn.PassAllResponses();

        assertFalse(scn.IsParticipatingInBattle(retwin));
        assertInHand(niceOfYouGuysToDropBy);
    }
}
