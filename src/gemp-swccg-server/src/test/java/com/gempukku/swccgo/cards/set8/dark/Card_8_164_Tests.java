package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static org.junit.Assert.assertEquals;

public class Card_8_164_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("speeder", "1_149");
					put("trooper", "1_28");
				}},
				new HashMap<>() {{
					put("site", "8_164");
					put("atst", "3_156");
					put("trooper", "1_194");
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
	public void ForestClearingStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("site").getBlueprint();
		assertEquals("Endor: Forest Clearing", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(0, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.SITE, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.LOCATION);
		}});
		assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
		assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.ENDOR);
			add(Icon.DARK_FORCE);
			add(Icon.EXTERIOR_SITE);
			add(Icon.PLANET);
			add(Icon.LIGHT_FORCE);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.FOREST);
		}});
		assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
		assertEquals(Rarity.U, card.getRarity());
	}

	@Test
	public void ForestClearingMakesVehiclesOfBothPlayersPowerPlusOne() {
		var scn = GetScenario();
		var site = scn.GetDSCard("site");
		scn.StartGame();
		scn.MoveLocationToTable(site);
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("atst"), scn.GetLSCard("speeder"));
		scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("trooper"));
		assertEquals(3, scn.GetPower(scn.GetDSCard("atst")));
		assertEquals(1, scn.GetPower(scn.GetLSCard("speeder")));
		scn.MoveCardsToLocation(site, scn.GetDSCard("atst"), scn.GetLSCard("speeder"), scn.GetDSCard("trooper"));
		assertEquals(4, scn.GetPower(scn.GetDSCard("atst")));
		assertEquals(2, scn.GetPower(scn.GetLSCard("speeder")));
		assertEquals(1, scn.GetPower(scn.GetDSCard("trooper")));
	}

	@Test
	public void ForestClearingAddsOneToDarkSidesForceDrainOnly() {
		var scn = GetScenario();
		var site = scn.GetDSCard("site");
		scn.StartGame();
		scn.MoveLocationToTable(site);
		scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.DSForceDrainAt(site);
		scn.PassForceDrainStartResponses();
		assertEquals(2, scn.GetForceDrainTotal());

		var scn2 = GetScenario();
		var site2 = scn2.GetDSCard("site");
		scn2.StartGame();
		scn2.MoveLocationToTable(site2);
		scn2.MoveCardsToLocation(site2, scn2.GetLSCard("trooper"));
		scn2.SkipToLSTurn(Phase.CONTROL);
		scn2.LSForceDrainAt(site2);
		scn2.PassForceDrainStartResponses();
		//two Dark Side icons and no bonus
		assertEquals(2, scn2.GetForceDrainTotal());
	}
}
