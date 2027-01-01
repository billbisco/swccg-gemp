package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Finalizer */
public class Card_204_054_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "204_54");
                    put("jakku", "204_51");
                    put("tatooine", "1_289");
                    put("sftie", "209_52");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FinalizerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Finalizer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(13, card.getDeployCost(), scn.epsilon);
        assertEquals(10, card.getPower(), scn.epsilon);
        assertEquals(8, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(13, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.FIRST_ORDER);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.RESURGENT_CLASS_STAR_DESTROYER);
        }});
    }

    /** The Force used to deploy the Finalizer to this system. */
    private int GetDeployCost(boolean episodeVII) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("jakku"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(15);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        var system = episodeVII ? scn.GetDSCard("jakku") : scn.GetDSCard("tatooine");
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(system);
        scn.PassAllResponses();
        assertAtLocation(system, scn.GetDSCard("card"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void FinalizerDeploysForFourLessToEpisodeVIISystems() {
        assertEquals(13 - 4, GetDeployCost(true));
        assertEquals(13, GetDeployCost(false));
    }

    @Test
    public void FinalizerAddsOneToForceDrainsAtEpisodeVIISystemsAndIsImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("jakku"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        float jakku = GetForceDrain(scn, scn.GetDSCard("jakku"));
        float tatooine = GetForceDrain(scn, scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("jakku"), scn.GetDSCard("card"));
        assertEquals(jakku + 1, GetForceDrain(scn, scn.GetDSCard("jakku")), scn.epsilon);
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSCard("jakku")));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.game().getGameState(), scn.GetDSCard("card")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("card"));
        assertEquals(tatooine, GetForceDrain(scn, scn.GetDSCard("tatooine")), scn.epsilon);
    }

    private float GetForceDrain(VirtualTableScenario scn, PhysicalCardImpl system) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.game().getGameState(), system, scn.DS);
    }

    @Test
    public void FinalizerCarriesOnlyFirstOrderStarfighters() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("jakku"));
        scn.MoveCardsToLocation(scn.GetDSCard("jakku"), scn.GetDSCard("card"));
        assertTrue(Filters.hasAvailableStarfighterOrTIECapacity(scn.GetDSCard("sftie")).accepts(scn.game(), scn.GetDSCard("card")));
        assertFalse(Filters.hasAvailableStarfighterOrTIECapacity(scn.GetDSCard("tie")).accepts(scn.game(), scn.GetDSCard("card")));
    }
}
