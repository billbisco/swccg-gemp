package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Gragra */
public class Card_11_058_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("leia", "1_17"); // Leia Organa
                    put("threepio", "1_5"); // C-3PO (See-Threepio)
                }},
                new HashMap<>() {{
                    put("card", "11_58"); // Gragra
                    put("espa", "11_93"); // Tatooine: Mos Espa
                    put("trooper", "1_194"); // Stormtrooper
                    put("r1", "1_192"); // R1-G4 (Arone-Geefour)
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GragraStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Gragra", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        assertEquals(Species.SWOKES_SWOKES, card.getSpecies());
    }

    @Test
    public void GragraPowerPlusTwoAtMosEspa() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("espa"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(2, scn.GetPower(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSCard("espa"), scn.GetDSCard("card"));
        assertEquals(2 + 2, scn.GetPower(scn.GetDSCard("card")));
    }

    /** Light Side deploys the given character to a site, with Gragra at the Dark Side starting location. */
    private void DeployWithGragraAtMarketplace(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl site, int lightForce) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("threepio"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(8);
        scn.EnsureDSForcePile(2);
        scn.LSDeployCard(character);
        scn.LSChooseCard(site);
        scn.PassForceUseResponses();
        scn.DrainLSForcePileTo(lightForce);
    }

    @Test

    public void GragraUsesOneForceSoOpponentMustUseTwoForceOrReturnCardJustDeployedOncePerTurn() {

        var scn = GetScenario();
        DeployWithGragraAtMarketplace(scn, scn.GetLSCard("luke"), scn.GetDSStartingLocation(), 5);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Return");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSExpectDecision("Choose effect");
        scn.LSChooseOption("Use 2 Force");
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSForcePileCount());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("leia"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void GragraReturnsCardToHandWithoutChoiceWhenOpponentCannotUseTwoForce() {
        var scn = GetScenario();
        DeployWithGragraAtMarketplace(scn, scn.GetLSCard("luke"), scn.GetDSStartingLocation(), 1);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Return");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("luke"));
        assertEquals(1, scn.GetLSForcePileCount());
    }

    @Test
    public void GragraDoesNotTargetCardWithoutAbilityOrCardDeployedElsewhere() {
        var scn = GetScenario();
        DeployWithGragraAtMarketplace(scn, scn.GetLSCard("threepio"), scn.GetDSStartingLocation(), 5);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn = GetScenario();
        DeployWithGragraAtMarketplace(scn, scn.GetLSCard("luke"), scn.GetLSStartingLocation(), 5);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
