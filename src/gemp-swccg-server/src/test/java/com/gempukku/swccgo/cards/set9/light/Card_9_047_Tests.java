package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_047_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("insight", "9_47");
					put("plan", "8_35");
					put("conflict", "9_34");
					put("nightfall", "1_56");
					put("luke", "1_19");
					put("trooper", "1_28");
				}},
				new HashMap<>() {{
					put("vader", "1_168");
					put("jabba", "6_109");
					put("crew", "1_266");
					put("odds", "4_114");
					put("odds2", "1112_22");
					put("alter", "12_145");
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
	public void YourInsightServesYouWellStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("insight").getBlueprint();
		assertEquals("Your Insight Serves You Well", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(5, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.EFFECT);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.EFFECT);
			add(Icon.DEATH_STAR_II);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
		assertEquals(Rarity.U, card.getRarity());
	}

	private VirtualTableScenario Start() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveCardsToLSSideOfTable(scn.GetLSCard("insight"));
		return scn;
	}

	@Test
	public void YourInsightServesYouWellReducesDefenseValueOfOpponentsDarkJedi() {
		var scn = Start();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("jabba"));
		assertEquals(5, scn.GetDefense(scn.GetDSCard("vader")));
		assertEquals(4, scn.GetDefense(scn.GetDSCard("jabba")));
	}

	@Test
	public void YourInsightServesYouWellCancelsScanningCrew() {
		var scn = Start();
		var crew = scn.GetDSCard("crew");
		scn.MoveCardsToDSHand(crew);
		scn.MoveCardsToLSHand(scn.GetLSCard("trooper"));
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.DSPlayCard(crew);
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_LOST_PILE, crew);
		assertTrue(scn.AwaitingLSControlPhaseActions());
		assertInHand(scn.GetLSCard("trooper"));
	}

	private int ForceLostToOdds(boolean withEffect) {
		var scn = GetScenario();
		var odds = scn.GetDSCard("odds");
		scn.StartGame();
		if (withEffect) scn.MoveCardsToLSSideOfTable(scn.GetLSCard("insight"));
		scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.MoveCardsToTopOfLSReserveDeck(odds);
		odds.setInserted(true);
		int before = scn.GetDSLifeForceRemaining();
		scn.LSPass();
		for (int i = 0; i < 30 && (odds.getZone() == Zone.TOP_OF_RESERVE_DECK || scn.AwaitingLSForceLossPayment() || scn.AwaitingDSForceLossPayment()
				|| !scn.DecisionAvailable(scn.GetDecidingPlayer(), " action or Pass")); i++) {
			if (scn.AwaitingLSForceLossPayment()) scn.LSPayForceLossFromReserveDeck();
			else if (scn.AwaitingDSForceLossPayment()) scn.DSPayForceLossFromReserveDeck();
			else scn.PlayerPass(scn.GetDecidingPlayer());
		}
		assertTrue(odds.getZone() == Zone.LOST_PILE || odds.getZone() == Zone.TOP_OF_LOST_PILE);
		return before - scn.GetDSLifeForceRemaining();
	}

	@Test
	public void YourInsightServesYouWellCancels3720To1() {
		//Luke (destiny 1) against no Dark Side characters
		assertEquals(1, ForceLostToOdds(false));
		assertEquals(0, ForceLostToOdds(true));
	}

	@Test
	public void YourInsightServesYouWellCancels3720To1OnTable() {
		var scn = GetScenario();
		var odds2 = scn.GetDSCard("odds2");
		scn.StartGame();
		scn.MoveCardsToDSSideOfTable(odds2);
		scn.MoveCardsToLSHand(scn.GetLSCard("insight"));
		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSDeployCard(scn.GetLSCard("insight"));
		scn.PassAllResponses();
		assertInZone(Zone.TOP_OF_LOST_PILE, odds2);
	}

	@Test
	public void YourInsightServesYouWellTakesFreeEndorOrDeathStarIIEffectIntoHand() {
		var scn = Start();
		var insight = scn.GetLSCard("insight");
		var plan = scn.GetLSCard("plan");
		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.MoveCardsToTopOfLSReserveDeck(plan, scn.GetLSCard("conflict"), scn.GetLSCard("nightfall"));
		scn.LSUseCardAction(insight);
		scn.PassAllResponses();
		//I Feel The Conflict costs 2 Force; Nightfall is a Premiere Effect
		assertTrue(mayChoose(scn, VirtualTableScenario.LS, plan));
		assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("conflict")));
		assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("nightfall")));
		scn.LSChooseCard(plan);
		scn.PassAllResponses();
		assertInHand(plan);
		assertInZone(Zone.TOP_OF_LOST_PILE, insight);
	}

	@Test
	public void YourInsightServesYouWellIsImmuneToAlter() {
		var scn = Start();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
		scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
		scn.SkipToDSTurn(Phase.CONTROL);
		assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
	}
}
