package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_044_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_44");
                    put("rebel", "1_28");
                    put("rebel2", "1_28");
                    put("fire", "7_60");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tk", "1_194");
                    put("tk2", "1_194");
                    put("eisley", "1_295");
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
    public void TheTimeForOurAttackHasComeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("The Time For Our Attack Has Come", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertTrue(card.isImmuneToCardTitle(Title.Control));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TheTimeForOurAttackHasComeDeploysWhenYouInitiateSecondBattleThisTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"), scn.GetDSCard("tk"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetLSCard("rebel2"), scn.GetDSCard("tk2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("card"));
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(scn.GetDSCard("eisley"), "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("card").getZone().isInPlay());
    }

    /** Light Side loses a battle to Vader with the Effect on table. */
    private VirtualTableScenario LoseBattle(boolean drawTheirFire) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        if (drawTheirFire)
            scn.MoveCardsToSideOfTable(scn.GetLSCard("fire"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rebel"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        if (drawTheirFire) {
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        scn.PassWeaponsSegmentActions();
        scn.SkipBattleDestinyDraws(false);
        return scn;
    }

    @Test
    public void TheTimeForOurAttackHasComeMayBePlacedInUsedPileToCancelBattleDamage() {
        var scn = LoseBattle(false);
        for (int i = 0; i < 10 && !(scn.LSAnyDecisionsAvailable() && scn.LSAnyActionsAvailable()); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
        assertFalse(scn.AwaitingLSBattleDamagePayment());
    }

    @Test
    public void TheTimeForOurAttackHasComeMayNotCancelBattleDamageWhileDrawTheirFireOnTable() {
        var scn = LoseBattle(true);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        assertTrue(scn.GetLSCard("card").getZone().isInPlay());
    }
}
