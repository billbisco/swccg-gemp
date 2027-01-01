package com.gempukku.swccgo.cards.set5.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ReleaseCaptiveEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_124o_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("luke", "1_19");
				}},
				new HashMap<>() {{
					put("trooper", "1_194");
					put("prize", "5_124o");
					put("emperor", "9_109");
					put("vader", "1_168");
					put("dbc", "1_284");
					put("chamber", "5_166");
					put("fett", "5_91");
					put("carbonFreezing", "5_114");
					put("console", "5_107");
					put("ugnaught", "5_105");
					put("alter", "12_145");
					put("jabba", "6_109");
				}},
				50,
				50,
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
	public void TheEmperorsPrizePrintedStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("prize").getBlueprint();
		assertEquals("The Emperor's Prize", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(6, card.getDestiny(), scn.epsilon);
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

	private VirtualTableScenario Start(boolean emperorAndVaderThere) {
		var scn = GetScenario();
		var chamber = scn.GetDSCard("chamber");
		scn.StartGame();
		scn.MoveLocationToTable(chamber);
		scn.MoveLocationToTable(scn.GetDSCard("dbc"));
		scn.MoveCardsToLocation(chamber, scn.GetDSCard("fett"), scn.GetDSCard("ugnaught"), scn.GetLSCard("luke"));
		scn.CaptureCardWith(scn.GetDSCard("fett"), scn.GetLSCard("luke"));
		scn.AttachCardsTo(chamber, scn.GetDSCard("carbonFreezing"), scn.GetDSCard("console"));
		scn.MoveCardsToLocation(emperorAndVaderThere ? chamber : scn.GetDSStartingLocation(), scn.GetDSCard("emperor"), scn.GetDSCard("vader"));
		scn.MoveCardsToDSHand(scn.GetDSCard("prize"), scn.GetDSCard("trooper"));
		return scn;
	}

	private void FreezeLuke(VirtualTableScenario scn) {
		var carbonFreezing = scn.GetDSCard("carbonFreezing");
		scn.SkipToDSTurn(Phase.CONTROL);
		//destiny 7, +3 for the console and +1 for the Ugnaught is more than 10
		scn.PrepareDSDestiny(7);
		scn.DSUseCardAction(carbonFreezing, "Perform Carbon-Freezing");
		scn.DSChooseCard(scn.GetLSCard("luke"));
	}

	private void DeployPrize(VirtualTableScenario scn, PhysicalCardImpl where) {
		FreezeLuke(scn);
		for (int i = 0; i < 40 && !(scn.DSAnyDecisionsAvailable() && scn.DSDecisionAvailable("Optional responses") && scn.DSCardPlayAvailable(scn.GetDSCard("prize"))); i++) {
			if (scn.AwaitingLSForceLossPayment()) scn.LSPayForceLossFromReserveDeck();
			else scn.PlayerPass(scn.GetDecidingPlayer());
		}
		assertTrue(scn.GetLSCard("luke").isFrozen());
		scn.DSPlayCard(scn.GetDSCard("prize"));
		assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("emperor"), scn.GetDSCard("dbc")));
		assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
		scn.DSChooseCard(where);
		scn.DSChooseCard(scn.GetLSCard("luke"));
		scn.DSChooseCard(scn.GetDSCard("vader"));
	}

	private void Finish(VirtualTableScenario scn) {
		for (int i = 0; i < 80 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), " action or Pass"); i++) {
			if (scn.AwaitingLSForceLossPayment()) scn.LSPayForceLossFromReserveDeck();
			else if (scn.LSReleaseDecisionAvailable()) scn.LSChooseRally();
			else if (scn.DecisionAvailable(scn.GetDecidingPlayer(), "Required responses")) scn.PlayerDecided(scn.GetDecidingPlayer(), "0");
			else scn.PlayerPass(scn.GetDecidingPlayer());
		}
	}

	@Test
	public void TheEmperorsPrizePrintedGoesToLukeAndCostsHalfOfOpponentsLifeForce() {
		var scn = Start(true);
		DeployPrize(scn, scn.GetDSCard("emperor"));
		int lifeForce = scn.GetLSLifeForceRemaining();
		Finish(scn);
		assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetDSCard("prize")));
		//the other 8 Force are the loss from Carbon-Freezing itself
		assertEquals(lifeForce - lifeForce / 2 - 8, scn.GetLSLifeForceRemaining());
	}

	@Test
	public void TheEmperorsPrizePrintedWaitsUntilBothTargetsReachIt() {
		var scn = Start(false);
		DeployPrize(scn, scn.GetDSCard("dbc"));
		Finish(scn);
		assertTrue(scn.IsAttachedTo(scn.GetDSCard("dbc"), scn.GetDSCard("prize")));
		//test1: Luke alone is not enough
		int lifeForce = scn.GetLSLifeForceRemaining();
		scn.MoveCardsToLocation(scn.GetDSCard("dbc"), scn.GetDSCard("fett"));
		scn.SkipToPhase(Phase.DEPLOY);
		assertTrue(scn.IsAttachedTo(scn.GetDSCard("dbc"), scn.GetDSCard("prize"))); //test1
		//test2: Vader joins them
		scn.MoveCardsToLocation(scn.GetDSCard("dbc"), scn.GetDSCard("vader"));
		scn.DSDeployCard(scn.GetDSCard("trooper"));
		scn.DSChooseCard(scn.GetDSStartingLocation());
		Finish(scn);
		assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetDSCard("prize"))); //test2
		assertEquals(lifeForce - lifeForce / 2, scn.GetLSLifeForceRemaining()); //test2
	}

	@Test
	public void TheEmperorsPrizePrintedIsLostWhenLukeIsReleased() {
		var scn = Start(true);
		var luke = scn.GetLSCard("luke");
		DeployPrize(scn, scn.GetDSCard("emperor"));
		Finish(scn);
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.ExecuteAdHocEffect(VirtualTableScenario.DS, scn.GetDSCard("fett"), new ReleaseCaptiveEffect(new TopLevelGameTextAction(scn.GetDSCard("fett"), 1), luke));
Finish(scn);
		assertFalse(luke.isCaptive());
		assertTrue(scn.GetDSCard("prize").getZone() == Zone.LOST_PILE || scn.GetDSCard("prize").getZone() == Zone.TOP_OF_LOST_PILE);
	}

	@Test
	public void TheEmperorsPrizePrintedCannotDeployWithoutFreezingLuke() {
		var scn = Start(true);
		scn.SkipToDSTurn(Phase.DEPLOY);
		assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("prize")));
	}
}
