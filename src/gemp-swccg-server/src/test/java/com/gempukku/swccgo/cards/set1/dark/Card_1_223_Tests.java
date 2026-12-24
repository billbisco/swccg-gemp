package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.ForfeitModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_223_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("calling", "1_223");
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
    public void LukeLuuuukeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("calling").getBlueprint();

        assertEquals("Luke? Luuuuke!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side deploys the Effect on the Marketplace, targeting the character at the Chasm Walkway. */
    private void Deploy(VirtualTableScenario scn, PhysicalCardImpl target) {
        var calling = scn.GetDSCard("calling");
        var market = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), target);
        scn.MoveCardsToDSHand(calling);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(calling);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.DSChooseCard(market);
        scn.DSChooseCard(target);
        scn.PassAllResponses();
    }

    @Test
    public void LukeLuuuukeTargetRebelIsPowerAndForfeitMinusOne() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var calling = scn.GetDSCard("calling");
        Deploy(scn, han);
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), calling));
        assertEquals(han.getBlueprint().getPower().intValue() - 1, scn.GetPower(han));
        assertEquals(han.getBlueprint().getForfeit().intValue() - 1, scn.GetForfeit(han));
    }

    @Test
    public void LukeLuuuukeLukeIsPowerAndForfeitMinusThree() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        Deploy(scn, luke);
        assertEquals(0, scn.GetPower(luke));
        assertEquals(4, scn.GetForfeit(luke));
    }

    @Test
    public void LukeLuuuukeRebelIsLostIfForfeitReachesZero() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var calling = scn.GetDSCard("calling");
        Deploy(scn, luke);
        scn.ApplyAdHocModifier(new ForfeitModifier(calling, luke, -3));
        scn.SkipToPhase(Phase.BATTLE);
        assertAtLocation(scn.GetLSStartingLocation(), luke);
        scn.ApplyAdHocModifier(new ForfeitModifier(calling, luke, -1));
        scn.SkipToPhase(Phase.MOVE);
        assertInZone(Zone.LOST_PILE, luke);
    }

    @Test
    public void LukeLuuuukeIsCanceledWhenReachedByTarget() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var calling = scn.GetDSCard("calling");
        Deploy(scn, luke);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.SkipToPhase(Phase.BATTLE);
        assertInZone(Zone.LOST_PILE, calling);
        assertEquals(3, scn.GetPower(luke));
    }
}
