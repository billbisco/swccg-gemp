package com.gempukku.swccgo.cards.set3.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_019_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("shawn", "3_19");
					put("trooper", "3_6");
					put("trooper2", "1_28");
					put("luke", "1_19");
					put("west", "3_58");
					put("here", "3_60");
					put("east", "3_57");
				}},
				new HashMap<>() {{
					put("vader", "1_168");
					put("stormtrooper", "1_194");
				}},
				20,
				20,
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
	public void ShawnValdezStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("shawn").getBlueprint();
		assertEquals("Shawn Valdez", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(3, card.getDestiny(), scn.epsilon);
		assertEquals(3, card.getDeployCost(), scn.epsilon);
		assertEquals(1, card.getPower(), scn.epsilon);
		assertEquals(2, card.getAbility(), scn.epsilon);
		assertEquals(4, card.getForfeit(), scn.epsilon);
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.REBEL);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.REBEL);
			add(Icon.HOTH);
			add(Icon.WARRIOR);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.LEADER);
			add(Keyword.MUSICIAN);
			add(Keyword.ECHO_BASE_TROOPER);
		}});
		assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
		assertEquals(Rarity.U1, card.getRarity());
	}

	private VirtualTableScenario Start() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetLSCard("west"));
		scn.MoveLocationToTable(scn.GetLSCard("here"));
		scn.MoveLocationToTable(scn.GetLSCard("east"));
		assertTrue(scn.IsAdjacentTo(scn.GetLSCard("here"), scn.GetLSCard("west")));
		assertTrue(scn.IsAdjacentTo(scn.GetLSCard("here"), scn.GetLSCard("east")));
		scn.MoveCardsToLocation(scn.GetLSCard("here"), scn.GetLSCard("shawn"), scn.GetDSCard("vader"));
		scn.MoveCardsToLocation(scn.GetLSCard("west"), scn.GetLSCard("trooper"), scn.GetLSCard("luke"));
		scn.MoveCardsToLocation(scn.GetLSCard("east"), scn.GetLSCard("trooper2"));
		return scn;
	}

	@Test
	public void ShawnValdezMovesTroopersFromBothAdjacentSitesToTheBattle() {
		var scn = Start();
		var here = scn.GetLSCard("here");
		var trooper = scn.GetLSCard("trooper");
		var trooper2 = scn.GetLSCard("trooper2");
		scn.SkipToLSTurn(Phase.BATTLE);
		scn.LSActivateForceCheat(3);
		scn.LSInitiateBattle(here);
		int force = scn.GetLSForcePileCount();
		scn.LSUseCardAction(scn.GetLSCard("shawn"), "Move adjacent trooper here");
		//test1: troopers at both sites, but no other character
		assertTrue(scn.LSHasCardChoicesAvailable(trooper, trooper2)); //test1
		assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke"))); //test1
		scn.LSChooseCard(trooper);
		scn.PassAllResponsesUntil("Choose trooper to move");
		scn.LSChooseCard(trooper2);
		scn.PassAllResponses();
		//test2: both take part in the battle
		assertAtLocation(here, trooper, trooper2); //test2
		assertTrue(scn.IsParticipatingInBattle(trooper, trooper2)); //test2
		//test3: each was a regular move for 1 Force
		assertEquals(force - 2, scn.GetLSForcePileCount()); //test3
	}

	@Test
	public void ShawnValdezMoveMayBeDeclined() {
		var scn = Start();
		scn.SkipToLSTurn(Phase.BATTLE);
		scn.LSInitiateBattle(scn.GetLSCard("here"));
		assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("shawn")));
		scn.PassAllResponses();
		assertAtLocation(scn.GetLSCard("west"), scn.GetLSCard("trooper"));
		assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("trooper")));
	}

	@Test
	public void ShawnValdezMovedTrooperCannotMakeAnotherRegularMove() {
		var scn = Start();
		var trooper = scn.GetLSCard("trooper");
		scn.SkipToLSTurn(Phase.BATTLE);
		scn.LSActivateForceCheat(3);
		scn.LSInitiateBattle(scn.GetLSCard("here"));
		scn.LSUseCardAction(scn.GetLSCard("shawn"));
		scn.LSChooseCard(trooper);
		scn.PassAllResponses();
		assertTrue(scn.game().getModifiersQuerying().hasPerformedRegularMoveThisTurn(trooper));
	}

	@Test
	public void ShawnValdezDoesNotMoveTroopersWhenOpponentInitiates() {
		var scn = Start();
		scn.SkipToDSTurn(Phase.BATTLE);
		scn.DSInitiateBattle(scn.GetLSCard("here"));
		for (int i = 0; i < 4 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
			if (scn.LSAnyDecisionsAvailable()) assertFalse(scn.LSActionAvailable("Move adjacent trooper here"));
			scn.PlayerPass(scn.GetDecidingPlayer());
		}
		assertTrue(scn.AwaitingDSWeaponsSegmentActions());
		assertAtLocation(scn.GetLSCard("west"), scn.GetLSCard("trooper"));
	}

	@Test
	public void ShawnValdezDoesNotMoveTrooperWhoAlreadyBattledThisTurn() {
		var scn = Start();
		var trooper = scn.GetLSCard("trooper");
		var west = scn.GetLSCard("west");
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
		scn.MoveCardsToLocation(west, scn.GetDSCard("stormtrooper"));
		scn.SkipToLSTurn(Phase.BATTLE);
		scn.LSActivateForceCheat(5);
		//power 2 against 1: Dark Side pays 1 battle damage
		scn.LSInitiateBattle(west);
		scn.SkipToDamageSegment(false);
		while (scn.AwaitingDSBattleDamagePayment()) scn.DSPayBattleDamageFromReserveDeck();
		scn.PassDamageSegmentActions();
		scn.PassAllResponses();
		if (scn.AwaitingDSBattlePhaseActions()) scn.DSPass();
		assertAtLocation(west, trooper);
		scn.LSInitiateBattle(scn.GetLSCard("here"));
		scn.LSUseCardAction(scn.GetLSCard("shawn"));
		assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("trooper2")));
		assertFalse(scn.LSHasCardChoiceAvailable(trooper));
	}
}
