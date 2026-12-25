package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_209_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "209_23");
                    put("rogue", "206_7");
                    put("beach", "209_24");
                    put("leader", "1_29");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("trooper", "1_194");
                    
                    put("tie", "1_304");
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ScarifStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();
        assertEquals("Scarif", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private float DarkForceDrain(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.DS);
    }

    private VirtualTableScenario Table() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("tie"));
        return scn;
    }

    @Test
    public void ScarifReducesDarkSideForceDrainUnlessYourStarDestroyerIsHere() {
        var scn = Table();
        assertEquals(1, DarkForceDrain(scn), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("destroyer"));
        assertEquals(2, DarkForceDrain(scn), scn.epsilon);
        scn.GetDSCard("destroyer").setOwner(scn.LS);
        assertEquals(1, DarkForceDrain(scn), scn.epsilon);
    }

    @Test
    public void ScarifDoesNotReduceDarkSideForceDrainWhileYourImperialIsAtARelatedLocation() {
        var scn = Table();
        scn.MoveLocationToTable(scn.GetLSCard("beach"));
        scn.MoveCardsToLocation(scn.GetLSCard("beach"), scn.GetDSCard("trooper"));
        assertEquals(2, DarkForceDrain(scn), scn.epsilon);
        scn.GetDSCard("trooper").setOwner(scn.LS);
        assertEquals(1, DarkForceDrain(scn), scn.epsilon);
    }

    @Test
    public void ScarifMakesRogueOneImmuneToAttritionOnlyWhilePilotedByARebelHere() {
        var scn = GetScenario();
        var rogue = scn.GetLSCard("rogue");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), rogue);
        assertFalse(scn.IsImmuneToAttrition(rogue));
        scn.BoardAsPilot(rogue, scn.GetLSCard("leader"));
        assertTrue(scn.IsImmuneToAttrition(rogue));
    }
}
