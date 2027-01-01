package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_247_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("dune", "1_130");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("gravel", "1_247");
                    put("mos", "1_295");
                    put("trooper", "1_194");
                }},
                40, 40,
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
    public void GravelStormStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gravel").getBlueprint();

        assertEquals("Gravel Storm", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
    }

    private void strike(VirtualTableScenario scn, int destiny) {
        var mos = scn.GetDSCard("mos");
        var gravel = scn.GetDSCard("gravel");
        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(gravel);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(gravel, "Target a character");
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
    }


    @Test
    public void GravelStormMakesTargetLostWithDestinyGreaterThanAbility() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        strike(scn, 4);
        assertInZone(Zone.LOST_PILE, han); //ability 3
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("gravel"));
    }

    @Test
    public void GravelStormFailsWithDestinyEqualToAbility() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        strike(scn, 3);
        assertAtLocation(scn.GetDSCard("mos"), han);
    }

    @Test
    public void GravelStormTargetsOnlyOpponentsCharactersAtTheNamedSites() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var dune = scn.GetLSCard("dune");
        var rebel = scn.GetLSCard("rebel");
        var gravel = scn.GetDSCard("gravel");
        var mos = scn.GetDSCard("mos");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLocation(mos, han, trooper);
        scn.MoveCardsToLocation(dune, rebel);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToDSHand(gravel);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(gravel, "Target a character");
        assertTrue(scn.DSHasCardChoicesAvailable(han, rebel));
        assertTrue(scn.DSHasCardChoicesNotAvailable(luke, trooper));
    }

    @Test
    public void GravelStormCannotBePlayedWithNobodyAtTheNamedSites() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var gravel = scn.GetDSCard("gravel");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToDSHand(gravel);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(gravel));
    }
}
