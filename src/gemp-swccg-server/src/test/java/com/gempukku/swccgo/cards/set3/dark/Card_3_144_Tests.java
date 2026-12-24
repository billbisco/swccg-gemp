package com.gempukku.swccgo.cards.set3.dark;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_144_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("trooper", "3_6");
					put("luke", "1_19");
					put("blaster", "1_152");
				}},
				new HashMap<>() {{
					put("site", "3_144");
					put("stormtrooper", "1_194");
					put("blaster", "1_312");
					put("jabba", "6_109");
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
	public void DefensivePerimeterStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("site").getBlueprint();
		assertEquals("Hoth: Defensive Perimeter (3rd Marker)", card.getTitle());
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
			add(Icon.HOTH);
			add(Icon.DARK_FORCE);
			add(Icon.EXTERIOR_SITE);
			add(Icon.PLANET);
			add(Icon.LIGHT_FORCE);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.MARKER_3);
		}});
		assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
		assertEquals(Rarity.C2, card.getRarity());
	}

	private boolean Hits(boolean dark, int destiny) {
		//both targets have defense value 4; Blaster needs destiny > 4 and Blaster Rifle destiny + 1 > 4
		var scn = GetScenario();
		var site = scn.GetDSCard("site");
		var luke = scn.GetLSCard("luke");
		var jabba = scn.GetDSCard("jabba");
		scn.StartGame();
		scn.MoveLocationToTable(site);
		scn.MoveCardsToLocation(site, luke, jabba, scn.GetDSCard("stormtrooper"));
		scn.AttachCardsTo(luke, scn.GetLSCard("blaster"));
		scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("blaster"));
		if (dark) {
			scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
			scn.DSUseCardAction(scn.GetDSCard("blaster"));
			scn.DSChooseCard(luke);
			scn.PrepareDSDestiny(destiny);
		}
		else {
			scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, site);
			scn.LSUseCardAction(scn.GetLSCard("blaster"));
			scn.LSChooseCard(jabba);
			scn.PrepareLSDestiny(destiny);
		}
		scn.PassAllResponses();
		return dark ? luke.isHit() : jabba.isHit();
	}

	@Test
	public void DefensivePerimeterAddsOneToDarkSidesWeaponDestiny() {
		assertTrue(Hits(true, 3));
		assertFalse(Hits(true, 2));
		assertFalse(Hits(false, 4));
	}

	@Test
	public void DefensivePerimeterAddsOneToForceDrainWhenDarkSideControls() {
		var scn = GetScenario();
		var site = scn.GetDSCard("site");
		scn.StartGame();
		scn.MoveLocationToTable(site);
		scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.DSForceDrainAt(site);
		scn.PassForceDrainStartResponses();
		assertEquals(2, scn.GetForceDrainTotal());
	}

	@Test
	public void DefensivePerimeterMakesLightSideTroopersForfeitMinusOne() {
		var scn = GetScenario();
		var site = scn.GetDSCard("site");
		scn.StartGame();
		scn.MoveLocationToTable(site);
		scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
		assertEquals(2, scn.GetForfeit(scn.GetLSCard("trooper")));
		assertEquals(7, scn.GetForfeit(scn.GetLSCard("luke")));
		assertEquals(2, scn.GetForfeit(scn.GetDSCard("stormtrooper")));
	}
}
