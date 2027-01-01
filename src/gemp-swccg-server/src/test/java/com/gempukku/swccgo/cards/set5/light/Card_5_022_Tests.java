package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dismantle", "5_22");
                }},
                new HashMap<>() {{
                    put("p59", "12_114");
                    put("ig88", "4_101");
                    put("probot", "1_193");
                    put("trooper", "1_194");
                    put("dengar", "4_100");
                    put("bib", "6_98");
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
    public void DismantleOnSightStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dismantle").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    /** Deploys the Effect on the droid; returns the Force used. */
    private int ForceUsedToDeployOn(VirtualTableScenario scn, PhysicalCardImpl droid) {
        var dismantle = scn.GetLSCard("dismantle");
        var probot = scn.GetDSCard("probot");
        var trooper = scn.GetDSCard("trooper");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), droid, probot, trooper);
        scn.MoveCardsToLSHand(dismantle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(dismantle);
        assertTrue(scn.LSHasCardChoicesNotAvailable(probot, trooper));
        scn.LSChooseCard(droid);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(droid, dismantle));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void DismantleOnSightDeploysForFourOnDroidWithArmor() {
        var scn = GetScenario();
        var p59 = scn.GetDSCard("p59");

        scn.StartGame();
        assertEquals(4, ForceUsedToDeployOn(scn, p59));
    }

    @Test
    public void DismantleOnSightDeploysForFreeOnIG88() {
        var scn = GetScenario();
        var ig88 = scn.GetDSCard("ig88");

        scn.StartGame();
        assertEquals(0, ForceUsedToDeployOn(scn, ig88));
    }

    @Test
    public void DismantleOnSightCannotDeployOnDroidWithArmorWithoutFourForce() {
        var scn = GetScenario();
        var dismantle = scn.GetLSCard("dismantle");
        var p59 = scn.GetDSCard("p59");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), p59);
        scn.MoveCardsToLSHand(dismantle);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainLSForcePileTo(3);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(dismantle));
    }

    /** Ends a Light Side turn, then a Dark Side turn. */
    private void PassTurnsUntilEndOfDSTurn(VirtualTableScenario scn, PhysicalCardImpl droid, PhysicalCardImpl other) {
        var dismantle = scn.GetLSCard("dismantle");
        var site = scn.GetDSStartingLocation();
        scn.SkipToLSTurn();
        scn.MoveCardsToLocation(site, droid, other);
        scn.AttachCardsTo(droid, dismantle);
        scn.SkipToDSTurn(Phase.DRAW);
        assertAtLocation(site, droid);
        scn.PassDrawActions();
        scn.PassAllResponses();
    }

    @Test
    public void DismantleOnSightDroidPresentWithImperialIsLostAtEndOfOpponentsTurnButNotYourOwn() {
        var scn = GetScenario();
        var dismantle = scn.GetLSCard("dismantle");
        var p59 = scn.GetDSCard("p59");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        PassTurnsUntilEndOfDSTurn(scn, p59, trooper);
        assertInZone(Zone.LOST_PILE, p59, dismantle);
        assertAtLocation(scn.GetDSStartingLocation(), trooper);
    }

    @Test
    public void DismantleOnSightDroidIsNotLostWhenOnlyPresentWithABountyHunter() {
        var scn = GetScenario();
        var p59 = scn.GetDSCard("p59");
        var dengar = scn.GetDSCard("dengar");

        scn.StartGame();
        PassTurnsUntilEndOfDSTurn(scn, p59, dengar);
        assertAtLocation(scn.GetDSStartingLocation(), p59);
    }

    @Test
    public void DismantleOnSightIG88PresentWithBountyHunterIsLostAtEndOfOpponentsTurn() {
        var scn = GetScenario();
        var dismantle = scn.GetLSCard("dismantle");
        var ig88 = scn.GetDSCard("ig88");
        var dengar = scn.GetDSCard("dengar");

        scn.StartGame();
        PassTurnsUntilEndOfDSTurn(scn, ig88, dengar);
        assertInZone(Zone.LOST_PILE, ig88, dismantle);
    }

    @Test
    public void DismantleOnSightIG88IsNotLostWhenPresentOnlyWithAnotherAlien() {
        var scn = GetScenario();
        var ig88 = scn.GetDSCard("ig88");
        var bib = scn.GetDSCard("bib");

        scn.StartGame();
        PassTurnsUntilEndOfDSTurn(scn, ig88, bib);
        assertAtLocation(scn.GetDSStartingLocation(), ig88);
    }

    @Test
    public void DismantleOnSightIG88PresentWithImperialIsLostAtEndOfOpponentsTurn() {
        var scn = GetScenario();
        var ig88 = scn.GetDSCard("ig88");

        scn.StartGame();
        PassTurnsUntilEndOfDSTurn(scn, ig88, scn.GetDSCard("trooper"));
        assertInZone(Zone.LOST_PILE, ig88, scn.GetLSCard("dismantle"));
    }
}
