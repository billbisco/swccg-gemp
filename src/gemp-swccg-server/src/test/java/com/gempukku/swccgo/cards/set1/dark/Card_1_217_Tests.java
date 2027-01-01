package com.gempukku.swccgo.cards.set1.dark;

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

/** I Find Your Lack Of Faith Disturbing */
public class Card_1_217_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("enemy", "1_21"); // Obi-Wan Kenobi
                    put("mook", "1_28"); // Rebel Trooper
                    put("mook2", "1_28"); // Rebel Trooper
                    put("mook3", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "1_217"); // I Find Your Lack Of Faith Disturbing
                    put("copy", "1_217"); // I Find Your Lack Of Faith Disturbing
                    put("jedi", "1_168"); // Darth Vader
                    put("nonjedi", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IFindYourLackOfFaithDisturbingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("I Find Your Lack Of Faith Disturbing", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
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
    public void IFindYourLackOfFaithDisturbingDeploysOnlyOnYourDarkJediForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jedi"), scn.GetDSCard("nonjedi"), scn.GetLSCard("enemy"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("copy"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("nonjedi")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("enemy")));
        scn.DSChooseCard(scn.GetDSCard("jedi"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("jedi"), scn.GetDSCard("card")));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("copy")));
    }

    @Test
    public void IFindYourLackOfFaithDisturbingReducesOpponentsTotalAbilityByTwoAtSiteUnlessOpponentsJediPresent() {
        var scn = GetScenario();
        //test1: reduced by 2; test2: not reduced for you; test3: not while the opposing one is present
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("jedi"), scn.GetLSCard("mook"), scn.GetLSCard("mook2"), scn.GetLSCard("mook3"));
        assertEquals(3, scn.GetLSAbilityAtLocation(site));
        scn.AttachCardsTo(scn.GetDSCard("jedi"), scn.GetDSCard("card"));
        assertEquals(3 - 2, scn.GetLSAbilityAtLocation(site)); //test1
        assertEquals(6, scn.GetDSAbilityAtLocation(site)); //test2
        scn.MoveCardsToLocation(site, scn.GetLSCard("enemy"));
        assertEquals(3 + 6, scn.GetLSAbilityAtLocation(site)); //test3
    }
}
