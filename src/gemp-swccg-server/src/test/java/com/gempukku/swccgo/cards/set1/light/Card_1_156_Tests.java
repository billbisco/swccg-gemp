package com.gempukku.swccgo.cards.set1.light;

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

/** Leia's Sporting Blaster */
public class Card_1_156_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("r2", "2_14"); // R2-D2 (Artoo-Detoo)
                    put("card", "1_156"); // Leia's Sporting Blaster
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LeiasSportingBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Leia's Sporting Blaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    private int GetDeployCost(String target) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("luke"), scn.GetLSCard("r2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("r2")));
        scn.LSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard(target), scn.GetLSCard("card")));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void LeiasSportingBlasterCostsOneForceOnLeiaAndTwoOnAnotherWarrior() {
        assertEquals(1, GetDeployCost("leia"));
        assertEquals(2, GetDeployCost("luke"));
    }

    /** Admiral Motti's defense value is 3: a destiny of 5 hits, 4 does not. */
    private VirtualTableScenario Fire(String shooter, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(shooter), scn.GetDSCard("motti"));
        scn.AttachCardsTo(scn.GetLSCard(shooter), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(3, scn.GetDefense(scn.GetDSCard("motti")));
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("motti"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void LeiasSportingBlasterHitsIfDestinyMinusOneExceedsDefenseValue() {
        assertTrue(Fire("leia", 5).GetDSCard("motti").isHit());
        assertFalse(Fire("leia", 4).GetDSCard("motti").isHit());
    }

    @Test
    public void LeiasSportingBlasterMakesForfeitZeroOnlyIfFiredByLeia() {
        var leia = Fire("leia", 5);
        assertEquals(0, leia.GetForfeit(leia.GetDSCard("motti")));
        var luke = Fire("luke", 5);
        assertTrue(luke.GetForfeit(luke.GetDSCard("motti")) > 0);
    }
}
