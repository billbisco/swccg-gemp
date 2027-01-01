package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The Planet That It's Farthest From */
public class Card_7_078_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_78"); // The Planet That It's Farthest From
                    put("tatooine", "1_127"); // Tatooine
                    put("dagobah", "4_84"); // Dagobah
                    put("yavin", "1_135"); // Yavin 4
                    put("bay", "1_136"); // Yavin 4: Docking Bay
                }},
                new HashMap<>() {{
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                    put("tie", "1_304"); // TIE Fighter
                    put("alter", "1_234"); // Alter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ThePlanetThatItsFarthestFromStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("The Planet That It's Farthest From", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private VirtualTableScenario GetSystems() {
        var scn = GetScenario();
        scn.StartGame();
        for (String name : new String[] {"tatooine", "dagobah", "yavin", "bay"})
            scn.MoveLocationToTable(scn.GetLSCard(name));
        return scn;
    }

    /** Light deploys the Effect on Tatooine, targeting the given system. */
    private VirtualTableScenario GetEffectDeployed(String target) {
        var scn = GetSystems();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("tatooine"), scn.GetLSCard("dagobah")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("yavin")));
        scn.LSChooseCard(scn.GetLSCard("tatooine"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("dagobah"), scn.GetLSCard("yavin")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("tatooine")));
        scn.LSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("tatooine"), scn.GetLSCard("card")));
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    /** The Force drain that Vader makes with a lightsaber that may add 1, at the Yavin 4 docking bay on Dark's next turn. */
    private int GetVadersForceDrain(String target) {
        var scn = GetEffectDeployed(target);
        scn.MoveCardsToLocation(scn.GetLSCard("bay"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSCard("bay"));
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void ThePlanetThatItsFarthestFromCancelsOpponentsForceDrainModifiersAtLocationRelatedToTarget() {
        assertEquals(1, GetVadersForceDrain("yavin"));
    }

    @Test
    public void ThePlanetThatItsFarthestFromDoesNotCancelModifiersElsewhere() {
        assertEquals(1 + 1, GetVadersForceDrain("dagobah"));
    }

    @Test
    public void ThePlanetThatItsFarthestFromMayNotDeployWithoutTatooineOrDagobahSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void ThePlanetThatItsFarthestFromRequiresAnotherSystemToTarget() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void ThePlanetThatItsFarthestFromCanceledWhenOpponentControlsThatSystem() {
        var scn = GetEffectDeployed("yavin");
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("tatooine"), scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.DRAW);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void ThePlanetThatItsFarthestFromIsImmuneToAlter() {
        var scn = GetEffectDeployed("yavin");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("motti"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }
}
