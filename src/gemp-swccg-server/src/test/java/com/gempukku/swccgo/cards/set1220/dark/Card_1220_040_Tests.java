package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_1220_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("machine", "1220_40");
                    put("helmsman", "4_102");
                    put("praji", "1_167");
                    put("victory", "2_155");
                    put("walker", "3_157");
                    put("blizzard1", "3_154");
                    put("tatooine", "1_289");
                    put("rodian", "2_104");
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
    public void ImperialWarMachineStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("machine").getBlueprint();

        assertEquals("Imperial War Machine", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ImperialWarMachineDeploysOnTable() {
        var scn = GetScenario();
        var machine = scn.GetDSCard("machine");

        scn.StartGame();
        scn.MoveCardsToDSHand(machine);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(machine));
        scn.DSPlayCard(machine);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, machine);
    }

    @Test
    public void ImperialWarMachineLiftsTheRestrictionOnImperialPilotsButNotUniqueness() {
        var scn = GetScenario();
        var querying = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.SkipToDSTurn();
        assertEquals(Uniqueness.RESTRICTED_3, querying.getUniqueness(scn.gameState(), scn.GetDSCard("helmsman")));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("machine"));
        assertNotEquals(Uniqueness.RESTRICTED_3, querying.getUniqueness(scn.gameState(), scn.GetDSCard("helmsman")));
        assertEquals(Uniqueness.UNIQUE, querying.getUniqueness(scn.gameState(), scn.GetDSCard("praji")));
        // an alien pilot stays restricted
        assertEquals(Uniqueness.RESTRICTED_3, querying.getUniqueness(scn.gameState(), scn.GetDSCard("rodian")));
    }

    private void deployPhaseWithInHand(VirtualTableScenario scn, String handKey) {
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("machine"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(scn.GetDSCard(handKey));
        scn.SkipToDSTurn(Phase.DEPLOY);
        for (int i = 1; i <= 10; i++) {
            scn.MoveCardsToTopOfDSForcePile(scn.GetDSFiller(i));
        }
        for (String key : new String[]{"praji", "blizzard1", "walker", "helmsman", "victory"}) {
            if (!key.equals(handKey)) {
                scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(key));
            }
        }
    }

    @Test
    public void ImperialWarMachineRevealsANonUniqueImperialPilotToDeployWithAVictoryClassStarDestroyer() {
        var scn = GetScenario();
        var machine = scn.GetDSCard("machine");
        var helmsman = scn.GetDSCard("helmsman");
        var victory = scn.GetDSCard("victory");
        deployPhaseWithInHand(scn, "helmsman");
        scn.DSUseCardAction(machine, "Reveal");
        scn.DSChooseCard(helmsman);
        scn.PassAllResponses();
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("blizzard1")));
        assertTrue(selectable(scn, scn.DS, scn.GetDSCard("walker")));
        scn.DSChooseCard(victory);
        scn.PassAllResponses();
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tatooine"), victory);
        assertTrue(scn.IsAboardAsPilot(victory, helmsman));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(machine, "Reveal"));
    }

    @Test
    public void ImperialWarMachineRevealsAWalkerToDeployWithANonUniqueImperialPilot() {
        var scn = GetScenario();
        var walker = scn.GetDSCard("walker");
        var helmsman = scn.GetDSCard("helmsman");
        deployPhaseWithInHand(scn, "walker");
        scn.DSUseCardAction(scn.GetDSCard("machine"), "Reveal");
        scn.DSChooseCard(walker);
        scn.PassAllResponses();
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("praji")));
        assertTrue(selectable(scn, scn.DS, helmsman));
    }

    @Test
    public void ImperialWarMachineIsNotOfferedForAUniquePilotOrAUniqueWalker() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("machine"));
        scn.MoveCardsToDSHand(scn.GetDSCard("praji"), scn.GetDSCard("blizzard1"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        while (scn.GetDSHandCount() > 2) {
            scn.MoveCardsToBottomOfDSReserveDeck((PhysicalCardImpl) scn.GetDSHand().getLast());
        }
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("machine"), "Reveal"));
    }

    /** The card search shows the whole Reserve Deck; is this card one that may be chosen? */
    private boolean selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; i++) {
            if (shown[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void ImperialWarMachineDeploysOnlyDuringYourDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("machine"));
        scn.MoveCardsToDSHand(scn.GetDSCard("helmsman"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("machine"), "Reveal"));
    }
}
