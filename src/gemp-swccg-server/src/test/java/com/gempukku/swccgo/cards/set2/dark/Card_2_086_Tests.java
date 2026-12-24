package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("gunner", "2_86");
                    put("gunner2", "2_86");
                    put("warroom", "1_287");
                    put("deathstar", "2_143");
                    put("ignition", "2_130");
                    put("superlaser", "2_161");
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
    public void DeathStarGunnerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gunner").getBlueprint();

        assertEquals("Death Star Gunner", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUNNER);
        }});
    }

    /** The two gunners are at the given site; Superlaser and Vader are in the Reserve Deck. */
    private void Setup(VirtualTableScenario scn, PhysicalCardImpl site) {
        var gunner = scn.GetDSCard("gunner");
        var gunner2 = scn.GetDSCard("gunner2");
        var warroom = scn.GetDSCard("warroom");
        var deathstar = scn.GetDSCard("deathstar");
        var superlaser = scn.GetDSCard("superlaser");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(warroom);
        scn.MoveCardsToLocation(site, gunner, gunner2);
        scn.MoveCardsToBottomOfDSReserveDeck(superlaser, vader);
    }

    @Test
    public void DeathStarGunnerCumulativelyAddsTwoToTotalOfCommencePrimaryIgnitionWhileOnDeathStar() {
        var scn = GetScenario();
        var gunner2 = scn.GetDSCard("gunner2");
        var ignition = scn.GetDSCard("ignition");
        //test1: two gunners on the Death Star
        //test2: one of them elsewhere
        Setup(scn, scn.GetDSCard("warroom"));
        scn.MoveCardsToDSHand(ignition);
        assertEquals(4, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), ignition, 0), scn.epsilon); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), gunner2);
        assertEquals(2, scn.game().getModifiersQuerying().getEpicEventCalculationTotal(scn.gameState(), ignition, 0), scn.epsilon); //test2
    }

    @Test
    public void DeathStarGunnerMayBePlacedInUsedPileToTakeSuperlaserIntoHandDuringYourControlPhaseWhileOnDeathStar() {
        var scn = GetScenario();
        var gunner = scn.GetDSCard("gunner");
        var superlaser = scn.GetDSCard("superlaser");
        var vader = scn.GetDSCard("vader");

        Setup(scn, scn.GetDSCard("warroom"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(gunner, "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(Selectable(scn, VirtualTableScenario.DS, superlaser));
        assertFalse(Selectable(scn, VirtualTableScenario.DS, vader));
        scn.DSChooseCard(superlaser);
        scn.PassAllResponses();
        assertInHand(superlaser);
        assertInZone(Zone.TOP_OF_USED_PILE, gunner);
    }

    @Test
    public void DeathStarGunnerCannotTakeSuperlaserIntoHandWhileNotOnDeathStar() {
        var scn = GetScenario();
        var gunner = scn.GetDSCard("gunner");

        Setup(scn, scn.GetDSStartingLocation());
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(gunner));
    }

    /** Whether the card is among those the player may choose from the cards shown. */
    private boolean Selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; ++i) {
            if (shown[i].equals(card.getBlueprintId(true)) && selectable[i].equals("true"))
                return true;
        }
        return false;
    }
}
