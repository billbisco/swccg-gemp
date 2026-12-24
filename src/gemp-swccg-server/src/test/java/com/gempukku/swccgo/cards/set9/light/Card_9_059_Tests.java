package com.gempukku.swccgo.cards.set9.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_059_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("moncal", "9_59");
					put("defiance", "9_67");
					put("xwing", "1_146");
					put("transport", "3_65");
				}},
				new HashMap<>() {{
					put("isd", "1_302");
					put("tie", "1_304");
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
	public void MonCalamariStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("moncal").getBlueprint();
		assertEquals("Mon Calamari", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(0, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.LOCATION);
		}});
		assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
		assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.DEATH_STAR_II);
			add(Icon.DARK_FORCE);
			add(Icon.PLANET);
			add(Icon.LIGHT_FORCE);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>());
		assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
		assertEquals(Rarity.C, card.getRarity());
		assertEquals(6, card.getParsec());
	}

	private boolean StarDestroyerMayDeploy(String lightShip) {
		var scn = GetScenario();
		var system = scn.GetLSCard("moncal");
		scn.StartGame();
		scn.MoveLocationToTable(system);
		scn.MoveCardsToLocation(system, scn.GetLSCard(lightShip));
		scn.MoveCardsToDSHand(scn.GetDSCard("isd"));
		scn.SkipToDSTurn();
		scn.DSActivateForceCheat(10);
		scn.SkipToPhase(Phase.DEPLOY);
		scn.DSDeployCard(scn.GetDSCard("isd"));
		return scn.DSHasCardChoiceAvailable(system);
	}

	@Test
	public void MonCalamariKeepsStarDestroyersAwayWhileLightSideOccupiesWithStarCruiser() {
		assertFalse(StarDestroyerMayDeploy("defiance"));
		assertTrue(StarDestroyerMayDeploy("xwing"));
	}

	private int CruiserCost(boolean here) {
		var scn = GetScenario();
		var system = scn.GetLSCard("moncal");
		scn.StartGame();
		scn.MoveLocationToTable(system);
		scn.MoveCardsToLSHand(scn.GetLSCard("defiance"));
		scn.SkipToLSTurn();
		scn.LSActivateForceCheat(10);
		scn.SkipToPhase(Phase.DEPLOY);
		int force = scn.GetLSForcePileCount();
		scn.LSDeployCard(scn.GetLSCard("defiance"));
		scn.LSChooseCard(here ? system : scn.GetLSStartingLocation());
		scn.PassAllResponses();
		return force - scn.GetLSForcePileCount();
	}

	@Test
	public void MonCalamariMakesYourStarCruisersDeployMinusOne() {
		assertEquals(8, CruiserCost(true));
		assertEquals(9, CruiserCost(false));
	}

	private int Drain(String ship) {
		var scn = GetScenario();
		var system = scn.GetLSCard("moncal");
		scn.StartGame();
		scn.MoveLocationToTable(system);
		scn.MoveCardsToLocation(system, scn.GetDSCard(ship));
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.DSForceDrainAt(system);
		scn.PassForceDrainStartResponses();
		return scn.GetForceDrainTotal();
	}

	@Test
	public void MonCalamariReducesDarkSidesForceDrainWithoutStarDestroyer() {
		assertEquals(1, Drain("tie"));
		assertEquals(2, Drain("isd"));
	}
}
