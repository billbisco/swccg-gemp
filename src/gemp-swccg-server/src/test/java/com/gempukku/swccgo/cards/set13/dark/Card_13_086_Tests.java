package com.gempukku.swccgo.cards.set13.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Secret Plans */
public class Card_13_086_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gran", "6_17"); // Gran
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "13_86"); // Secret Plans
                    put("trooper", "1_194"); // Stormtrooper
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
    public void SecretPlansStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Secret Plans", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SecretPlansLetsOpponentUseForceToRetrieve() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        Retrieve(scn, 3);
        int force = scn.GetLSForcePileCount();
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.LSChooseOption("Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, luke);
    }

    @Test
    public void SecretPlansCancelsRetrievalWhenOpponentDeclinesToUseForce() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        Retrieve(scn, 3);
        int force = scn.GetLSForcePileCount();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, luke);
    }

    @Test
    public void SecretPlansCancelsRetrievalWhenOpponentHasNoForceToUse() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        Retrieve(scn, 0);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertInZone(Zone.TOP_OF_LOST_PILE, luke);
    }

    private void Retrieve(VirtualTableScenario scn, int force) {
        var card = scn.GetDSCard("card");
        var gran = scn.GetLSCard("gran");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(card);
        scn.MoveCardsToLocation(dsSite, gran, scn.GetDSCard("trooper"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        scn.EnsureLSForcePile(force);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainLSForcePileTo(force);
        scn.DSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        scn.LSUseCardAction(gran, "Retrieve 1 Force");
        scn.PassAllResponses();
    }
}
