package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** This Is Still Wrong */
public class Card_5_157_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "1_17"); // Leia Organa
                    put("han", "1_11"); // Han Solo
                    put("like", "4_62"); // This Is More Like It
                    put("luke", "1_19"); // Luke Skywalker
                    put("farm", "1_132"); // Tatooine: Lars' Moisture Farm
                }},
                new HashMap<>() {{
                    put("card", "5_157"); // This Is Still Wrong
                    put("wrong", "3_112"); // This Is Just Wrong
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ThisIsStillWrongStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("This Is Still Wrong", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Is the card offered in the pending Dark Side choice from a card pile, and may it be chosen? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    /** Leia, who is (or is not) targeted by This Is Just Wrong, is in a battle just initiated. */
    private VirtualTableScenario GetBattleScenario(boolean leiaTargeted, boolean leiaInBattle) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var wrong = scn.GetDSCard("wrong");
        scn.StartGame();
        scn.MoveCardsToLocation(leiaInBattle ? site : scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSFiller(1));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), wrong);
        if (leiaTargeted) {
            scn.MoveLocationToTable(scn.GetLSCard("farm"));
            scn.MoveCardsToLocation(scn.GetLSCard("farm"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSDeployCard(wrong);
            scn.DSChooseCard(scn.GetLSCard("luke"));
            scn.DSChooseCard(scn.GetLSCard("leia"));
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), wrong));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassForceUseResponses();
        return scn;
    }

    private boolean MayRespond(VirtualTableScenario scn) {
        for (int i = 0; i < 4 && !scn.DSAnyDecisionsAvailable(); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn.DSDecisionAvailable("ptional responses") && scn.DSCardPlayAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void ThisIsStillWrongAddsOneBattleDestinyWithAFemaleTargetedByThisIsJustWrongInTheBattle() {
        var scn = GetBattleScenario(true, true);
        assertTrue(MayRespond(scn));
        assertEquals(0, scn.GetDSBattleDestinyCount());
        scn.DSPlayCard(scn.GetDSCard("card"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void ThisIsStillWrongNeedsTheTargetedFemaleInTheBattle() {
        assertFalse(MayRespond(GetBattleScenario(false, true)));
        assertFalse(MayRespond(GetBattleScenario(true, false)));
    }

    @Test
    public void ThisIsStillWrongTakesThisIsJustWrongIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var wrong = scn.GetDSCard("wrong");
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(wrong, scn.GetDSCard("tarkin"));
        scn.DSPlayCard(scn.GetDSCard("card"), "Take card into hand");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, wrong));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("tarkin")));
        scn.DSChooseCard(wrong);
        scn.PassAllResponses();
        assertInHand(wrong);
    }

    @Test
    public void ThisIsStillWrongCancelsThisIsMoreLikeIt() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var like = scn.GetLSCard("like");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("tarkin"), scn.GetDSFiller(1));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(like);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.PrepareDSDestiny(4);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(true);
        for (int i = 0; i < 6 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(like)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(like);
        scn.LSDecided(2);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        for (int i = 0; i < 6 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("card"))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, like);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
        assertEquals(4, scn.GetUnpaidLSAttrition());
    }
}
