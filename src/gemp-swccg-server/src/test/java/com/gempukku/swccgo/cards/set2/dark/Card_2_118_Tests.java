package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_2_118_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("gold5", "1_142");
                }},
                new HashMap<>() {{
                    put("effect", "2_118");
                    put("tie", "1_304");
                    put("pilot", "1_173");
                    put("destroyer", "1_302");
                }},
                10, 10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ComeWithMeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("effect").getBlueprint();

        assertEquals("Come With Me", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Pilots are often reassigned at the last minute for a variety of tactical reasons. Darth Vader ordered DS-61-2 and DS-61-3 to accompany him to the Battle of Yavin.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
    }

    private VirtualTableScenario playOnTieDrawing(int destiny) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("effect"), scn.GetDSCard("pilot"));
        scn.MoveCardsToLocation(system, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("effect"), scn.GetDSCard("tie"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void ComeWithMeTargetsOnlyStarfightersWithPermanentPilots() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        scn.StartGame();
        scn.MoveCardsToDSHand(effect);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"), scn.GetDSCard("destroyer"),
                scn.GetLSCard("xwing"), scn.GetLSCard("gold5"));
        scn.SkipToPhase(Phase.DEPLOY);

        scn.DSDeployCard(effect);
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("tie"), scn.GetLSCard("xwing")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("destroyer"), scn.GetLSCard("gold5")));
    }

    @Test
    public void ComeWithMeLeavesOpponentsStarfighterWithoutPowerOrAbility() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveCardsToDSHand(effect);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(3, scn.GetPower(xwing));
        assertEquals(1, scn.GetLSAbilityAtLocation(scn.GetDSStartingLocation()));

        scn.PrepareDSDestiny(3);
        scn.DSDeployCardAndPassResponses(effect, xwing);
        assertTrue(scn.IsAttachedTo(xwing, effect));
        assertEquals(0, scn.GetPower(xwing));
        assertEquals(0, scn.GetLSAbilityAtLocation(scn.GetDSStartingLocation()));
    }

    @Test
    public void ComeWithMeReplacesPermanentPilotWithOnePilotIfDestinyGreaterThanTwo() {
        var scn = playOnTieDrawing(3);
        var tie = scn.GetDSCard("tie");
        var pilot = scn.GetDSCard("pilot");
        assertTrue(scn.IsAttachedTo(tie, scn.GetDSCard("effect")));
        assertEquals(0, scn.GetPower(tie));

        scn.LSPass();
        scn.DSDeployCard(pilot);
        scn.DSChooseCard(tie);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(tie, pilot));
        assertEquals(4, scn.GetPower(tie));
    }

    @Test
    public void ComeWithMeIsLostIfDestinyEqualsTwo() {
        var scn = playOnTieDrawing(2);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("effect"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("tie")));
        assertEquals(1, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
    }
}
