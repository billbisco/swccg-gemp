package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_3_153_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("tyrant", "3_153");
                    put("beam", "2_115");
                    put("devastator", "1_301");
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
    public void TyrantStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tyrant").getBlueprint();

        assertEquals("Tyrant", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(6, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        assertEquals(2, card.getVehicleCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEATH_SQUADRON);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    private boolean CapturesXwingWithDestinyFour(String destroyer) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard(destroyer), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetDSCard(destroyer), scn.GetDSCard("beam"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("beam"));
        scn.PassAllResponses();
        return scn.GetLSCard("xwing").getOwner().equals(scn.DS);
    }

    @Test
    public void TyrantAddsOneToDestinyWhenUsingItsTractorBeam() {
        //the X-wing's defense value is 4
        assertTrue(CapturesXwingWithDestinyFour("tyrant"));
        assertFalse(CapturesXwingWithDestinyFour("devastator"));
    }
}
