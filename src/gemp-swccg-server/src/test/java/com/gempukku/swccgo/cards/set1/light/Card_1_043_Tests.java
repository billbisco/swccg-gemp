package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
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

/** Affect Mind */
public class Card_1_043_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_43"); // Affect Mind
                    put("copy", "1_43"); // Affect Mind
                    put("jedi", "1_21"); // Obi-Wan Kenobi
                    put("nonjedi", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("enemy", "1_168"); // Darth Vader
                    put("mook", "1_194"); // Stormtrooper
                    put("mook2", "1_194"); // Stormtrooper
                    put("mook3", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AffectMindStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Affect Mind", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void AffectMindDeploysOnlyOnYourJediForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jedi"), scn.GetLSCard("nonjedi"), scn.GetDSCard("enemy"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("copy"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("nonjedi")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("enemy")));
        scn.LSChooseCard(scn.GetLSCard("jedi"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("jedi"), scn.GetLSCard("card")));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("copy")));
    }

    @Test
    public void AffectMindReducesOpponentsTotalAbilityByTwoAtSiteUnlessOpponentsDarkJediPresent() {
        var scn = GetScenario();
        //test1: reduced by 2; test2: not reduced for you; test3: not while the opposing one is present
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("jedi"), scn.GetDSCard("mook"), scn.GetDSCard("mook2"), scn.GetDSCard("mook3"));
        assertEquals(3, scn.GetDSAbilityAtLocation(site));
        scn.AttachCardsTo(scn.GetLSCard("jedi"), scn.GetLSCard("card"));
        assertEquals(3 - 2, scn.GetDSAbilityAtLocation(site)); //test1
        assertEquals(6, scn.GetLSAbilityAtLocation(site)); //test2
        scn.MoveCardsToLocation(site, scn.GetDSCard("enemy"));
        assertEquals(3 + 6, scn.GetDSAbilityAtLocation(site)); //test3
    }
}
