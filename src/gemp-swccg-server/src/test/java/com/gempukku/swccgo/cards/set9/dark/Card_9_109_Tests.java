package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_109_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("emperor", "9_109");
                    put("throne", "9_147");
                    put("bay", "9_145");
                    put("lightning", "9_136");
                    put("speeder", "1_310");
                    put("wastes", "1_293");
                    put("trooper", "1_194");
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
    public void EmperorPalpatineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("emperor").getBlueprint();

        assertEquals("Emperor Palpatine", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.SIDIOUS));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DARK_JEDI_MASTER);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.IMPERIAL);
            add(Icon.DARK_JEDI_MASTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void EmperorPalpatineNeverDeploysToSiteOpponentOccupies() {
        var scn = GetScenario();
        var emperor = scn.GetDSCard("emperor");
        var rebel = scn.GetLSCard("rebel");
        var market = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(emperor);
        scn.MoveCardsToLocation(market, rebel);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(emperor);
        assertFalse(scn.DSHasCardChoiceAvailable(market));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    /** Dark Side's move phase: the Emperor at the Throne Room, alone or aboard a vehicle; may he move next door? */
    private boolean MayMove(VirtualTableScenario scn, boolean occupied) {
        var emperor = scn.GetDSCard("emperor");
        var throne = scn.GetDSCard("throne");
        var bay = scn.GetDSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(throne);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(throne, emperor);
        if (occupied)
            scn.MoveCardsToLocation(bay, scn.GetLSCard("rebel"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.MOVE);
        return scn.DSMoveAvailable(emperor);
    }

    @Test
    public void EmperorPalpatineNeverMovesToSiteOpponentOccupies() {
        var scn = GetScenario();
        assertTrue(MayMove(scn, false));
        assertFalse(MayMove(GetScenario(), true));
    }

    @Test
    public void EmperorPalpatineNeverMovesAboardVehicleToSiteOpponentOccupies() {
        var scn = GetScenario();
        //test1: the vehicle may move there without him
        //test2: not with him aboard
        for (var aboard : new boolean[] {false, true}) {
            scn = GetScenario();
            var emperor = scn.GetDSCard("emperor");
            var speeder = scn.GetDSCard("speeder");
            var market = scn.GetDSStartingLocation();
            var wastes = scn.GetDSCard("wastes");
            scn.StartGame();
            scn.MoveLocationToTable(wastes);
            scn.MoveCardsToLocation(market, speeder);
            scn.BoardAsPilot(speeder, scn.GetDSCard("trooper"));
            if (aboard)
                scn.BoardAsPassenger(speeder, emperor);
            scn.MoveCardsToLocation(wastes, scn.GetLSCard("rebel"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(4);
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(!aboard, scn.DSMoveAvailable(speeder)); //test1 test2
        }
    }

    @Test
    public void EmperorPalpatineTakesForceLightningIntoHandFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        var emperor = scn.GetDSCard("emperor");
        var lightning = scn.GetDSCard("lightning");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), emperor);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(lightning);
        scn.DSUseCardAction(emperor);
        scn.DSChooseCard(lightning);
        scn.PassAllResponses();
        assertInHand(lightning);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(emperor));
    }

    @Test
    public void EmperorPalpatineIsImmuneToAttrition() {
        var scn = GetScenario();
        var emperor = scn.GetDSCard("emperor");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), emperor);
        assertTrue(scn.IsImmuneToAttrition(emperor));
    }
}
