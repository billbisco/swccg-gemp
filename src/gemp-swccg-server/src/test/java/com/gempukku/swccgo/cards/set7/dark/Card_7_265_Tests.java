package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** They're Coming In Too Fast! */
public class Card_7_265_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "109_2"); // Lando In Millennium Falcon
                    put("xwing", "1_146"); // X-wing
                    put("maneuvers", "1_70"); // A Few Maneuvers
                }},
                new HashMap<>() {{
                    put("card", "7_265"); // They're Coming In Too Fast!
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("cannon", "1_318"); // Ion Cannon
                    put("tieScout", "4_172"); // TIE Avenger
                    put("tieCannon", "7_324"); // SFS L-s9.3 Laser Cannons
                    put("pilot", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheyreComingInTooFastStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("They're Coming In Too Fast!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Your Star Destroyer, armed or not, and the Falcon with Lando (immune to attrition) are at these systems. */
    private VirtualTableScenario GetSystemScenario(boolean armed, boolean sameSystem, boolean xwingOnly) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"));
        if (armed)
            scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("cannon"));
        scn.MoveCardsToLocation(sameSystem ? system : scn.GetLSStartingLocation(), scn.GetLSCard(xwingOnly ? "xwing" : "falcon"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        return scn;
    }

    private float GetImmunity(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("falcon"));
    }

    @Test
    public void TheyreComingInTooFastTargetLosesAllImmunityToAttritionForRemainderOfTurn() {
        var scn = GetSystemScenario(true, true, false);
        float immunity = GetImmunity(scn);
        assertTrue(immunity > 0);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("falcon"));
        scn.PassAllResponses();
        assertEquals(0, GetImmunity(scn), VirtualTableScenario.epsilon);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.ACTIVATE);
        assertEquals(immunity, GetImmunity(scn), VirtualTableScenario.epsilon);
    }

    private boolean MayPlay(VirtualTableScenario scn) {
        return scn.DSCardPlayAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void TheyreComingInTooFastNeedsYourArmedStarshipWithATargetPresent() {
        assertTrue(MayPlay(GetSystemScenario(true, true, false)));
        assertFalse(MayPlay(GetSystemScenario(false, true, false)));
        assertFalse(MayPlay(GetSystemScenario(true, false, false)));
        assertFalse(MayPlay(GetSystemScenario(true, true, true))); // no immunity to lose
    }

    @Test
    public void TheyreComingInTooFastNeedsThatStarshipToBePiloted() {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        var tie = scn.GetDSCard("tieScout");
        scn.StartGame();
        scn.MoveCardsToLocation(system, tie, scn.GetLSCard("falcon"));
        scn.AttachCardsTo(tie, scn.GetDSCard("tieCannon"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(MayPlay(scn));
        scn.BoardAsPilot(tie, scn.GetDSCard("pilot"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(MayPlay(scn));
    }

    @Test
    public void TheyreComingInTooFastCancelsAFewManeuvers() {
        var scn = GetSystemScenario(true, true, true);
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLSHand(scn.GetLSCard("maneuvers"));
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("maneuvers"));
        scn.LSChooseCard(xwing);
        scn.DSPlayCard(scn.GetDSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertEquals(4, scn.GetManeuver(xwing));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
    }
}
