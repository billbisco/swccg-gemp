package com.gempukku.swccgo.cards.set112.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_112_005_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("raider", "112_5");
					put("xw", "8_79");
					put("system", "1_127");
					put("bay", "1_129");
					put("speeder", "1_149");
					put("trooper", "1_28");
				}},
				new HashMap<>() {{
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
	public void PalaceRaiderStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("raider").getBlueprint();
		assertEquals("Palace Raider", card.getTitle());
		assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		assertEquals(2, card.getDestiny(), scn.epsilon);
		assertEquals(2, card.getDeployCost(), scn.epsilon);
		assertEquals(1, card.getPower(), scn.epsilon);
		assertEquals(2, card.getAbility(), scn.epsilon);
		assertEquals(3, card.getForfeit(), scn.epsilon);
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.ALIEN);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.ALIEN);
			add(Icon.PREMIUM);
			add(Icon.PILOT);
			add(Icon.WARRIOR);
		}});
		scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
			add(Keyword.SMUGGLER);
		}});
		assertEquals(ExpansionSet.JPSD, card.getExpansionSet());
		assertEquals(Rarity.PM, card.getRarity());
	}

	@Test
	public void PalaceRaiderAddsTwoToWhatHePilots() {
		var scn = GetScenario();
		var raider = scn.GetLSCard("raider");
		var ship = scn.GetLSCard("xw");
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetLSCard("system"));
		scn.MoveCardsToLocation(scn.GetLSCard("system"), ship);
		scn.BoardAsPilot(ship, raider);
		assertEquals(4, scn.GetPower(ship));
	}

	@Test
	public void PalaceRaiderAddsThreeToWhatHeDrives() {
		var scn = GetScenario();
		var speeder = scn.GetLSCard("speeder");
		scn.StartGame();
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), speeder);
		scn.BoardAsPilot(speeder, scn.GetLSCard("raider"));
		assertEquals(4, scn.GetPower(speeder));
	}

	private int BattleDestinies(boolean driving) {
		var scn = GetScenario();
		var site = scn.GetDSStartingLocation();
		var speeder = scn.GetLSCard("speeder");
		scn.StartGame();
		scn.MoveCardsToLocation(site, speeder, scn.GetDSCard("jabba"));
		if (driving) scn.BoardAsPilot(speeder, scn.GetLSCard("raider"));
		else {
			scn.BoardAsPilot(speeder, scn.GetLSCard("trooper"));
			scn.BoardAsPassenger(speeder, scn.GetLSCard("raider"));
		}
		scn.SkipToLSTurn(Phase.BATTLE);
		scn.LSInitiateBattle(site);
		scn.PassAllResponses();
		return scn.GetLSBattleDestinyCount();
	}

	@Test
	public void PalaceRaiderAddsBattleDestinyWhenDrivingTransportVehicle() {
		assertEquals(1, BattleDestinies(true));
		assertEquals(0, BattleDestinies(false));
	}

	private int MoveCost(String driver) {
		var scn = GetScenario();
		var speeder = scn.GetLSCard("speeder");
		scn.StartGame();
		scn.MoveLocationToTable(scn.GetLSCard("bay"));
		scn.MoveCardsToLocation(scn.GetDSStartingLocation(), speeder);
		scn.BoardAsPilot(speeder, scn.GetLSCard(driver));
		scn.SkipToLSTurn(Phase.MOVE);
		int force = scn.GetLSForcePileCount();
		scn.LSMoveCard(speeder, scn.GetLSCard("bay"));
		scn.PassAllResponses();
		assertAtLocation(scn.GetLSCard("bay"), speeder);
		return force - scn.GetLSForcePileCount();
	}

	@Test
	public void PalaceRaiderMovesTransportVehicleForFree() {
		assertEquals(0, MoveCost("raider"));
		assertEquals(1, MoveCost("trooper"));
	}
}
