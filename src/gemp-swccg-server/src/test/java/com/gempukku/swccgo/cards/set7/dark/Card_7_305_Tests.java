package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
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

public class Card_7_305_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("xwing", "1_146");
				}},
				new HashMap<>() {{
					put("os", "7_305");
					put("bespin", "5_164");
					put("clouds", "5_174");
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
	public void OS721InObsidian1StatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("os").getBlueprint();
		assertEquals("OS-72-1 In Obsidian 1", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(2, card.getDestiny(), scn.epsilon);
		assertEquals(5, card.getDeployCost(), scn.epsilon);
		assertEquals(2, card.getPower(), scn.epsilon);
		assertEquals(3, card.getManeuver(), scn.epsilon);
		assertEquals(3, card.getForfeit(), scn.epsilon);
		assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.STARSHIP);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.STARSHIP);
			add(Icon.SPECIAL_EDITION);
			add(Icon.PILOT);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.NO_HYPERDRIVE);
			add(Keyword.OBSIDIAN_SQUADRON);
		}});
		assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
		assertEquals(Rarity.R, card.getRarity());
		scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
			add(ModelType.TIE_LN);
		}});
	}

	private int DeployCost(boolean clouds) {
		var scn = GetScenario();
		var os = scn.GetDSCard("os");
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("bespin"));
		scn.MoveLocationToTable(scn.GetDSCard("clouds"));
		scn.MoveCardsToDSHand(os);
		scn.SkipToDSTurn();
		scn.DSActivateForceCheat(6);
		scn.SkipToPhase(Phase.DEPLOY);
		int force = scn.GetDSForcePileCount();
		scn.DSDeployCard(os);
		scn.DSChooseCard(clouds ? scn.GetDSCard("clouds") : scn.GetDSCard("bespin"));
		scn.PassAllResponses();
		assertAtLocation(clouds ? scn.GetDSCard("clouds") : scn.GetDSCard("bespin"), os);
		return force - scn.GetDSForcePileCount();
	}

	@Test
	public void OS721InObsidian1DeploysMinusOneToCloudSector() {
		assertEquals(4, DeployCost(true));
		assertEquals(5, DeployCost(false));
	}

	@Test
	public void OS721InObsidian1IsPowerPlusThreeAtCloudSector() {
		var scn = GetScenario();
		var os = scn.GetDSCard("os");
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("bespin"));
		scn.MoveLocationToTable(scn.GetDSCard("clouds"));
		scn.MoveCardsToLocation(scn.GetDSCard("bespin"), os);
		//the permanent pilot adds 2
		assertEquals(2 + 2, scn.GetPower(os));
		scn.MoveCardsToLocation(scn.GetDSCard("clouds"), os);
		//+3, and -2 for all starships at Clouds
		assertEquals(2 + 2 + 3 - 2, scn.GetPower(os));
	}

	private boolean MayDrawBattleDestiny(String where) {
		var scn = GetScenario();
		var location = scn.GetDSCard(where);
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("bespin"));
		scn.MoveLocationToTable(scn.GetDSCard("clouds"));
		scn.MoveCardsToLocation(location, scn.GetDSCard("os"), scn.GetLSCard("xwing"));
		scn.SkipToDSTurn(Phase.BATTLE);
		scn.DSInitiateBattle(location);
		scn.SkipToPowerSegment();
		scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
		return scn.DSDecisionAvailable("battle destiny?");
	}

	@Test
	public void OS721InObsidian1MayDrawBattleDestinyOnlyAtCloudSector() {
		assertTrue(MayDrawBattleDestiny("clouds"));
		assertFalse(MayDrawBattleDestiny("bespin"));
	}
}
