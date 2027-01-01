package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

public class Card_6_180o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("ax", "6_180o");
                    put("nikto", "6_115");
                    put("trooper", "1_194");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void VibroAxPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ax").getBlueprint();

        assertEquals("Vibro-Ax", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.VIBRO_AX);
        }});
    }

    @Test
    public void VibroAxPrintedDeploysForThreeForceOnAlienWarriorAndAddsOneToPower() {
        var scn = GetScenario();
        var ax = scn.GetDSCard("ax");
        var nikto = scn.GetDSCard("nikto");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, nikto, trooper);
        scn.MoveCardsToDSHand(ax);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(ax);
        assertFalse(scn.DSHasCardChoiceAvailable(trooper));
        scn.DSChooseCard(nikto);
        scn.PassAllResponses();
        assertEquals(nikto, ax.getAttachedTo());
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertEquals(3, scn.GetPower(nikto));
    }

    private VirtualTableScenario FireAtRebelTrooper(int destiny, int opponentsDestiny) {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        var ax = scn.GetDSCard("ax");
        var nikto = scn.GetDSCard("nikto");
        var lsSite = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, nikto, rebel, luke);
        scn.AttachCardsTo(nikto, ax);
        scn.DSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareDSDestiny(destiny);
        scn.PrepareLSDestiny(opponentsDestiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(ax, "Fire");
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void VibroAxPrintedExcludesTargetFromBattleWhenPowerPlusDestinyIsMore() {
        //test1: 3 + 1 is more than 1 + 2
        var scn = FireAtRebelTrooper(1, 2);
        var rebel = scn.GetLSCard("rebel");
        var luke = scn.GetLSCard("luke");
        assertFalse(scn.IsParticipatingInBattle(rebel)); //test1
        assertTrue(scn.IsParticipatingInBattle(luke));
    }

    @Test
    public void VibroAxPrintedDoesNotExcludeTargetFromBattleWhenTotalsAreEqual() {
        //test1: 3 + 0 against 1 + 2
        var scn = FireAtRebelTrooper(0, 2);
        var rebel = scn.GetLSCard("rebel");
        assertTrue(scn.IsParticipatingInBattle(rebel)); //test1
    }
}
