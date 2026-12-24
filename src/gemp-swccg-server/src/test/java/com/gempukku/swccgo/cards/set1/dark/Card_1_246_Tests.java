package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_1_246_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("ls_cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("alert", "1_246");
                    put("stormtrooper", "1_194");
                    put("stormtrooper2", "1_194");
                    put("stormtrooper3", "1_194");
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
    public void FullScaleAlertStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("alert").getBlueprint();

        assertEquals("Full Scale Alert", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void playWithDestiny(VirtualTableScenario scn, int destiny) {
        var alert = scn.GetDSCard("alert");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var stormtrooper2 = scn.GetDSCard("stormtrooper2");
        var stormtrooper3 = scn.GetDSCard("stormtrooper3");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var ls_cantina = scn.GetLSCard("ls_cantina");

        scn.StartGame();
        scn.MoveLocationToTable(ls_cantina);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), stormtrooper, stormtrooper2, stormtrooper3, vader);
        scn.MoveCardsToLocation(ls_cantina, luke, han);
        scn.MoveCardsToDSHand(alert);
        scn.DSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(alert);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, alert);
        scn.SkipToPhase(Phase.MOVE);
    }

    @Test
    public void FullScaleAlertBlocksOpponentsMovementExceptSmugglersIfDestinyIsLessThanNumberOfStormtroopers() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");

        playWithDestiny(scn, 2);
        assertFalse(scn.LSMoveAvailable(luke));
        assertTrue(scn.LSMoveAvailable(han));
    }

    @Test
    public void FullScaleAlertDoesNothingIfDestinyEqualsNumberOfStormtroopers() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        playWithDestiny(scn, 3);
        assertTrue(scn.LSMoveAvailable(luke));
    }
}
