package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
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

public class Card_5_128_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("luke", "1_19");
					put("han", "1_11");
					put("leia", "1_17");
					put("obiwan", "1_21");
					put("yoda", "4_2");
					put("test1", "4_77");
					put("dagobah", "4_84");
					put("training", "4_88");
					put("alter", "12_54");
				}},
				new HashMap<>() {{
					put("bait", "5_128");
					put("trooper", "1_194");
					put("fett", "5_91");
					put("vader", "1_168");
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
	public void WereTheBaitStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("bait").getBlueprint();
		assertEquals("We're The Bait", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(7, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.EFFECT);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.EFFECT);
			add(Icon.CLOUD_CITY);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
		assertEquals(Rarity.R, card.getRarity());
	}

	private VirtualTableScenario Start() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"), scn.GetLSCard("han"));
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
		scn.CaptureCardWith(scn.GetDSCard("fett"), scn.GetLSCard("han"));
		scn.MoveCardsToDSHand(scn.GetDSCard("bait"));
		scn.SkipToDSTurn(Phase.DEPLOY);
		assertTrue(scn.DSDeployAvailable(scn.GetDSCard("bait")));
		return scn;
	}

	private void Deploy(VirtualTableScenario scn) {
		scn.DSDeployCard(scn.GetDSCard("bait"));
		//Leia is not a captive
		assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("leia")));
		scn.DSChooseCard(scn.GetLSCard("han"));
		scn.DSChooseCard(scn.GetLSCard("luke"));
		scn.PassAllResponses();
		assertTrue(scn.IsAttachedTo(scn.GetLSCard("han"), scn.GetDSCard("bait")));
	}

	private int LostInDrawPhase(boolean frozen, boolean light) {
		var scn = Start();
		Deploy(scn);
		if (frozen) scn.FreezeCard(scn.GetLSCard("han"));
		if (light) scn.SkipToLSTurn(Phase.DRAW);
		else scn.SkipToPhase(Phase.DRAW);
		int before = scn.GetLSLifeForceRemaining();
		String player = scn.GetCurrentPlayer();
		for (int i = 0; i < 20 && scn.GetCurrentPlayer().equals(player); i++) {
			if (scn.AwaitingLSForceLossPayment()) scn.LSPayForceLossFromReserveDeck();
			else if (scn.DecisionAvailable(scn.GetDecidingPlayer(), "Required responses")) scn.PlayerDecided(scn.GetDecidingPlayer(), "0");
			else scn.PlayerPass(scn.GetDecidingPlayer());
		}
		return before - scn.GetLSLifeForceRemaining();
	}

	@Test
	public void WereTheBaitMakesOpponentLoseForceInOpponentsDrawPhase() {
		assertEquals(2, LostInDrawPhase(false, true));
		assertEquals(3, LostInDrawPhase(true, true));
		//not in your own draw phase
		assertEquals(0, LostInDrawPhase(false, false));
	}

	@Test
	public void WereTheBaitIsCanceledWhenLukeReachesIt() {
		var scn = Start();
		Deploy(scn);
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
		scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
		if (scn.AwaitingLSDeployPhaseActions()) scn.LSPass();
		scn.DSDeployCard(scn.GetDSCard("trooper"));
		scn.DSChooseCard(scn.GetLSStartingLocation());
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("bait"));
		assertTrue(scn.GetLSCard("han").isCaptive());
	}

	private boolean LukeMayAttemptJediTest(boolean withBait) {
		var scn = Start();
		var training = scn.GetLSCard("training");
		var test1 = scn.GetLSCard("test1");
		scn.MoveLocationToTable(scn.GetLSCard("dagobah"));
		scn.MoveLocationToTable(training);
		scn.MoveCardsToLocation(training, scn.GetLSCard("luke"), scn.GetLSCard("yoda"));
		scn.AttachCardsTo(training, test1);
		test1.setTargetedCard(TargetId.JEDI_TEST_MENTOR, null, scn.GetLSCard("yoda"), Filters.sameCardId(scn.GetLSCard("yoda")));
		test1.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, scn.GetLSCard("luke"), Filters.sameCardId(scn.GetLSCard("luke")));
		if (withBait) Deploy(scn);
		scn.SkipToLSTurn();
		scn.LSActivateMaxForceAndPass();
		for (int i = 0; i < 12 && !scn.LSDecisionAvailable("Choose Control action or Pass"); i++) {
			if (scn.LSDecisionAvailable("responses") && scn.LSActionAvailable("Attempt Jedi Test #1")) return true;
			scn.PlayerPass(scn.GetDecidingPlayer());
		}
		return scn.LSActionAvailable("Attempt Jedi Test #1");
	}

	@Test
	public void WereTheBaitKeepsLukeFromAttemptingJediTests() {
		assertFalse(LukeMayAttemptJediTest(true));
		assertTrue(LukeMayAttemptJediTest(false));
	}

	@Test
	public void WereTheBaitIsImmuneToAlter() {
		var scn = Start();
		Deploy(scn);
		scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
		scn.SkipToLSTurn(Phase.CONTROL);
		assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
	}
}
