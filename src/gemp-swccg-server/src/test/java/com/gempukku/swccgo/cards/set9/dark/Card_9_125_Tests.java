package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_9_125_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("xwing", "1_146");
					put("transport", "3_65");
					put("home", "9_74");
				}},
				new HashMap<>() {{
					put("ops", "9_125");
					put("s1", "4_159");
					put("s2", "4_160");
					put("s3", "4_161");
					put("s4", "4_162");
					put("s5", "4_163");
					put("executor", "4_167");
					put("isd", "1_302");
					put("tie", "1_304");
					put("tie2", "1_304");
					put("tatooine", "1_289");
					put("isd2", "1_302");
					put("alter", "12_145");
					put("jabba", "6_109");
					put("bossk", "4_92");
				}},
				20,
				20,
				StartingSetup.DefaultLSSpaceSystem,
				StartingSetup.DefaultDSSpaceSystem,
				StartingSetup.NoLSStartingInterrupts,
				StartingSetup.NoDSStartingInterrupts,
				StartingSetup.NoLSShields,
				StartingSetup.NoDSShields,
				VirtualTableScenario.Open
		);
	}

	@Test
	public void FlagshipOperationsStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("ops").getBlueprint();
		assertEquals("Flagship Operations", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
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
		assertEquals(Rarity.R, card.getRarity());
	}

	private VirtualTableScenario Start(int executorSites) {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
		for (int i = 1; i <= executorSites; i++) scn.MoveLocationToTable(scn.GetDSCard("s" + i));
		return scn;
	}

	@Test
	public void FlagshipOperationsDeploysOnStarDestroyerWithFiveExecutorSites() {
		for (int sites = 4; sites <= 5; sites++) {
			var scn = Start(sites);
			var ops = scn.GetDSCard("ops");
			scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("isd"), scn.GetDSCard("tie"));
			scn.MoveCardsToDSHand(ops);
			scn.SkipToDSTurn(Phase.DEPLOY);
			assertEquals(sites == 5, scn.DSDeployAvailable(ops));
			if (sites == 5) {
				scn.DSDeployCard(ops);
				assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("tie")));
				scn.DSChooseCard(scn.GetDSCard("isd"));
				scn.PassAllResponses();
				assertTrue(scn.IsAttachedTo(scn.GetDSCard("isd"), ops));
			}
		}
	}

	@Test
	public void FlagshipOperationsImprovesYourTies() {
		var scn = Start(0);
		var tie = scn.GetDSCard("tie");
		var xwing = scn.GetLSCard("xwing");
		scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("isd"), tie, xwing);
		assertEquals(1, scn.GetDestiny(tie));
		scn.AttachCardsTo(scn.GetDSCard("isd"), scn.GetDSCard("ops"));
		assertEquals(3, scn.GetDestiny(tie));
		assertEquals(4, scn.GetForfeit(tie));
		assertEquals(0, scn.GetDeployCost(scn.GetDSCard("tie2")));
		assertEquals(4, scn.GetForfeit(xwing));
		assertEquals(2, scn.GetDestiny(xwing));
		assertEquals(9, scn.GetForfeit(scn.GetDSCard("isd")));
	}

	private int CapitalDeployCost(boolean tieAtSystem) {
		var scn = Start(0);
		var system = scn.GetDSCard("tatooine");
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("isd"));
		scn.MoveCardsToLocation(tieAtSystem ? system : scn.GetDSStartingLocation(), scn.GetDSCard("tie"));
		scn.AttachCardsTo(scn.GetDSCard("isd"), scn.GetDSCard("ops"));
		scn.MoveCardsToDSHand(scn.GetDSCard("isd2"));
		scn.SkipToDSTurn();
		scn.DSActivateForceCheat(10);
		scn.SkipToPhase(Phase.DEPLOY);
		int force = scn.GetDSForcePileCount();
		scn.DSDeployCard(scn.GetDSCard("isd2"));
		scn.DSChooseCard(system);
		scn.PassAllResponses();
		assertAtLocation(system, scn.GetDSCard("isd2"));
		return force - scn.GetDSForcePileCount();
	}

	@Test
	public void FlagshipOperationsReducesDeployCostOfImperialCapitalStarshipsWhereYouHaveTie() {
		assertEquals(5, CapitalDeployCost(true));
		assertEquals(8, CapitalDeployCost(false));
	}

	private int BattleDestinyTotal(boolean withTie) {
		var scn = Start(0);
		var system = scn.GetDSCard("tatooine");
		scn.MoveCardsToLocation(system, scn.GetDSCard("executor"), scn.GetLSCard("home"));
		scn.MoveCardsToLocation(withTie ? system : scn.GetDSStartingLocation(), scn.GetDSCard("tie"), scn.GetDSCard("tie2"));
		scn.BoardAsPilot(scn.GetDSCard("executor"), scn.GetDSCard("bossk"));
		scn.AttachCardsTo(scn.GetDSCard("executor"), scn.GetDSCard("ops"));
		scn.SkipToDSTurn(Phase.BATTLE);
		scn.DSInitiateBattle(system);
		scn.SkipToPowerSegment();
		scn.PrepareDSDestiny(2);
		scn.PrepareLSDestiny(3);
		scn.SkipBattleDestinyDraws(true);
		assertEquals(3, scn.GetLSTotalDestiny());
		return scn.GetDSTotalDestiny();
	}

	@Test
	public void FlagshipOperationsAddsOneToYourBattleDestinyWhereYouHaveTie() {
		assertEquals(3, BattleDestinyTotal(true));
		assertEquals(2, BattleDestinyTotal(false));
	}

	private boolean MayBeAltered(String ship) {
		var scn = Start(0);
		scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard(ship));
		scn.AttachCardsTo(scn.GetDSCard(ship), scn.GetDSCard("ops"));
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
		scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
		scn.SkipToDSTurn(Phase.CONTROL);
		return scn.DSCardPlayAvailable(scn.GetDSCard("alter"));
	}

	@Test
	public void FlagshipOperationsIsImmuneToAlterOnlyOnExecutor() {
		assertFalse(MayBeAltered("executor"));
		assertTrue(MayBeAltered("isd"));
	}
}
