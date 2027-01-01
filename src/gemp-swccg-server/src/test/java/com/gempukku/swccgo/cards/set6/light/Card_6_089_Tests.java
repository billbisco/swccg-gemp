package com.gempukku.swccgo.cards.set6.light;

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

/** Mos Eisley Blaster */
public class Card_6_089_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alien", "6_42"); // Tamtel Skreej
                    put("warrior", "1_19"); // Luke Skywalker
                    put("card", "6_89"); // Mos Eisley Blaster
                }},
                new HashMap<>() {{
                    put("target", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MosEisleyBlasterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Mos Eisley Blaster", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void MosEisleyBlasterDeploysFreeOnTatooineOnAnAlienWarriorAndForOneForceElsewhere() {
        for (boolean tatooine : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var site = tatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
            scn.MoveCardsToLocation(site, scn.GetLSCard("alien"), scn.GetLSCard("warrior"));
            scn.MoveCardsToLSHand(scn.GetLSCard("card"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.EnsureLSForcePile(2);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCard(scn.GetLSCard("card"));
            assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("warrior")));
            scn.LSChooseCard(scn.GetLSCard("alien"));
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(scn.GetLSCard("alien"), scn.GetLSCard("card")));
            assertEquals(force - (tatooine ? 0 : 1), scn.GetLSForcePileCount());
        }
    }

    /** How much the shot with this destiny takes from the target's forfeit. */
    private int GetForfeitLoss(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var target = scn.GetDSCard("target");
        scn.MoveCardsToLocation(site, scn.GetLSCard("alien"), target);
        scn.AttachCardsTo(scn.GetLSCard("alien"), scn.GetLSCard("card"));
        assertEquals(6, scn.GetDefense(target));
        int forfeit = scn.GetForfeit(target);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertEquals(force, scn.GetLSForcePileCount());
        assertFalse(target.isHit());
        return forfeit - scn.GetForfeit(target);
    }

    @Test
    public void MosEisleyBlasterTargetIsForfeitMinusTwoIfDestinyPlusTwoExceedsDefenseValue() {
        assertEquals(2, GetForfeitLoss(6 - 1));
        assertEquals(0, GetForfeitLoss(6 - 2));
    }
}
