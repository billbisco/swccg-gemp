package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Chewbacca, Protector */
public class Card_10_003_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "10_3"); // Chewbacca, Protector
                    put("tibrin", "6_87"); // Tibrin
                    put("leia", "1_17"); // Leia Organa
                    put("falcon", "1_143"); // Millennium Falcon
                    put("red5", "2_71"); // Red 5
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("veers", "3_87"); // General Veers
                    put("evazan", "1_172"); // Dr. Evazan
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ChewbaccaProtectorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Chewbacca, Protector", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getArmor(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
        assertEquals(Species.WOOKIEE, card.getSpecies());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.CHEWIE);
        }});
    }

    /** The Force used to deploy Chewbacca to Marketplace, with Leia there, at Chasm Walkway or not on table. */
    private int GetForceUsed(boolean leiaOnTable, boolean leiaThere) {
        var scn = GetScenario();
        scn.StartGame();
        if (leiaOnTable)
            scn.MoveCardsToLocation(leiaThere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("card"), scn.GetDSStartingLocation());
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void ChewbaccaProtectorDeploysForThreeLessToSameSiteAsLeia() {
        assertEquals(5 - 3, GetForceUsed(true, true));
        assertEquals(5, GetForceUsed(true, false));
        assertEquals(5, GetForceUsed(false, false));
    }

    private int GetPowerPiloted(String starship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard(starship));
        scn.BoardAsPilot(scn.GetLSCard(starship), scn.GetLSCard("card"));
        return scn.GetPower(scn.GetLSCard(starship));
    }

    @Test
    public void ChewbaccaProtectorAddsTwoToPowerOfAnythingHePilotsOrThreeIfFalcon() {
        assertEquals(3 + 2, GetPowerPiloted("red5"));
        assertEquals(3 + 3, GetPowerPiloted("falcon"));
    }

    /** Chewbacca is at Marketplace with Tarkin (power 4), Veers (power 3) and Luke; Dr. Evazan is at Chasm Walkway. */
    private VirtualTableScenario GetTargetScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("tarkin"), scn.GetDSCard("veers"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("evazan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void ChewbaccaProtectorCancelsGameTextOfOpponentsCharacterWithPowerLessThanFourOncePerTurn() {
        var scn = GetTargetScenario();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Cancel a character's game text");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("tarkin")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("evazan")));
        scn.LSChooseCard(scn.GetDSCard("veers"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("veers").isGameTextCanceled());
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.GetDSCard("veers").isGameTextCanceled());
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.GetDSCard("veers").isGameTextCanceled());
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void ChewbaccaProtectorMayNotTargetACharacterWithPowerFourOrMore() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("tarkin"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
