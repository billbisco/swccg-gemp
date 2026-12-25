package com.gempukku.swccgo.cards.set2.light;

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

public class Card_2_032_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "2_32");
                    put("xwing", "1_146");
                    put("gold5", "1_142");
                    put("pilot", "1_4");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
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
    public void EjectEjectStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("effect").getBlueprint();

        assertEquals("Eject! Eject!", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("The Guidenhouser ejection seat has saved many pilots from their exploding starships. However, system malfunctions have sometimes caused spontaneous ejection.", card.getLore());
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

    private VirtualTableScenario playOnXwingDrawing(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("effect"), scn.GetLSCard("pilot"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("xwing"));
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("effect"), scn.GetLSCard("xwing"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void EjectEjectTargetsOnlyStarfightersWithPermanentPilots() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        scn.StartGame();
        scn.MoveCardsToLSHand(effect);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tie"), scn.GetLSCard("xwing"), scn.GetLSCard("gold5"));
        scn.SkipToLSTurn(Phase.DEPLOY);

        scn.LSDeployCard(effect);
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSCard("tie"), scn.GetLSCard("xwing")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("gold5")));
    }

    @Test
    public void EjectEjectLeavesOpponentsStarfighterWithoutPowerOrAbility() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveCardsToLSHand(effect);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), tie);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertEquals(1, scn.GetPower(tie));

        scn.PrepareLSDestiny(3);
        scn.LSDeployCardAndPassResponses(effect, tie);
        assertTrue(scn.IsAttachedTo(tie, effect));
        assertEquals(0, scn.GetPower(tie));
        assertEquals(0, scn.GetDSAbilityAtLocation(scn.GetLSStartingLocation()));
    }

    @Test
    public void EjectEjectReplacesPermanentPilotWithOnePilotIfDestinyGreaterThanTwo() {
        var scn = playOnXwingDrawing(3);
        var xwing = scn.GetLSCard("xwing");
        var pilot = scn.GetLSCard("pilot");
        assertTrue(scn.IsAttachedTo(xwing, scn.GetLSCard("effect")));
        assertEquals(0, scn.GetPower(xwing));

        scn.DSPass();
        scn.LSDeployCard(pilot);
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(xwing, pilot));
        assertEquals(6, scn.GetPower(xwing));
        assertEquals(4, scn.GetLSAbilityAtLocation(scn.GetLSStartingLocation()));
    }

    @Test
    public void EjectEjectIsLostIfDestinyEqualsTwo() {
        var scn = playOnXwingDrawing(2);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("effect"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("xwing")));
    }
}
