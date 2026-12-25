package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.ResponseSteps;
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

/** Talz */
public class Card_1_031_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("talz2", "1_31"); // Talz
                    put("card", "1_31"); // Talz
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("night", "1_225"); // Molator
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TalzStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Talz", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** Vader hit Luke with his lightsaber; the Talz may be forfeited in his place in the damage segment. */
    @Test
    public void TalzForfeitsInPlaceOfAHitCharacter() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var talz = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), luke, talz);
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
        scn.SkipToDamageSegment(false);
        ResponseSteps.passUntilOffered(scn, talz);
        scn.LSUseCardAction(talz);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertFalse(talz.getZone().isInPlay());
        assertFalse(luke.isHit());
        assertAtLocation(site, luke);
    }

    @Test
    public void TalzIsNotOfferedWithoutAHitCharacter() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetLSCard("card")));
    }
}
