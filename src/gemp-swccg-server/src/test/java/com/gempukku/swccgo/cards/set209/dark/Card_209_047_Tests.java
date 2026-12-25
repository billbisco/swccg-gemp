package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_209_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("assignment", "209_47");
                    put("avenger", "216_3");
                    put("vader", "1_168");
                    put("bay", "3_147");
                    put("commander", "2_91");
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
    public void DeathSquadronAssignmentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("assignment").getBlueprint();

        assertEquals("Death Squadron Assignment", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_9);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DeathSquadronAssignmentTakesCardWithDeathSquadronInLoreIntoHand() {
        var scn = GetScenario();
        var assignment = scn.GetDSCard("assignment");
        var avenger = scn.GetDSCard("avenger");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToDSHand(assignment);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(avenger, vader);
        scn.DSPlayCard(assignment, "Take card into hand");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(avenger);
        scn.PassAllResponses();
        assertInHand(avenger);
        assertInZone(Zone.TOP_OF_USED_PILE, assignment);
    }

    @Test
    public void DeathSquadronAssignmentDeploysImperialToHothLocation() {
        var scn = GetScenario();
        var assignment = scn.GetDSCard("assignment");
        var bay = scn.GetDSCard("bay");
        var commander = scn.GetDSCard("commander");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToDSHand(assignment);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.MoveCardsToTopOfDSReserveDeck(commander);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(assignment, "Deploy an Imperial");
        scn.PassAllResponses();
        scn.DSChooseCard(commander);
        scn.PassAllResponses();
        assertAtLocation(bay, commander);
        assertInZone(Zone.TOP_OF_LOST_PILE, assignment);
    }
}
