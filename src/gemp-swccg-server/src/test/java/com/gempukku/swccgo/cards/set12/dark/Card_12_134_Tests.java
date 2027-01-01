package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Establish Control */
public class Card_12_134_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("portal", "6_66"); // Fallen Portal
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("otherBay", "1_136"); // Yavin 4: Docking Bay
                    put("edge", "1_137"); // Yavin 4: Jungle
                }},
                new HashMap<>() {{
                    put("card", "12_134"); // Establish Control
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                    put("east", "5_169"); // Cloud City: East Platform (Docking Bay)
                }},
                20, 20,
                StartingSetup.LSStartingLocation("5_83"), StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EstablishControlStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Establish Control", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    /** Docking Bay 94, Mos Eisley and Marketplace are next to each other in this order. */
    private VirtualTableScenario GetStartedScenario() {
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("eisley"), bay));
        assertFalse(scn.IsAdjacentTo(scn.GetDSStartingLocation(), bay));
        return scn;
    }

    /** The Force drain you make with your second character at the site, while your first character (and the Effect, if wanted) is at the docking bay. */
    private int GetForceDrainAt(VirtualTableScenario scn, PhysicalCardImpl dockingBay, PhysicalCardImpl site, boolean withEffect) {
        scn.MoveCardsToLocation(dockingBay, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("motti"));
        if (withEffect)
            scn.AttachCardsTo(dockingBay, scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    private int GetForceDrainAtMosEisley(boolean withEffect) {
        var scn = GetStartedScenario();
        return GetForceDrainAt(scn, scn.GetLSCard("bay"), scn.GetLSCard("eisley"), withEffect);
    }

    @Test
    public void EstablishControlDeploysForFreeOnDockingBayYouControl() {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetDSCard("motti"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("bay")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("eisley")));
        scn.DSChooseCard(scn.GetLSCard("bay"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bay"), scn.GetDSCard("card")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void EstablishControlMayNotDeployOnDockingBayYouOccupyWithoutControl() {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("card")));
    }

    private boolean MayForceDrainAtDockingBay(boolean withEffect) {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("vader"));
        if (withEffect)
            scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        return scn.DSForceDrainAvailable(scn.GetLSCard("bay"));
    }

    @Test
    public void EstablishControlStopsForceDrainAtSameDockingBay() {
        assertTrue(MayForceDrainAtDockingBay(false));
        assertFalse(MayForceDrainAtDockingBay(true));
    }

    @Test
    public void EstablishControlAddsTwoToYourForceDrainAtAdjacentBattlegroundSite() {
        assertEquals(2, GetForceDrainAtMosEisley(false));
        assertEquals(2 + 2, GetForceDrainAtMosEisley(true));
    }

    /** The Force drain you make at a site that is not a battleground, next to the docking bay you control. */
    private int GetForceDrainAtNonBattlegroundSite(boolean withEffect) {
        var scn = GetStartedScenario();
        var dockingBay = scn.GetLSCard("otherBay");
        var site = scn.GetLSCard("edge");
        scn.MoveLocationToTable(dockingBay);
        scn.MoveLocationToTable(site);
        assertTrue(scn.IsAdjacentTo(site, dockingBay));
        return GetForceDrainAt(scn, dockingBay, site, withEffect);
    }

    @Test
    public void EstablishControlDoesNotAddToYourForceDrainAtAdjacentNonBattlegroundSite() {
        assertEquals(2, GetForceDrainAtNonBattlegroundSite(false));
        assertEquals(2, GetForceDrainAtNonBattlegroundSite(true));
    }

    @Test
    public void EstablishControlDoesNotAddToYourForceDrainAtSiteThatIsNotAdjacent() {
        var scn = GetStartedScenario();
        assertEquals(1, GetForceDrainAt(scn, scn.GetLSCard("bay"), scn.GetDSStartingLocation(), true));
    }

    @Test
    public void EstablishControlDoesNotAddToYourForceDrainAtAdjacentDockingBay() {
        var scn = GetStartedScenario();
        var platform = scn.GetLSStartingLocation();
        var east = scn.GetDSCard("east");
        scn.MoveLocationToTable(east);
        assertTrue(scn.IsAdjacentTo(platform, east));
        assertEquals(1, GetForceDrainAt(scn, platform, east, true));
    }

    @Test
    public void EstablishControlDoesNotAddToOpponentsForceDrainAtAdjacentSite() {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSCard("eisley"));
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    /** You initiate a battle at Docking Bay 94 against Luke, whose player holds Fallen Portal. */
    private boolean FallenPortalMayBePlayed(boolean withEffect) {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        if (withEffect)
            scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("portal"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSCard("bay"), "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("nitiated");
        return scn.LSCardPlayAvailable(scn.GetLSCard("portal"));
    }

    @Test
    public void EstablishControlStopsFallenPortalFromTargetingCharacterAtSameSite() {
        assertTrue(FallenPortalMayBePlayed(false));
        assertFalse(FallenPortalMayBePlayed(true));
    }

    @Test
    public void EstablishControlDoesNotStopFallenPortalAtAnotherDockingBay() {
        var scn = GetStartedScenario();
        scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("portal"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSCard("bay"), "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("portal")));
    }

    @Test
    public void EstablishControlIsPlacedInUsedPileWhenOpponentControlsDockingBay() {
        var scn = GetStartedScenario();
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void EstablishControlStaysWhenNobodyOrBothPlayersOccupyDockingBay() {
        var scn = GetStartedScenario();
        scn.AttachCardsTo(scn.GetLSCard("bay"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bay"), scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("bay"), scn.GetDSCard("card")));
    }
}
