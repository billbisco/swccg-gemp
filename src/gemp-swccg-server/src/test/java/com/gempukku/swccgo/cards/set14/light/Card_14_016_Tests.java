package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chamberlyn", "14_16");
                    put("blaster", "1_152");
                    put("luke", "1_19");
                    put("swamp", "12_80");
                }},
                new HashMap<>() {{
                    put("droid", "12_118");
                    put("droid2", "14_70");
                    put("vader", "1_168");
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
    public void LieutenantChamberlynStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chamberlyn").getBlueprint();

        assertEquals("Lieutenant Chamberlyn", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.ROYAL_NABOO_SECURITY);
        }});
    }

    @Test
    public void LieutenantChamberlynDeploysForOneLessToNaboo() {
        var scn = GetScenario();
        var chamberlyn = scn.GetLSCard("chamberlyn");
        var swamp = scn.GetLSCard("swamp");

        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLSHand(chamberlyn);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(chamberlyn, swamp);
        assertAtLocation(swamp, chamberlyn);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void LieutenantChamberlynCostsThreeToDeployElsewhere() {
        var scn = GetScenario();
        var chamberlyn = scn.GetLSCard("chamberlyn");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(chamberlyn);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(chamberlyn, dsLocation);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void LieutenantChamberlynDeploysBlasterOnHimselfFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        //test1: a blaster, not a blaster rifle or another character's
        //test2: not again next turn
        var chamberlyn = scn.GetLSCard("chamberlyn");
        var blaster = scn.GetLSCard("blaster");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, chamberlyn, luke);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(6);
        scn.MoveCardsToTopOfLSReserveDeck(blaster);
        scn.LSUseCardAction(chamberlyn, "Deploy card from Reserve Deck");
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(chamberlyn, blaster)); //test1
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(chamberlyn, "Deploy card from Reserve Deck"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(chamberlyn, "Deploy card from Reserve Deck")); //test2
    }

    /** Chamberlyn targets one of two battle droids with him in your control phase. */
    private void TargetDroid(VirtualTableScenario scn, int destiny) {
        var chamberlyn = scn.GetLSCard("chamberlyn");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");
        var vader = scn.GetDSCard("vader");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, chamberlyn, droid, droid2, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(chamberlyn, "Make a battle droid lost");
        assertTrue(scn.LSHasCardChoicesAvailable(droid, droid2));
        assertFalse(scn.LSHasCardChoiceAvailable(vader));
        scn.LSChooseCard(droid);
        scn.PassAllResponses();
    }

    @Test
    public void LieutenantChamberlynMakesBattleDroidPresentLostIfDestinyIsGreaterThanThree() {
        var scn = GetScenario();
        //test1: lost on 4
        //test2: once per control phase
        var chamberlyn = scn.GetLSCard("chamberlyn");
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        TargetDroid(scn, 4);
        assertInZone(Zone.LOST_PILE, droid); //test1
        assertAtLocation(dsLocation, droid2);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(chamberlyn, "Make a battle droid lost")); //test2
    }

    @Test
    public void LieutenantChamberlynDoesNothingToBattleDroidIfDestinyIsThree() {
        var scn = GetScenario();
        var droid = scn.GetDSCard("droid");
        var droid2 = scn.GetDSCard("droid2");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        TargetDroid(scn, 3);
        assertAtLocation(dsLocation, droid, droid2);
    }

    @Test
    public void LieutenantChamberlynMayNotTargetBattleDroidDuringOpponentsControlPhaseOrElsewhere() {
        var scn = GetScenario();
        //test1: not in opponent's control phase
        //test2: not at another site
        var chamberlyn = scn.GetLSCard("chamberlyn");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, chamberlyn, droid);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(chamberlyn, "Make a battle droid lost")); //test1
        scn.MoveCardsToLocation(lsLocation, droid);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(chamberlyn, "Make a battle droid lost")); //test2
    }
}
