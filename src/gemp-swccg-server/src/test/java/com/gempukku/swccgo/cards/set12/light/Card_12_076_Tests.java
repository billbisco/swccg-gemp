package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Coruscant: Jedi Council Chamber */
public class Card_12_076_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_76"); // Jedi Council Chamber
                    put("yoda", "12_35"); // Yoda, Senior Council Member
                    put("oldyoda", "4_2"); // Yoda
                    put("revolution", "1_62"); // Revolution
                }},
                new HashMap<>() {{
                    put("saber", "1_314"); // Dark Jedi Lightsaber
                    put("vaders", "1_324"); // Vader's Lightsaber
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JediCouncilChamberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Coruscant: Jedi Council Chamber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        assertEquals(3, card.getIconCount(Icon.LIGHT_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void JediCouncilChamberDeploysEpisodeOneYodaHereFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(7);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("yoda"), scn.GetLSCard("oldyoda"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("yoda"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("card"), scn.GetLSCard("yoda"));
    }

    @Test
    public void JediCouncilChamberIsImmuneToRevolution() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("revolution"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(5);
        scn.LSDeployCard(scn.GetLSCard("revolution"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("card")));
    }

    private int GetDrainWith(String saber, boolean chamberOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        if (chamberOnTable)
            scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard(saber));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard(saber), "Add 1");
        scn.PassAllResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void JediCouncilChamberCancelsForceDrainBonusesOfNonUniqueLightsabersEverywhere() {
        assertEquals(2, GetDrainWith("saber", false));
        assertEquals(1, GetDrainWith("saber", true));
        assertEquals(2, GetDrainWith("vaders", true));
    }
}
