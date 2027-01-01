package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Comlink */
public class Card_1_201_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "1_201"); // Comlink
                    put("trooper", "1_194"); // Stormtrooper
                    put("reactor", "1_194"); // Stormtrooper
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("docking", "1_291"); // Tatooine: Docking Bay 94
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ComlinkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Comlink", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void ComlinkUsesOneForceToDeployOnCharacter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(1);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("trooper"), scn.GetDSCard("card")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void ComlinkDeploysCardAsReactToBattleAtSameSiteForNormalCost() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("reactor"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        int force = scn.GetDSForcePileCount();
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("reactor"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("reactor")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    /** Light Side drains at the given site while the Comlink is at Marketplace. */
    private VirtualTableScenario GetDrain(String site) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveLocationToTable(scn.GetDSCard("docking"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard(site), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("reactor"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.LSForceDrainAt(scn.GetDSCard(site));
        scn.LSPass();
        return scn;
    }

    @Test
    public void ComlinkDeploysCardAsReactToForceDrainAtAdjacentSite() {
        var scn = GetDrain("docking");
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("docking"), scn.GetDSCard("reactor"));
    }

    @Test
    public void ComlinkMayNotReactToForceDrainTwoSitesAway() {
        var scn = GetDrain("cantina");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "react"));
    }
}
