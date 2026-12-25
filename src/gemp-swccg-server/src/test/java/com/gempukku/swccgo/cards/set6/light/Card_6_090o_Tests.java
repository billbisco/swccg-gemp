package com.gempukku.swccgo.cards.set6.light;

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

public class Card_6_090o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ax", "6_90o");
                    put("dash", "10_6");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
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
        var card = scn.GetLSCard("ax").getBlueprint();

        assertEquals("Vibro-Ax", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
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
        var ax = scn.GetLSCard("ax");
        var dash = scn.GetLSCard("dash");
        var rebel = scn.GetLSCard("rebel");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, dash, rebel);
        scn.MoveCardsToLSHand(ax);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        int power = scn.GetPower(dash);
        scn.LSDeployCard(ax);
        assertFalse(scn.LSHasCardChoiceAvailable(rebel));
        scn.LSChooseCard(dash);
        scn.PassAllResponses();
        assertEquals(dash, ax.getAttachedTo());
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertEquals(power + 1, scn.GetPower(dash));
    }

    private VirtualTableScenario FireAtStormtrooper(int destiny, int opponentsDestiny) {
        var scn = GetScenario();
        var ax = scn.GetLSCard("ax");
        var dash = scn.GetLSCard("dash");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, dash, trooper, vader);
        scn.AttachCardsTo(dash, ax);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareLSDestiny(destiny);
        scn.PrepareDSDestiny(opponentsDestiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(ax, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void VibroAxPrintedExcludesTargetFromBattleWhenPowerPlusDestinyIsMore() {
        //test1: 4 + 1 is more than 1 + 3
        var scn = FireAtStormtrooper(1, 3);
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");
        assertFalse(scn.IsParticipatingInBattle(trooper)); //test1
        assertTrue(scn.IsParticipatingInBattle(vader));
    }

    @Test
    public void VibroAxPrintedDoesNotExcludeTargetFromBattleWhenTotalsAreEqual() {
        //test1: 4 + 0 against 1 + 3
        var scn = FireAtStormtrooper(0, 3);
        var trooper = scn.GetDSCard("trooper");
        assertTrue(scn.IsParticipatingInBattle(trooper)); //test1
    }
}
