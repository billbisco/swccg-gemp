package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_232_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("pilot", "1_27");
                }},
                new HashMap<>() {{
                    put("turn", "1_232");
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
    public void WrongTurnStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("turn").getBlueprint();

        assertEquals("Wrong Turn", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void WrongTurnDeploysOnOpponentsSideOfTableForThreeForce() {
        var scn = GetScenario();
        var turn = scn.GetDSCard("turn");

        scn.StartGame();
        scn.MoveCardsToDSHand(turn);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(turn);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, turn);
        assertEquals(VirtualTableScenario.LS, turn.getZoneOwner());
        assertEquals(3, force - scn.GetDSForcePileCount());
    }

    /** Force used to deploy the card to Marketplace. */
    private int DeployCost(VirtualTableScenario scn, boolean lightSide, String name) {
        var turn = scn.GetDSCard("turn");
        scn.StartGame();
        scn.MoveCardsToSideOfTable(VirtualTableScenario.LS, turn);
        PhysicalCardImpl card = lightSide ? scn.GetLSCard(name) : scn.GetDSCard(name);
        scn.MoveCardsToHand(card);
        if (lightSide) {
            scn.EnsureLSForcePile(6);
            scn.SkipToLSTurn(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(card, scn.GetDSStartingLocation());
            return force - scn.GetLSForcePileCount();
        }
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(card, scn.GetDSStartingLocation());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void WrongTurnOpponentsWarriorsDeployPlusOne() {
        var scn = GetScenario();
        //test1: Luke, a warrior
        //test2: a Rebel who is no warrior
        //test3: your own warrior
        assertEquals(3 + 1, DeployCost(scn, true, "luke")); //test1
        assertEquals(2, DeployCost(GetScenario(), true, "pilot")); //test2
        assertEquals(6, DeployCost(GetScenario(), false, "vader")); //test3
    }
}
