package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_4_076_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("domain", "4_76");
					put("strength", "4_75");
					put("dagobah", "4_84");
					put("jungle", "4_86");
					put("hut", "4_89");
					put("bog", "4_85");
					put("son", "4_1");
					put("leia", "1_17");
					put("yoda", "4_2");
					put("obiwan", "1_21");
				}},
				new HashMap<>() {{
					put("tie", "1_194");
					put("cave", "4_158");
					put("vader", "1_168");
					put("lightning", "9_136");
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
	public void DomainOfEvilStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("domain").getBlueprint();
		assertEquals("Domain Of Evil", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(3, card.getDestiny(), scn.epsilon);
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.JEDI_TEST);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.JEDI_TEST);
			add(Icon.DAGOBAH);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.JEDI_TEST_3);
		}});
		assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
		assertEquals(Rarity.U, card.getRarity());
	}

	private void Target(PhysicalCardImpl test, PhysicalCardImpl mentor, PhysicalCardImpl apprentice) {
		test.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, mentor, Filters.sameCardId(mentor));
		test.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, apprentice, Filters.sameCardId(apprentice));
	}

	private VirtualTableScenario Start() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetLSCard("dagobah"));
		for (String site : new String[]{"jungle", "hut", "bog"}) scn.MoveLocationToTable(scn.GetLSCard(site));
		scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetLSCard("son"), scn.GetLSCard("obiwan"));
		scn.AttachCardsTo(scn.GetLSCard("son"), scn.GetLSCard("strength"));
		Target(scn.GetLSCard("strength"), scn.GetLSCard("obiwan"), scn.GetLSCard("son"));
		scn.GetLSCard("strength").setJediTestStatus(JediTestStatus.COMPLETED);
		return scn;
	}

	@Test
	public void DomainOfEvilDeploysOnJungleTargetingMentorAndApprentice() {
		var scn = Start();
		var domain = scn.GetLSCard("domain");
		scn.MoveCardsToLSHand(domain);
		scn.SkipToLSTurn(Phase.DEPLOY);
		assertTrue(scn.LSDeployAvailable(domain));
		scn.LSDeployCard(domain);
		assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("hut"), scn.GetLSCard("bog")));
		for (String name : new String[]{"jungle", "obiwan", "son"}) {
			scn.LSChooseCard(scn.GetLSCard(name));
		}
		scn.PassAllResponses();
		assertTrue(scn.IsAttachedTo(scn.GetLSCard("jungle"), domain));
		assertEquals(scn.GetLSCard("son"), domain.getTargetedCard(scn.gameState(), TargetId.JEDI_TEST_APPRENTICE));
		assertEquals(scn.GetLSCard("obiwan"), domain.getTargetedCard(scn.gameState(), TargetId.JEDI_TEST_MENTOR));
	}

	@Test
	public void DomainOfEvilNeedsApprenticeWhoCompletedSecondJediTest() {
		var scn = Start();
		scn.GetLSCard("strength").setJediTestStatus(null);
		scn.MoveCardsToLSHand(scn.GetLSCard("domain"));
		scn.SkipToLSTurn(Phase.DEPLOY);
		assertFalse(scn.LSDeployAvailable(scn.GetLSCard("domain")));
	}

	/** @return true when the attempt is offered at the end of Light Side's turn */
	private boolean ReachAttempt(VirtualTableScenario scn, boolean drain, boolean battle) {
		var domain = scn.GetLSCard("domain");
		scn.AttachCardsTo(scn.GetLSCard("jungle"), domain);
		Target(domain, scn.GetLSCard("obiwan"), scn.GetLSCard("son"));
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
		if (battle) scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tie"));
		scn.SkipToLSTurn(Phase.CONTROL);
		if (drain) {
			scn.LSForceDrainAt(scn.GetLSStartingLocation());
			for (int i = 0; i < 20 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), " action or Pass"); i++) {
				if (scn.AwaitingDSForceLossPayment()) scn.DSPayForceLossFromReserveDeck();
				else scn.PlayerPass(scn.GetDecidingPlayer());
			}
		}
		if (battle) {
			scn.SkipToPhase(Phase.BATTLE);
			scn.LSInitiateBattle(scn.GetLSStartingLocation());
			scn.SkipToDamageSegment(false);
			while (scn.AwaitingDSBattleDamagePayment()) scn.DSPayBattleDamageFromReserveDeck();
			scn.PassDamageSegmentActions();
			scn.PassAllResponses();
		}
		scn.SkipToPhase(Phase.DRAW);
		scn.PassDrawActions();
		for (int i = 0; i < 8 && scn.GetCurrentPlayer().equals(VirtualTableScenario.LS); i++) {
			if (scn.LSDecisionAvailable("responses") && scn.LSActionAvailable("Attempt Jedi Test #3")) return true;
			scn.PlayerPass(scn.GetDecidingPlayer());
		}
		return false;
	}

	private JediTestStatus Attempt(int destiny) {
		var scn = Start();
		assertTrue(ReachAttempt(scn, false, false));
		scn.LSChooseAction("Attempt Jedi Test #3");
		scn.PrepareLSDestiny(destiny);
		for (int i = 0; i < 30 && scn.GetCurrentPlayer().equals(VirtualTableScenario.LS); i++) {
			if (scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("Add 1 to destiny for each Dagobah site")) scn.LSChooseAction("Add 1 to destiny for each Dagobah site");
			else scn.PlayerPass(scn.GetDecidingPlayer());
		}
		if (scn.GetLSCard("domain").getJediTestStatus() == JediTestStatus.COMPLETED)
			assertTrue(scn.IsAttachedTo(scn.GetLSCard("son"), scn.GetLSCard("domain")));
		return scn.GetLSCard("domain").getJediTestStatus();
	}

	@Test
	public void DomainOfEvilIsCompletedWhenDestinyPlusAbilityIsMoreThanFourteen() {
		//ability 5 and three Dagobah sites
		assertEquals(JediTestStatus.COMPLETED, Attempt(7));
		assertNotEquals(JediTestStatus.COMPLETED, Attempt(6));
	}

	@Test
	public void DomainOfEvilCannotBeAttemptedAfterForceDrainOrBattle() {
		assertFalse(ReachAttempt(Start(), true, false));
		assertFalse(ReachAttempt(Start(), false, true));
	}

	private float OpponentsDestiny(boolean completed, boolean subtract) {
		var scn = GetScenario();
		var domain = scn.GetLSCard("domain");
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("son"), scn.GetDSCard("vader"));
		scn.AttachCardsTo(scn.GetLSCard("son"), domain);
		if (completed) domain.setJediTestStatus(JediTestStatus.COMPLETED);
		scn.SkipToDSTurn(Phase.BATTLE);
		scn.DSInitiateBattle(scn.GetDSStartingLocation());
		scn.SkipToPowerSegment();
		scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
		scn.PrepareDSDestiny(3);
		scn.DSChooseYes();
		for (int i = 0; i < 12 && scn.GetDSTotalDestiny() == 0; i++) {
			if (subtract && scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("Subtract 1 from destiny")) scn.LSChooseAction("Subtract 1 from destiny");
			else scn.PlayerPass(scn.GetDecidingPlayer());
		}
		return scn.GetDSTotalDestiny();
	}

	@Test
	public void DomainOfEvilMaySubtractOneFromOpponentsDestinyOnceCompleted() {
		//Vader adds 1 to his own battle destiny
		assertEquals(3, OpponentsDestiny(true, true), VirtualTableScenario.epsilon);
		assertEquals(4, OpponentsDestiny(true, false), VirtualTableScenario.epsilon);
		assertEquals(4, OpponentsDestiny(false, true), VirtualTableScenario.epsilon);
	}
}
