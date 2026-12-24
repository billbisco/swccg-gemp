package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rescue", "2_52");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("corridor", "1_284");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("mines", "2_125");
                    put("kessel", "1_288");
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
    public void ImHereToRescueYouStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rescue").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAN_RELEASE_CAPTIVES);
        }});
    }

        /** Leia (spy, ability 3) tries to release Obi-Wan (ability 6) at the Detention Block Corridor. */
        private void Attempt(VirtualTableScenario scn, int destiny) {
            var corridor = scn.GetDSCard("corridor");
            scn.MoveLocationToTable(corridor);
            scn.MoveCardsToLocation(corridor, scn.GetLSCard("leia"), scn.GetDSCard("trooper"));
            scn.CaptureCardWith(scn.GetDSCard("trooper"), scn.GetLSCard("obi"));
            scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.PrepareLSDestiny(destiny);
            scn.LSPlayCard(scn.GetLSCard("rescue"), "Attempt to release captive");
            scn.LSChooseCard(scn.GetLSCard("leia"));
            scn.LSChooseCard(scn.GetLSCard("obi"));
            scn.PassAllResponses();
        }

    @Test
    public void ImHereToRescueYouReleasesCaptiveWhenDestinyPlusSpyAbilityExceedsCaptiveAbility() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var leia = scn.GetLSCard("leia");
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        Attempt(scn, 4);
        assertTrue(scn.LSReleaseDecisionAvailable());
        scn.LSChooseRally();
        scn.PassAllResponses();

        assertAtLocation(corridor, obi, leia);
        assertFalse(obi.isCaptive());
    }

    @Test
    public void ImHereToRescueYouSpyIsCapturedWhenDestinyPlusSpyAbilityEqualsCaptiveAbility() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        Attempt(scn, 3);
        assertTrue(scn.DSCaptureDecisionAvailable());
        scn.DSChoose("Imprisonment");
        scn.PassAllResponses();

        assertTrue(leia.isCaptive());
        assertTrue(obi.isCaptive());
    }

    @Test
    public void ImHereToRescueYouSpyIsCapturedWhenTheDestinyDrawFails() {
        var scn = GetScenario();
        //test1: Leia's ability alone would exceed the captive's, but an empty Reserve Deck fails the draw
        var rescue = scn.GetLSCard("rescue");
        var leia = scn.GetLSCard("leia");
        var corridor = scn.GetDSCard("corridor");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var captive = scn.GetLSFiller(1);
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, leia, trooper);
        scn.CaptureCardWith(trooper, captive);
        scn.MoveCardsToLSHand(rescue);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(scn.GetLSReserveDeckCount());
        assertEquals(0, scn.GetLSReserveDeckCount());
        scn.LSPlayCard(rescue, "Attempt to release captive");
        scn.LSChooseCard(leia);
        scn.LSChooseCard(captive);
        scn.PassAllResponses();

        assertTrue(scn.DSCaptureDecisionAvailable()); //test1
        assertTrue(captive.isCaptive());
    }

    @Test
    public void ImHereToRescueYouRequiresYourSpyAndACaptiveAtTheDetentionBlockCorridor() {
        var scn = GetScenario();
        //test1: Luke is not a spy
        //test2: the captive is elsewhere
        var rescue = scn.GetLSCard("rescue");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var obi = scn.GetLSCard("obi");
        var corridor = scn.GetDSCard("corridor");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, luke, trooper);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper2);
        scn.CaptureCardWith(trooper, obi);
        scn.MoveCardsToLSHand(rescue);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(rescue)); //test1

        scn.MoveCardsToLocation(corridor, leia);
        scn.CaptureCardWith(trooper2, obi);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(rescue)); //test2
    }

    @Test
    public void ImHereToRescueYouCancelsSpiceMinesOfKesselAndReleasesItsTargetedCaptive() {
        var scn = GetScenario();
        var rescue = scn.GetLSCard("rescue");
        var han = scn.GetLSCard("han");
        var mines = scn.GetDSCard("mines");
        var kessel = scn.GetDSCard("kessel");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(site, trooper);
        scn.CaptureCardWith(trooper, han);
        scn.MoveCardsToDSHand(mines);
        scn.MoveCardsToLSHand(rescue);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(4);
        scn.DSDeployCard(mines);
        scn.DSChooseCard(kessel);
        scn.DSChooseCard(han);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(kessel, mines));

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(rescue, "Cancel");
        scn.LSChooseCard(mines);
        scn.PassAllResponses();
        scn.LSChooseRally();
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, mines);
        assertAtLocation(site, han);
        assertFalse(han.isCaptive());
    }
}
