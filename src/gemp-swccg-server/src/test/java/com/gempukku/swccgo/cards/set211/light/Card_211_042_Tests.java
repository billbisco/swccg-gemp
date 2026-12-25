package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.CancelsGameTextOnSideOfLocationModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Kamino: Clone Birthing Center */
public class Card_211_042_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "211_42");
                    put("training", "211_41");
                    put("clone", "210_8");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("fett", "108_5");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KaminoCloneBirthingCenterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kamino: Clone Birthing Center", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void KaminoCloneBirthingCenterYourCloneMayMoveToSiteYouOccupyForFreeInDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("clone"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Move a clone"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Move a clone");
        for (var choice : new PhysicalCardImpl[]{scn.GetLSCard("card"), scn.GetLSStartingLocation(), scn.GetLSCard("clone")}) {
            if (scn.GetCurrentDecision().getText().contains("Choose card") && scn.LSHasCardChoiceAvailable(choice))
                scn.LSChooseCard(choice);
            scn.PassAllResponses();
        }
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("clone"));
        assertAtLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    /** Vader battles Luke here or at the Marketplace. The number of battle destinies of Dark Side. */
    private int GetDestinies(boolean here) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        var site = here ? scn.GetLSCard("card") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.game().getGameState(), scn.DS, false, false);
    }

    @Test
    public void KaminoCloneBirthingCenterDarkSideAddsBattleDestinyIfItInitiatesBattleHere() {
        assertEquals(GetDestinies(false) + 1, GetDestinies(true));
    }

    /** The Force used by Boba Fett to move from here to the Clone Training Center while this player's game text here is canceled. */
    private int GetMoveCost(String canceledFor) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("training"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("fett"));
        if (canceledFor != null)
            scn.ApplyAdHocModifier(new CancelsGameTextOnSideOfLocationModifier(scn.GetDSCard("fett"), scn.GetLSCard("card"), canceledFor));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard("fett"), scn.GetLSCard("training"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("training"), scn.GetDSCard("fett"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void KaminoCloneBirthingCenterDarkSideTextLetsFettsMoveFromHereForFree() {
        assertEquals(0, GetMoveCost(null));
        assertEquals(0, GetMoveCost(VirtualTableScenario.LS));
        assertEquals(1, GetMoveCost(VirtualTableScenario.DS));
    }
}
