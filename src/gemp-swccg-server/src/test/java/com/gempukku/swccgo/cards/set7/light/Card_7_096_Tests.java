package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_096_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("system", "1_127");
                    put("corvette", "1_140");
                    put("cannon", "1_159");
                    put("kessel", "1_126");
                    put("card", "7_96");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void OnTargetStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();
        assertEquals("On Target", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
    }


    private VirtualTableScenario shipsTogether(boolean armed) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("corvette"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        if (armed) {
    scn.AttachCardsTo(scn.GetLSCard("corvette"), scn.GetLSCard("cannon"));
}
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        return scn;
    }

    private void targetDestroyer(VirtualTableScenario scn) {
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("destroyer"));
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void OnTargetTargetCannotMoveUntilEndOfYourNextTurn() {
        var scn = GetScenario();
        scn = shipsTogether(true);
        targetDestroyer(scn);
        scn.DSActivateForceCheat(6);
        scn.SkipToDSTurn(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(scn.GetDSCard("destroyer")));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(scn.GetDSCard("destroyer")));
    }

    @Test
    public void OnTargetTargetsPilotsMayNotApplyAbilityTowardBattleDestiny() {
        var scn = GetScenario();
        scn = shipsTogether(true);
        targetDestroyer(scn);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("system"));
        scn.SkipToPowerSegment();
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void OnTargetDestroyerDrawsBattleDestinyWhenNotTargeted() {
        var scn = GetScenario();
        scn = shipsTogether(true);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("system"));
        scn.SkipToPowerSegment();
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void OnTargetNeedsCapitalStarshipArmedWithStarshipWeapon() {
        var scn = GetScenario();
        scn = shipsTogether(false);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
