package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_11_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("camp", "11_21");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("cantina", "1_290");
                    put("jawa", "1_182");
                    put("labria", "1_184");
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
    public void TheCampStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("camp").getBlueprint();
        assertEquals("The Camp", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.EFFECT)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.EFFECT, Icon.TATOOINE, Icon.EPISODE_I)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void AssertDeployCost(String alien, boolean withJedi, int cost) {
        var scn = GetScenario();
        var card = scn.GetDSCard(alien);
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("camp"));
        if (withJedi) scn.MoveCardsToLocation(cantina, scn.GetLSCard("obiwan"));
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        scn.DSChooseCard(cantina);
        scn.PassAllResponses();
        assertAtLocation(cantina, card);
        assertEquals(cost, force - scn.GetDSForcePileCount());
    }

    // Labria deploys for 2, a Jawa for 1.
    @Test
    public void TheCampOpponentsUniqueAlienDeploysPlusOneOnTatooine() {
        AssertDeployCost("labria", false, 2 + 1);
    }

    @Test
    public void TheCampOpponentsNonUniqueAlienDeploysPlusTwoOnTatooine() {
        AssertDeployCost("jawa", false, 1 + 2);
    }

    @Test
    public void TheCampOpponentsUniqueAlienDeploysPlusTwoToSameTatooineSiteAsYourJedi() {
        AssertDeployCost("labria", true, 2 + 2);
    }

    @Test
    public void TheCampOpponentsNonUniqueAlienDeploysPlusFourToSameTatooineSiteAsYourJedi() {
        AssertDeployCost("jawa", true, 1 + 4);
    }
}
