package com.gempukku.swccgo.cards.set2281.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Sonic Bombardment (V): Master List version of 1281_17. */
public class Card_2281_2017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("precise", "7_99");
                    put("xwing", "1_146");
                    put("cannon", "7_162");
                }},
                new HashMap<>() {{
                    put("sonic", "2281_2017");
                    put("custom", "1_306");
                    put("dengar", "4_100");
                }},
                20, 20,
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
    public void SonicBombardmentVStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sonic").getBlueprint();

        assertEquals("Sonic Bombardment", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Opponent plays Precise Hit on the starship your alien pilots. */
    private void OpponentPlaysPreciseHit(VirtualTableScenario scn) {
        var system = scn.GetLSStartingLocation();
        var precise = scn.GetLSCard("precise");
        var xwing = scn.GetLSCard("xwing");
        var cannon = scn.GetLSCard("cannon");
        var custom = scn.GetDSCard("custom");

        scn.StartGame();
        scn.MoveCardsToLSHand(precise);
        scn.MoveCardsToDSHand(scn.GetDSCard("sonic"));
        scn.MoveCardsToLocation(system, xwing, custom);
        scn.BoardAsPilot(custom, scn.GetDSCard("dengar"));
        scn.AttachCardsTo(xwing, cannon);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.LSPlayUsedInterrupt(precise);
        scn.LSChooseCard(cannon);
        scn.LSChooseCard(custom);
        scn.PassCardPlayResponses();
    }

    @Test
    public void SonicBombardmentVCancelsOpponentsAttemptToModifyPowerOfAStarfighterPilotedByYourAlien() {
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var custom = scn.GetDSCard("custom");

        OpponentPlaysPreciseHit(scn);
        int power = scn.GetPower(custom);
        scn.DSPlayCard(sonic, "Cancel attempt to modify power");
        scn.PassAllResponses();

        assertEquals(power, scn.GetPower(custom));
        assertInZone(Zone.USED_PILE, sonic);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void SonicBombardmentVMayLetThePowerOfAStarfighterBeModified() {
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var custom = scn.GetDSCard("custom");

        OpponentPlaysPreciseHit(scn);
        int power = scn.GetPower(custom);
        assertTrue(scn.DSCardPlayAvailable(sonic, "Cancel attempt to modify power"));
        scn.DSPass();
        scn.PassAllResponses();

        assertEquals(power - 4, scn.GetPower(custom));
        assertInHand(sonic);
    }
}
