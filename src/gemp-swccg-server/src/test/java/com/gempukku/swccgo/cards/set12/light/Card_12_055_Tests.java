package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_055_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("brain", "12_55");
                    put("mace", "12_14");
                    put("obiwan", "1_21");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper1", "1_194");
                    put("maul", "12_102");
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
    public void AreYouBrainDeadStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("brain").getBlueprint();

        assertEquals("Are You Brain Dead?!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private boolean IsImmuneToAllAttrition(VirtualTableScenario scn, PhysicalCardImpl character) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), character) == Float.MAX_VALUE;
    }

    @Test
    public void AreYouBrainDeadMakesDefendingEpisodeOneJediImmuneToAttritionForRestOfTurn() {
        var scn = GetScenario();
        //test1: immune at once, and it is a Used Interrupt
        //test2: still immune after the battle, not after the turn
        var brain = scn.GetLSCard("brain");
        var mace = scn.GetLSCard("mace");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, mace, trooper1);
        scn.MoveCardsToLSHand(brain);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPass();
        assertFalse(IsImmuneToAllAttrition(scn, mace));
        scn.LSPlayCard(brain, "Make a Jedi immune to attrition");
        scn.LSChooseCard(mace);
        scn.PassAllResponses();
        assertTrue(IsImmuneToAllAttrition(scn, mace)); //test1
        assertInZone(Zone.TOP_OF_USED_PILE, brain);
        scn.SkipToDamageSegment();
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(IsImmuneToAllAttrition(scn, mace)); //test2
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertEquals(scn.LS, scn.GetCurrentPlayer());
        assertFalse(IsImmuneToAllAttrition(scn, mace));
    }

    @Test
    public void AreYouBrainDeadDoesNotMakeImmuneWhileDarkJediPresent() {
        var scn = GetScenario();
        //test1: a Dark Jedi present, so no immunity
        //test2: once the Dark Jedi is gone, the Jedi is immune
        var brain = scn.GetLSCard("brain");
        var mace = scn.GetLSCard("mace");
        var trooper1 = scn.GetDSCard("trooper1");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, mace, trooper1, maul);
        scn.MoveCardsToLSHand(brain);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPass();
        scn.LSPlayCard(brain, "Make a Jedi immune to attrition");
        scn.LSChooseCard(mace);
        scn.PassAllResponses();
        assertFalse(IsImmuneToAllAttrition(scn, mace)); //test1
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), maul);
        assertTrue(IsImmuneToAllAttrition(scn, mace)); //test2
    }

    @Test
    public void AreYouBrainDeadCannotTargetAttackingJedi() {
        var scn = GetScenario();
        var brain = scn.GetLSCard("brain");
        var mace = scn.GetLSCard("mace");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, mace, trooper1);
        scn.MoveCardsToLSHand(brain);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        assertFalse(scn.LSCardPlayAvailable(brain));
    }

    @Test
    public void AreYouBrainDeadCannotTargetJediWithoutEpisodeOneIconOrNonJedi() {
        var scn = GetScenario();
        var brain = scn.GetLSCard("brain");
        var obiwan = scn.GetLSCard("obiwan");
        var luke = scn.GetLSCard("luke");
        var trooper1 = scn.GetDSCard("trooper1");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, obiwan, luke, trooper1);
        scn.MoveCardsToLSHand(brain);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(brain));
    }

    @Test
    public void AreYouBrainDeadPlacesForfeitedCouncilMemberInUsedPileToCancelAllDamageAndAttrition() {
        var scn = GetScenario();
        //test1: Mace goes to Used Pile
        //test2: nothing more is lost and Luke stays
        var brain = scn.GetLSCard("brain");
        var mace = scn.GetLSCard("mace");
        var luke = scn.GetLSCard("luke");
        var trooper1 = scn.GetDSCard("trooper1");
        var maul = scn.GetDSCard("maul");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, mace, luke, vader, maul);
        scn.MoveCardsToLocation(site, trooper1);
        scn.MoveCardsToLSHand(brain);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(7);
        scn.PrepareLSDestiny(0);
        scn.SkipToDamageSegment(true);
        int lost = scn.GetLSLostPileCount();
        assertTrue(scn.GetUnpaidLSAttrition() > 0);
        scn.LSChooseCard(mace);
        scn.DSPass();
        scn.LSPlayCard(brain);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, mace); //test1
        assertAtLocation(site, luke); //test2
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, brain);
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void AreYouBrainDeadCannotCancelDamageWhenForfeitedCharacterIsNotCouncilMember() {
        var scn = GetScenario();
        var brain = scn.GetLSCard("brain");
        var trooper = scn.GetLSCard("trooper");
        var trooper1 = scn.GetDSCard("trooper1");
        var maul = scn.GetDSCard("maul");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, trooper, vader, maul, trooper1);
        scn.MoveCardsToLSHand(brain);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment();
        scn.LSChooseCard(trooper);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(brain));
    }
}
