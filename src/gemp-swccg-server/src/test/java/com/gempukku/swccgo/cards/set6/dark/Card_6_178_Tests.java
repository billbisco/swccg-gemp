package com.gempukku.swccgo.cards.set6.dark;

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

/** Mos Eisley Blaster (Dark) */
public class Card_6_178_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("target", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("alien", "5_91"); // Boba Fett
                    put("warrior", "1_168"); // Darth Vader
                    put("card", "6_178"); // Mos Eisley Blaster
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MosEisleyBlasterDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Mos Eisley Blaster", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    @Test
    public void MosEisleyBlasterDarkDeploysFreeOnTatooineOnAnAlienWarriorAndForOneForceElsewhere() {
        for (boolean tatooine : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var site = tatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetDSCard("alien"), scn.GetDSCard("warrior"));
            scn.MoveCardsToDSHand(scn.GetDSCard("card"));
            scn.SkipToDSTurn(Phase.DEPLOY);
            scn.EnsureDSForcePile(2);
            int force = scn.GetDSForcePileCount();
            scn.DSDeployCard(scn.GetDSCard("card"));
            assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("warrior")));
            scn.DSChooseCard(scn.GetDSCard("alien"));
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(scn.GetDSCard("alien"), scn.GetDSCard("card")));
            assertEquals(force - (tatooine ? 0 : 1), scn.GetDSForcePileCount());
        }
    }

    /** How much the shot with this destiny takes from the target's forfeit. */
    private int GetForfeitLoss(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var target = scn.GetLSCard("target");
        scn.MoveCardsToLocation(site, scn.GetDSCard("alien"), target);
        scn.AttachCardsTo(scn.GetDSCard("alien"), scn.GetDSCard("card"));
        assertEquals(4, scn.GetDefense(target));
        int forfeit = scn.GetForfeit(target);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        assertFalse(target.isHit());
        return forfeit - scn.GetForfeit(target);
    }

    @Test
    public void MosEisleyBlasterDarkTargetIsForfeitMinusTwoIfDestinyPlusTwoExceedsDefenseValue() {
        assertEquals(2, GetForfeitLoss(4 - 1));
        assertEquals(0, GetForfeitLoss(4 - 2));
    }
}
