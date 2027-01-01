package com.gempukku.swccgo.cards.set11.dark;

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

/** Maul's Lightsaber */
public class Card_11_099_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("lev", "6_79"); // Weapon Levitation
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul
                    put("vader", "1_168"); // Darth Vader
                    put("card", "11_99"); // Maul's Lightsaber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MaulsLightsaberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Maul's Lightsaber", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.TATOOINE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LIGHTSABER);
        }});
    }

    @Test
    public void MaulsLightsaberDeploysOnMaulOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCard(scn.GetDSCard("maul"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("maul"), scn.GetDSCard("card")));
    }

    @Test
    public void MaulsLightsaberMayAddOneToAForceDrain() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"));
        scn.AttachCardsTo(scn.GetDSCard("maul"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        int life = scn.GetLSLifeForceRemaining();
        int drain = Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, scn.DS));
        scn.DSForceDrainAt(site);
        ResponseSteps.passUntilOffered(scn, scn.GetDSCard("card"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        for (int i = 0; i <= drain; ++i) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(life - drain - 1, scn.GetLSLifeForceRemaining());
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    /** Luke's defense value is 4. */
    private VirtualTableScenario Fire(int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("maul"), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(4, scn.GetDefense(scn.GetLSCard("luke")));
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void MaulsLightsaberHitsAndMakesForfeitZeroIfTheTwoDestinyExceedDefenseValue() {
        var hit = Fire(2, 3);
        assertTrue(hit.GetLSCard("luke").isHit());
        assertEquals(0, hit.GetForfeit(hit.GetLSCard("luke")));
        var miss = Fire(1, 3);
        assertFalse(miss.GetLSCard("luke").isHit());
        assertTrue(miss.GetForfeit(miss.GetLSCard("luke")) > 0);
    }

    @Test
    public void MaulsLightsaberMayNotBeStolenWhileOnMaul() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard("obi"));
        scn.AttachCardsTo(scn.GetDSCard("maul"), scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("lev"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetLSCard("lev")));
    }
}
