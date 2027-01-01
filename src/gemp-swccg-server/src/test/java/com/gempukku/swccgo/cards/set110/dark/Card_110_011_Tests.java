package com.gempukku.swccgo.cards.set110.dark;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Mara Jade's Lightsaber */
public class Card_110_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("mara", "200_74"); // Arica (V)
                    put("vader", "1_168"); // Darth Vader
                    put("card", "110_11"); // Mara Jade's Lightsaber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MaraJadesLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Mara Jade's Lightsaber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void MaraJadesLightsaberDeploysOnMaraJadeForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mara"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("mara"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("mara"), scn.GetDSCard("card")));
    }

    @Test
    public void MaraJadesLightsaberMayAddOneToAForceDrain() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("mara"));
        scn.AttachCardsTo(scn.GetDSCard("mara"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        int life = scn.GetLSLifeForceRemaining();
        int drain = Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, scn.DS));
        scn.DSForceDrainAt(site);
        ResponseSteps.passUntilOffered(scn, scn.GetDSCard("card"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        while (scn.AwaitingLSForceLossPayment()) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(life - drain - 1, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void MaraJadesLightsaberHitsForFreeAndMakesForfeitZeroIfTwoDestinyExceedDefenseValue() {
        for (int second : new int[]{3, 2}) {
            var scn = GetScenario();
            scn.StartGame();
            var site = scn.GetDSStartingLocation();
            var luke = scn.GetLSCard("luke");
            scn.MoveCardsToLocation(site, scn.GetDSCard("mara"), luke);
            scn.AttachCardsTo(scn.GetDSCard("mara"), scn.GetDSCard("card"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.PassAllResponses();
            assertEquals(4, scn.GetDefense(luke));
            int force = scn.GetDSForcePileCount();
            scn.PrepareDSDestiny(second);
            scn.PrepareDSDestiny(2);
            scn.DSUseCardAction(scn.GetDSCard("card"));
            scn.DSChooseCard(luke);
            scn.PassAllResponses();
            assertEquals(force, scn.GetDSForcePileCount());
            assertEquals(second == 3, luke.isHit());
            assertEquals(second == 3, scn.GetForfeit(luke) == 0);
        }
    }
}
