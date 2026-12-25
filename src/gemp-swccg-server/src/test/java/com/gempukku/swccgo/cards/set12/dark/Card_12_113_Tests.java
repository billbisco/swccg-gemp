package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Orn Free Taa */
public class Card_12_113_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "12_113"); // Orn Free Taa
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                    put("motti", "1_164"); // Admiral Motti
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OrnFreeTaaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Orn Free Taa", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getPolitics(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(Species.TWILEK, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SENATOR);
            add(Keyword.TAX_COLLECTOR);
        }});
    }

    @Test
    public void OrnFreeTaaHasTaxationAndWealthAgendas() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertTrue(Filters.taxation_agenda.accepts(scn.game(), scn.GetDSCard("card")));
        assertTrue(Filters.wealth_agenda.accepts(scn.game(), scn.GetDSCard("card")));
        assertFalse(Filters.trade_agenda.accepts(scn.game(), scn.GetDSCard("card")));
    }

    /** Dark Side has just drawn a battle destiny of 5 at Marketplace. */
    private VirtualTableScenario GetDrawn(boolean atSenate) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToLocation(atSenate ? scn.GetDSCard("senate") : scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("motti"), scn.GetDSCard("trooper"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
        return scn;
    }

    @Test
    public void OrnFreeTaaTakesJustDrawnBattleDestinyIntoHandInSenateMajority() {
        var scn = GetDrawn(true);
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take destiny card into hand");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetDSHandCount());
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    @Test
    public void OrnFreeTaaMayNotTakeBattleDestinyWithoutSenateMajority() {
        var scn = GetDrawn(false);
        assertFalse(scn.ActionAvailable(scn.DS, scn.GetDSCard("card"), "Take destiny card"));
    }

    @Test
    public void OrnFreeTaaUsesForceEqualToOpponentsForcePileToReturnToUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(2);
        scn.EnsureDSForcePile(2);
        int force = scn.GetDSForcePileCount();
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Place in Used Pile");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void OrnFreeTaaMayNotReturnToUsedPileWithTooLittleForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.DrainDSForcePileTo(1);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
