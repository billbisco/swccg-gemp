package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_139_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("war", "1_139");
					put("leia", "1_17");
					put("luke", "1_19");
				}},
				new HashMap<>() {{
					put("trooper", "1_194");
					put("tie", "1_304");
					put("dantooine", "1_282");
					put("vader", "1_168");
					put("jabba", "6_109");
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
	public void Yavin4WarRoomStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("war").getBlueprint();
		assertEquals("Yavin 4: Massassi War Room", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(0, card.getDestiny(), scn.epsilon);
		assertEquals(CardSubtype.SITE, card.getCardSubtype());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.LOCATION);
		}});
		assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
		assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.INTERIOR_SITE);
			add(Icon.PLANET);
			add(Icon.SCOMP_LINK);
			add(Icon.LIGHT_FORCE);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.WAR_ROOM);
		}});
		assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
		assertEquals(Rarity.U2, card.getRarity());
	}

	@Test
	public void Yavin4WarRoomMakesStormtroopersAndTiesForfeitMinusOneWithLeader() {
		var scn = GetScenario();
		var war = scn.GetLSCard("war");
		var trooper = scn.GetDSCard("trooper");
		scn.StartGame();
		scn.MoveLocationToTable(war);
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, scn.GetDSCard("jabba"));
		scn.MoveCardsToLocation(war, scn.GetLSCard("luke"));
		//Luke is no leader
		assertEquals(2, scn.GetForfeit(trooper));
		scn.MoveCardsToLocation(war, scn.GetLSCard("leia"));
		assertEquals(1, scn.GetForfeit(trooper));
		assertEquals(7, scn.GetForfeit(scn.GetDSCard("jabba")));
		//no longer controlled
		scn.MoveCardsToLocation(war, scn.GetDSCard("vader"));
		assertEquals(2, scn.GetForfeit(trooper));
	}

	@Test
	public void Yavin4WarRoomReducesForfeitOfTies() {
		var scn = GetScenario();
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetLSCard("war"));
		scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
		scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie"));
		assertEquals(2, scn.GetForfeit(scn.GetDSCard("tie")));
		scn.MoveCardsToLocation(scn.GetLSCard("war"), scn.GetLSCard("leia"));
		assertEquals(1, scn.GetForfeit(scn.GetDSCard("tie")));
	}

	private int DarkBattleDestinies(boolean darkInitiates) {
		var scn = GetScenario();
		var war = scn.GetLSCard("war");
		scn.StartGame();
		scn.MoveLocationToTable(war);
		scn.MoveCardsToLocation(war, scn.GetLSCard("luke"), scn.GetDSCard("jabba"));
		scn.StartBattleAndSkipToWeaponsSegment(darkInitiates ? VirtualTableScenario.DS : VirtualTableScenario.LS, war);
		return scn.GetDSBattleDestinyCount();
	}

	@Test
	public void Yavin4WarRoomAddsBattleDestinyWhenDarkSideInitiates() {
		assertEquals(DarkBattleDestinies(false) + 1, DarkBattleDestinies(true));
	}
}
