package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

/** Houjix */
public class Card_2_050_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_50"); // Houjix
                    put("trooper", "1_28"); // Rebel Trooper
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                    put("sunsdown", "1_230"); // Sunsdown
                    put("sense", "1_267"); // Sense
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HoujixStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Houjix", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEJARIK);
        }});
    }

    /** A Rebel Trooper alone loses a battle against Vader and Motti; he is forfeited if told so. */
    private VirtualTableScenario GetLostBattle(boolean forfeit) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("vader"), scn.GetDSCard("motti"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        if (forfeit) {
            scn.LSChooseCard(scn.GetLSCard("trooper"));
            for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses") && !IsOffered(scn); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }

    private boolean IsOffered(VirtualTableScenario scn) {
        return scn.LSDecisionAvailable("esponses") && scn.LSCardPlayAvailable(scn.GetLSCard("card"));
    }
    @Test
    public void HoujixMayNotCancelBattleDamageWhileYouHaveCardThatCanBeForfeited() {
        var scn = GetLostBattle(false);
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
        assertFalse(IsOffered(scn));
    }
    @Test
    public void HoujixCancelsSunsdown() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.AttachCardsTo(scn.GetLSCard("tatooine"), scn.GetDSCard("sunsdown"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"));
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetDSCard("sunsdown"))) scn.LSChooseCard(scn.GetDSCard("sunsdown"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("sunsdown"), scn.GetLSCard("card"));
    }

    @Test
    public void HoujixCancelsAllRemainingBattleDamageWhenNoCardsLeftToForfeitAndIsImmuneToSense() {
        var scn = GetLostBattle(true);
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("sense")));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(reserve, scn.GetLSReserveDeckCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));
    }
}
