package com.gempukku.swccgo.cards.set8.light;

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

public class Card_8_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hope", "8_38");
                    put("scout", "6_41");
                    put("uniqueScout", "10_10");
                    put("wolfman", "1_30");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                    put("destinyFour", "1_24");
                }},
                new HashMap<>() {{
                    put("garindan", "1_177");
                    put("trooper", "1_194");
                    put("jundland", "1_293");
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
    public void IHopeShesAllRightStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hope").getBlueprint();

        assertEquals("I Hope She's All Right", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String LOSE_FORCE = "lose 1 Force";

    /** Light Side occupies two battleground sites with Rebel Troopers (destiny 1) and the Effect is on table. */
    private VirtualTableScenario hopeOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel2"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("hope"));
        return scn;
    }

    @Test
    public void IHopeShesAllRightMakesYourNonUniqueScoutsForfeitPlusOne() {
        var scn = hopeOnTable();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("scout"), scn.GetLSCard("uniqueScout"), scn.GetLSCard("wolfman"));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("scout")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("wolfman")));
        assertEquals(8, scn.GetForfeit(scn.GetLSCard("uniqueScout")));
        assertEquals(2, scn.GetForfeit(scn.GetLSCard("rebel")));
    }

    @Test
    public void IHopeShesAllRightMakesOpponentLoseOneForceOnceDuringEveryDrawPhase() {
        var scn = hopeOnTable();
        var hope = scn.GetLSCard("hope");
        scn.SkipToPhase(Phase.DRAW);
        int lost = scn.GetDSLostPileCount();
        scn.DSPass();
        scn.LSUseCardAction(hope, LOSE_FORCE);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        scn.DSPass();
        assertTrue(scn.AwaitingLSDrawPhaseActions());
        assertFalse(scn.LSCardActionAvailable(hope, LOSE_FORCE));
        scn.LSPass();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertEquals(lost + 1, scn.GetDSLostPileCount());

        scn.SkipToPhase(Phase.DRAW);
        assertTrue(scn.LSCardActionAvailable(hope, LOSE_FORCE));
    }

    @Test
    public void IHopeShesAllRightForceIsLostAtEndOfDrawPhaseIfNotDoneBefore() {
        var scn = hopeOnTable();
        scn.SkipToPhase(Phase.DRAW);
        int lost = scn.GetDSLostPileCount();
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    private boolean mayMakeOpponentLoseForceWith(String darkCharacter) {
        var scn = hopeOnTable();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(darkCharacter));
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDrawPhaseActions());
        return scn.LSCardActionAvailable(scn.GetLSCard("hope"), LOSE_FORCE);
    }

    @Test
    public void IHopeShesAllRightCausesNoLossIfOpponentsCharacterOfDestinyLessThanFourOccupiesBattlegroundSite() {
        assertFalse(mayMakeOpponentLoseForceWith("trooper"));
        //Garindan is destiny 4
        assertTrue(mayMakeOpponentLoseForceWith("garindan"));
    }

    @Test
    public void IHopeShesAllRightIsCanceledIfYouOccupyOnlyOneBattlegroundSiteWithDestinyLessThanFour() {
        var scn = hopeOnTable();
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("hope"));
        //an R2 unit has destiny 4 and does not count
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("rebel2"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("destinyFour"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("hope"));
    }
}
